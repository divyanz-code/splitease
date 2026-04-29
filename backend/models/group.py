"""Group model."""
from datetime import datetime, timezone
from extensions import db


class Group(db.Model):
    """Group model for organizing shared expenses."""
    __tablename__ = 'groups'

    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String(100), nullable=False)
    description = db.Column(db.String(500), nullable=True)
    category = db.Column(db.String(50), default='general')  # trip, home, couple, other
    image_url = db.Column(db.String(500), nullable=True)
    created_by = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    created_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))
    updated_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc),
                           onupdate=lambda: datetime.now(timezone.utc))
    is_active = db.Column(db.Boolean, default=True)

    # Relationships
    members = db.relationship('GroupMember', backref='group', lazy='dynamic',
                              cascade='all, delete-orphan')
    expenses = db.relationship('Expense', backref='group', lazy='dynamic',
                               cascade='all, delete-orphan')
    settlements = db.relationship('Settlement', backref='group', lazy='dynamic',
                                  cascade='all, delete-orphan')

    def to_dict(self, include_members=False):
        """Serialize group to dictionary."""
        data = {
            'id': self.id,
            'name': self.name,
            'description': self.description,
            'category': self.category,
            'image_url': self.image_url,
            'created_by': self.created_by,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'member_count': self.members.count(),
            'is_active': self.is_active
        }
        if include_members:
            data['members'] = [m.to_dict() for m in self.members.all()]
        return data

    def __repr__(self):
        return f'<Group {self.name}>'


class GroupMember(db.Model):
    """Association table for group membership."""
    __tablename__ = 'group_members'

    id = db.Column(db.Integer, primary_key=True)
    group_id = db.Column(db.Integer, db.ForeignKey('groups.id'), nullable=False)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    role = db.Column(db.String(20), default='member')  # admin, member
    joined_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))

    # Unique constraint: a user can only be in a group once
    __table_args__ = (db.UniqueConstraint('group_id', 'user_id', name='uq_group_user'),)

    def to_dict(self):
        """Serialize membership to dictionary."""
        return {
            'id': self.id,
            'group_id': self.group_id,
            'user_id': self.user_id,
            'username': self.user.username if self.user else None,
            'display_name': self.user.display_name or self.user.username if self.user else None,
            'role': self.role,
            'joined_at': self.joined_at.isoformat() if self.joined_at else None
        }

    def __repr__(self):
        return f'<GroupMember group={self.group_id} user={self.user_id}>'
