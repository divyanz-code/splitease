"""Balance computation routes."""
from flask import Blueprint, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models.expense import Expense, ExpenseSplit
from models.group import Group, GroupMember
from models.settlement import Settlement
from models.user import User
from collections import defaultdict

balances_bp = Blueprint('balances', __name__)


def compute_group_balances(group_id):
    """
    Compute net balances for all members in a group.
    Positive balance = user is owed money. Negative = user owes money.
    """
    balances = defaultdict(float)

    # Process expenses
    expenses = Expense.query.filter_by(group_id=group_id, is_deleted=False).all()
    for expense in expenses:
        # Payer is owed the total amount
        balances[expense.paid_by] += expense.amount
        # Each participant owes their share
        for split in expense.splits.all():
            balances[split.user_id] -= split.amount_owed

    # Process settlements
    settlements = Settlement.query.filter_by(group_id=group_id).all()
    for s in settlements:
        balances[s.from_user_id] += s.amount  # Payer reduces debt
        balances[s.to_user_id] -= s.amount    # Receiver reduces credit

    return dict(balances)


def simplify_debts(balances):
    """
    Simplify debts to minimize number of transactions.
    Uses greedy algorithm to match max creditor with max debtor.
    """
    creditors = []
    debtors = []

    for uid, balance in balances.items():
        if balance > 0.01:
            creditors.append((uid, balance))
        elif balance < -0.01:
            debtors.append((uid, -balance))

    # Sort by amount (descending)
    creditors.sort(key=lambda x: x[1], reverse=True)
    debtors.sort(key=lambda x: x[1], reverse=True)

    transactions = []
    ci, di = 0, 0

    while ci < len(creditors) and di < len(debtors):
        creditor_id, credit = creditors[ci]
        debtor_id, debt = debtors[di]
        amount = min(credit, debt)

        if amount > 0.01:
            transactions.append({
                'from_user_id': debtor_id,
                'to_user_id': creditor_id,
                'amount': round(amount, 2)
            })

        creditors[ci] = (creditor_id, credit - amount)
        debtors[di] = (debtor_id, debt - amount)

        if creditors[ci][1] < 0.01:
            ci += 1
        if debtors[di][1] < 0.01:
            di += 1

    return transactions


@balances_bp.route('/groups/<int:group_id>/balances', methods=['GET'])
@jwt_required()
def get_group_balances(group_id):
    """Get balances for all members in a group."""
    user_id = int(get_jwt_identity())
    membership = GroupMember.query.filter_by(group_id=group_id, user_id=user_id).first()
    if not membership:
        return jsonify({'error': 'You are not a member of this group'}), 403

    balances = compute_group_balances(group_id)
    simplified = simplify_debts(balances)

    # Enrich with user info
    balance_list = []
    for uid, amount in balances.items():
        user = User.query.get(uid)
        if user:
            balance_list.append({
                'user_id': uid,
                'username': user.username,
                'display_name': user.display_name or user.username,
                'balance': round(amount, 2),
                'status': 'owed' if amount > 0 else ('owes' if amount < 0 else 'settled')
            })

    # Enrich simplified transactions
    for t in simplified:
        from_user = User.query.get(t['from_user_id'])
        to_user = User.query.get(t['to_user_id'])
        t['from_user_name'] = from_user.display_name or from_user.username if from_user else 'Unknown'
        t['to_user_name'] = to_user.display_name or to_user.username if to_user else 'Unknown'

    return jsonify({
        'balances': balance_list,
        'simplified_debts': simplified,
        'total_expenses': sum(e.amount for e in Expense.query.filter_by(
            group_id=group_id, is_deleted=False).all())
    }), 200


@balances_bp.route('/balances', methods=['GET'])
@jwt_required()
def get_overall_balances():
    """Get overall balances across all groups for the current user."""
    user_id = int(get_jwt_identity())
    memberships = GroupMember.query.filter_by(user_id=user_id).all()

    overall = defaultdict(float)
    group_summaries = []

    for m in memberships:
        group = Group.query.get(m.group_id)
        if not group or not group.is_active:
            continue
        balances = compute_group_balances(m.group_id)
        user_balance = balances.get(user_id, 0)
        group_summaries.append({
            'group_id': group.id,
            'group_name': group.name,
            'balance': round(user_balance, 2),
            'status': 'owed' if user_balance > 0 else ('owes' if user_balance < 0 else 'settled')
        })
        # Aggregate per-user balances
        simplified = simplify_debts(balances)
        for t in simplified:
            if t['from_user_id'] == user_id:
                overall[t['to_user_id']] -= t['amount']
            elif t['to_user_id'] == user_id:
                overall[t['from_user_id']] += t['amount']

    total_owed = sum(v for v in overall.values() if v > 0)
    total_owes = sum(-v for v in overall.values() if v < 0)

    return jsonify({
        'total_owed_to_you': round(total_owed, 2),
        'total_you_owe': round(total_owes, 2),
        'net_balance': round(total_owed - total_owes, 2),
        'group_summaries': group_summaries
    }), 200
