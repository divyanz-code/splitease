"""Expense model."""
from datetime import datetime, timezone
from extensions import db


class Expense(db.Model):
    """Expense model for tracking shared expenses."""
    __tablename__ = 'expenses'

    id = db.Column(db.Integer, primary_key=True)
    group_id = db.Column(db.Integer, db.ForeignKey('groups.id'), nullable=False)
    paid_by = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    amount = db.Column(db.Float, nullable=False)
    description = db.Column(db.String(300), nullable=False)
    category = db.Column(db.String(50), default='general')
    split_type = db.Column(db.String(20), default='equal')  # equal, unequal, percentage
    date = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))
    notes = db.Column(db.String(500), nullable=True)
    receipt_url = db.Column(db.String(500), nullable=True)
    created_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))
    updated_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc),
                           onupdate=lambda: datetime.now(timezone.utc))
    is_deleted = db.Column(db.Boolean, default=False)

    # Relationships
    splits = db.relationship('ExpenseSplit', backref='expense', lazy='dynamic',
                             cascade='all, delete-orphan')

    def to_dict(self, include_splits=False):
        """Serialize expense to dictionary."""
        data = {
            'id': self.id,
            'group_id': self.group_id,
            'paid_by': self.paid_by,
            'payer_name': self.payer.display_name or self.payer.username if self.payer else None,
            'amount': self.amount,
            'description': self.description,
            'category': self.category,
            'split_type': self.split_type,
            'date': self.date.isoformat() if self.date else None,
            'notes': self.notes,
            'receipt_url': self.receipt_url,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }
        if include_splits:
            data['splits'] = [s.to_dict() for s in self.splits.all()]
        return data

    def __repr__(self):
        return f'<Expense {self.description} ${self.amount}>'


class ExpenseSplit(db.Model):
    """Individual split of an expense."""
    __tablename__ = 'expense_splits'

    id = db.Column(db.Integer, primary_key=True)
    expense_id = db.Column(db.Integer, db.ForeignKey('expenses.id'), nullable=False)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    amount_owed = db.Column(db.Float, nullable=False)
    is_settled = db.Column(db.Boolean, default=False)
    created_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))

    def to_dict(self):
        """Serialize split to dictionary."""
        return {
            'id': self.id,
            'expense_id': self.expense_id,
            'user_id': self.user_id,
            'username': self.user.username if self.user else None,
            'display_name': self.user.display_name or self.user.username if self.user else None,
            'amount_owed': self.amount_owed,
            'is_settled': self.is_settled
        }

    def __repr__(self):
        return f'<ExpenseSplit expense={self.expense_id} user={self.user_id} ${self.amount_owed}>'
