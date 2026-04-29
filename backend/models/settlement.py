"""Settlement model."""
from datetime import datetime, timezone
from extensions import db


class Settlement(db.Model):
    """Settlement model for recording payments between users."""
    __tablename__ = 'settlements'

    id = db.Column(db.Integer, primary_key=True)
    group_id = db.Column(db.Integer, db.ForeignKey('groups.id'), nullable=False)
    from_user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    to_user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    amount = db.Column(db.Float, nullable=False)
    notes = db.Column(db.String(300), nullable=True)
    settled_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))
    created_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))

    # Relationships
    from_user = db.relationship('User', foreign_keys=[from_user_id],
                                backref=db.backref('settlements_made', lazy='dynamic'))
    to_user = db.relationship('User', foreign_keys=[to_user_id],
                              backref=db.backref('settlements_received', lazy='dynamic'))

    def to_dict(self):
        """Serialize settlement to dictionary."""
        return {
            'id': self.id,
            'group_id': self.group_id,
            'from_user': {
                'id': self.from_user_id,
                'name': self.from_user.display_name or self.from_user.username
            } if self.from_user else None,
            'to_user': {
                'id': self.to_user_id,
                'name': self.to_user.display_name or self.to_user.username
            } if self.to_user else None,
            'amount': self.amount,
            'notes': self.notes,
            'settled_at': self.settled_at.isoformat() if self.settled_at else None
        }

    def __repr__(self):
        return f'<Settlement {self.from_user_id} -> {self.to_user_id} ${self.amount}>'
