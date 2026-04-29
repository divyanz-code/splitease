"""Expense management routes."""
from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models.expense import Expense, ExpenseSplit
from models.group import Group, GroupMember

expenses_bp = Blueprint('expenses', __name__)


def calculate_splits(amount, split_type, participants, splits_data=None):
    """Calculate how much each participant owes."""
    result = {}
    if split_type == 'equal':
        share = round(amount / len(participants), 2)
        remainder = round(amount - (share * len(participants)), 2)
        for i, uid in enumerate(participants):
            result[uid] = share + (remainder if i == 0 else 0)
    elif split_type == 'unequal':
        if not splits_data:
            raise ValueError('splits_data required for unequal split')
        total = sum(splits_data.values())
        if abs(total - amount) > 0.01:
            raise ValueError(f'Split amounts ({total}) must equal total ({amount})')
        for uid, amt in splits_data.items():
            result[int(uid)] = round(amt, 2)
    elif split_type == 'percentage':
        if not splits_data:
            raise ValueError('splits_data required for percentage split')
        total_pct = sum(splits_data.values())
        if abs(total_pct - 100) > 0.01:
            raise ValueError(f'Percentages must sum to 100 (got {total_pct})')
        for uid, pct in splits_data.items():
            result[int(uid)] = round(amount * pct / 100, 2)
    else:
        raise ValueError(f'Invalid split_type: {split_type}')
    return result


@expenses_bp.route('/groups/<int:group_id>/expenses', methods=['POST'])
@jwt_required()
def add_expense(group_id):
    """Add a new expense to a group."""
    user_id = int(get_jwt_identity())
    membership = GroupMember.query.filter_by(group_id=group_id, user_id=user_id).first()
    if not membership:
        return jsonify({'error': 'You are not a member of this group'}), 403

    data = request.get_json()
    if not data.get('amount') or not data.get('description'):
        return jsonify({'error': 'Amount and description are required'}), 400

    amount = float(data['amount'])
    if amount <= 0:
        return jsonify({'error': 'Amount must be positive'}), 400

    paid_by = data.get('paid_by', user_id)
    split_type = data.get('split_type', 'equal')

    participant_ids = data.get('participant_ids')
    if not participant_ids:
        members = GroupMember.query.filter_by(group_id=group_id).all()
        participant_ids = [m.user_id for m in members]

    try:
        splits_data = data.get('splits_data')
        if splits_data:
            splits_data = {int(k): float(v) for k, v in splits_data.items()}
        split_amounts = calculate_splits(amount, split_type, participant_ids, splits_data)
    except ValueError as e:
        return jsonify({'error': str(e)}), 400

    expense = Expense(
        group_id=group_id, paid_by=paid_by, amount=amount,
        description=data['description'].strip(),
        category=data.get('category', 'general'),
        split_type=split_type, notes=data.get('notes')
    )
    db.session.add(expense)
    db.session.flush()

    for uid, amt_owed in split_amounts.items():
        split = ExpenseSplit(expense_id=expense.id, user_id=uid, amount_owed=amt_owed)
        db.session.add(split)

    db.session.commit()
    return jsonify({'message': 'Expense added', 'expense': expense.to_dict(include_splits=True)}), 201


@expenses_bp.route('/groups/<int:group_id>/expenses', methods=['GET'])
@jwt_required()
def list_expenses(group_id):
    """List all expenses in a group."""
    user_id = int(get_jwt_identity())
    membership = GroupMember.query.filter_by(group_id=group_id, user_id=user_id).first()
    if not membership:
        return jsonify({'error': 'You are not a member of this group'}), 403

    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 20, type=int)
    expenses = Expense.query.filter_by(group_id=group_id, is_deleted=False)\
        .order_by(Expense.date.desc()).paginate(page=page, per_page=per_page, error_out=False)

    return jsonify({
        'expenses': [e.to_dict(include_splits=True) for e in expenses.items],
        'total': expenses.total, 'page': expenses.page,
        'pages': expenses.pages, 'has_next': expenses.has_next
    }), 200


@expenses_bp.route('/expenses/<int:expense_id>', methods=['GET'])
@jwt_required()
def get_expense(expense_id):
    """Get expense details."""
    user_id = int(get_jwt_identity())
    expense = Expense.query.get_or_404(expense_id)
    membership = GroupMember.query.filter_by(group_id=expense.group_id, user_id=user_id).first()
    if not membership:
        return jsonify({'error': 'Access denied'}), 403
    return jsonify({'expense': expense.to_dict(include_splits=True)}), 200


@expenses_bp.route('/expenses/<int:expense_id>', methods=['PUT'])
@jwt_required()
def update_expense(expense_id):
    """Update an existing expense."""
    user_id = int(get_jwt_identity())
    expense = Expense.query.get_or_404(expense_id)
    membership = GroupMember.query.filter_by(group_id=expense.group_id, user_id=user_id).first()
    if not membership:
        return jsonify({'error': 'Access denied'}), 403
    if expense.paid_by != user_id and membership.role != 'admin':
        return jsonify({'error': 'Only the payer or admin can edit'}), 403

    data = request.get_json()
    if 'description' in data:
        expense.description = data['description'].strip()
    if 'category' in data:
        expense.category = data['category']
    if 'notes' in data:
        expense.notes = data['notes']

    if 'amount' in data or 'split_type' in data or 'participant_ids' in data:
        amount = float(data.get('amount', expense.amount))
        split_type = data.get('split_type', expense.split_type)
        participant_ids = data.get('participant_ids') or [s.user_id for s in expense.splits.all()]
        try:
            sd = data.get('splits_data')
            if sd:
                sd = {int(k): float(v) for k, v in sd.items()}
            split_amounts = calculate_splits(amount, split_type, participant_ids, sd)
        except ValueError as e:
            return jsonify({'error': str(e)}), 400

        expense.amount = amount
        expense.split_type = split_type
        ExpenseSplit.query.filter_by(expense_id=expense.id).delete()
        for uid, amt_owed in split_amounts.items():
            db.session.add(ExpenseSplit(expense_id=expense.id, user_id=uid, amount_owed=amt_owed))

    db.session.commit()
    return jsonify({'message': 'Expense updated', 'expense': expense.to_dict(include_splits=True)}), 200


@expenses_bp.route('/expenses/<int:expense_id>', methods=['DELETE'])
@jwt_required()
def delete_expense(expense_id):
    """Soft-delete an expense."""
    user_id = int(get_jwt_identity())
    expense = Expense.query.get_or_404(expense_id)
    membership = GroupMember.query.filter_by(group_id=expense.group_id, user_id=user_id).first()
    if not membership:
        return jsonify({'error': 'Access denied'}), 403
    if expense.paid_by != user_id and membership.role != 'admin':
        return jsonify({'error': 'Only the payer or admin can delete'}), 403
    expense.is_deleted = True
    db.session.commit()
    return jsonify({'message': 'Expense deleted'}), 200
