"""Settlement routes."""
from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models.settlement import Settlement
from models.group import GroupMember
from models.user import User

settlements_bp = Blueprint('settlements', __name__)


@settlements_bp.route('/settlements', methods=['POST'])
@jwt_required()
def create_settlement():
    """Record a settlement payment."""
    user_id = int(get_jwt_identity())
    data = request.get_json()

    required = ['group_id', 'to_user_id', 'amount']
    for field in required:
        if field not in data:
            return jsonify({'error': f'{field} is required'}), 400

    group_id = data['group_id']
    to_user_id = data['to_user_id']
    amount = float(data['amount'])

    if amount <= 0:
        return jsonify({'error': 'Amount must be positive'}), 400

    # Verify both users are in the group
    from_membership = GroupMember.query.filter_by(group_id=group_id, user_id=user_id).first()
    to_membership = GroupMember.query.filter_by(group_id=group_id, user_id=to_user_id).first()
    if not from_membership or not to_membership:
        return jsonify({'error': 'Both users must be members of the group'}), 403

    settlement = Settlement(
        group_id=group_id,
        from_user_id=user_id,
        to_user_id=to_user_id,
        amount=amount,
        notes=data.get('notes')
    )
    db.session.add(settlement)
    db.session.commit()

    return jsonify({
        'message': 'Settlement recorded',
        'settlement': settlement.to_dict()
    }), 201


@settlements_bp.route('/groups/<int:group_id>/settlements', methods=['GET'])
@jwt_required()
def list_settlements(group_id):
    """List all settlements in a group."""
    user_id = int(get_jwt_identity())
    membership = GroupMember.query.filter_by(group_id=group_id, user_id=user_id).first()
    if not membership:
        return jsonify({'error': 'You are not a member of this group'}), 403

    settlements = Settlement.query.filter_by(group_id=group_id)\
        .order_by(Settlement.settled_at.desc()).all()

    return jsonify({
        'settlements': [s.to_dict() for s in settlements]
    }), 200


@settlements_bp.route('/groups/<int:group_id>/history', methods=['GET'])
@jwt_required()
def get_transaction_history(group_id):
    """Get combined transaction history (expenses + settlements)."""
    from models.expense import Expense
    user_id = int(get_jwt_identity())
    membership = GroupMember.query.filter_by(group_id=group_id, user_id=user_id).first()
    if not membership:
        return jsonify({'error': 'You are not a member of this group'}), 403

    expenses = Expense.query.filter_by(group_id=group_id, is_deleted=False)\
        .order_by(Expense.date.desc()).all()
    settlements = Settlement.query.filter_by(group_id=group_id)\
        .order_by(Settlement.settled_at.desc()).all()

    history = []
    for e in expenses:
        history.append({
            'type': 'expense',
            'id': e.id,
            'description': e.description,
            'amount': e.amount,
            'payer_name': e.payer.display_name or e.payer.username if e.payer else 'Unknown',
            'category': e.category,
            'date': e.date.isoformat() if e.date else None
        })
    for s in settlements:
        history.append({
            'type': 'settlement',
            'id': s.id,
            'description': f'Settlement payment',
            'amount': s.amount,
            'from_user': s.from_user.display_name or s.from_user.username if s.from_user else 'Unknown',
            'to_user': s.to_user.display_name or s.to_user.username if s.to_user else 'Unknown',
            'date': s.settled_at.isoformat() if s.settled_at else None
        })

    # Sort by date descending
    history.sort(key=lambda x: x.get('date', ''), reverse=True)
    return jsonify({'history': history}), 200
