"""Group management routes."""
from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models.group import Group, GroupMember
from models.user import User

groups_bp = Blueprint('groups', __name__)


@groups_bp.route('', methods=['POST'])
@jwt_required()
def create_group():
    """Create a new group."""
    user_id = int(get_jwt_identity())
    data = request.get_json()

    if not data or 'name' not in data or not data['name'].strip():
        return jsonify({'error': 'Group name is required'}), 400

    group = Group(
        name=data['name'].strip(),
        description=data.get('description', ''),
        category=data.get('category', 'general'),
        image_url=data.get('image_url'),
        created_by=user_id
    )
    db.session.add(group)
    db.session.flush()  # Get the group ID

    # Add creator as admin member
    member = GroupMember(
        group_id=group.id,
        user_id=user_id,
        role='admin'
    )
    db.session.add(member)

    # Add other members if provided
    member_ids = data.get('member_ids', [])
    for mid in member_ids:
        if mid != user_id and User.query.get(mid):
            m = GroupMember(group_id=group.id, user_id=mid, role='member')
            db.session.add(m)

    db.session.commit()
    return jsonify({
        'message': 'Group created successfully',
        'group': group.to_dict(include_members=True)
    }), 201


@groups_bp.route('', methods=['GET'])
@jwt_required()
def list_groups():
    """List all groups the user belongs to."""
    user_id = int(get_jwt_identity())
    memberships = GroupMember.query.filter_by(user_id=user_id).all()
    groups = [Group.query.get(m.group_id) for m in memberships]
    groups = [g for g in groups if g and g.is_active]

    return jsonify({
        'groups': [g.to_dict(include_members=True) for g in groups]
    }), 200


@groups_bp.route('/<int:group_id>', methods=['GET'])
@jwt_required()
def get_group(group_id):
    """Get group details."""
    user_id = int(get_jwt_identity())
    group = Group.query.get_or_404(group_id)

    # Check membership
    membership = GroupMember.query.filter_by(
        group_id=group_id, user_id=user_id
    ).first()
    if not membership:
        return jsonify({'error': 'You are not a member of this group'}), 403

    return jsonify({'group': group.to_dict(include_members=True)}), 200


@groups_bp.route('/<int:group_id>', methods=['PUT'])
@jwt_required()
def update_group(group_id):
    """Update group details."""
    user_id = int(get_jwt_identity())
    group = Group.query.get_or_404(group_id)

    # Check admin permission
    membership = GroupMember.query.filter_by(
        group_id=group_id, user_id=user_id
    ).first()
    if not membership or membership.role != 'admin':
        return jsonify({'error': 'Only admins can update the group'}), 403

    data = request.get_json()
    if 'name' in data:
        group.name = data['name'].strip()
    if 'description' in data:
        group.description = data['description']
    if 'category' in data:
        group.category = data['category']
    if 'image_url' in data:
        group.image_url = data['image_url']

    db.session.commit()
    return jsonify({
        'message': 'Group updated',
        'group': group.to_dict(include_members=True)
    }), 200


@groups_bp.route('/<int:group_id>', methods=['DELETE'])
@jwt_required()
def delete_group(group_id):
    """Soft-delete a group."""
    user_id = int(get_jwt_identity())
    group = Group.query.get_or_404(group_id)

    if group.created_by != user_id:
        return jsonify({'error': 'Only the group creator can delete it'}), 403

    group.is_active = False
    db.session.commit()
    return jsonify({'message': 'Group deleted successfully'}), 200


@groups_bp.route('/<int:group_id>/members', methods=['POST'])
@jwt_required()
def add_member(group_id):
    """Add a member to the group."""
    user_id = int(get_jwt_identity())
    group = Group.query.get_or_404(group_id)

    # Check membership
    membership = GroupMember.query.filter_by(
        group_id=group_id, user_id=user_id
    ).first()
    if not membership:
        return jsonify({'error': 'You are not a member of this group'}), 403

    data = request.get_json()
    new_user_id = data.get('user_id')
    if not new_user_id:
        # Try adding by username or email
        username = data.get('username')
        email = data.get('email')
        if username:
            new_user = User.query.filter_by(username=username).first()
        elif email:
            new_user = User.query.filter_by(email=email).first()
        else:
            return jsonify({'error': 'user_id, username, or email is required'}), 400

        if not new_user:
            return jsonify({'error': 'User not found'}), 404
        new_user_id = new_user.id

    # Check if already a member
    existing = GroupMember.query.filter_by(
        group_id=group_id, user_id=new_user_id
    ).first()
    if existing:
        return jsonify({'error': 'User is already a member'}), 409

    member = GroupMember(
        group_id=group_id,
        user_id=new_user_id,
        role=data.get('role', 'member')
    )
    db.session.add(member)
    db.session.commit()

    return jsonify({
        'message': 'Member added successfully',
        'member': member.to_dict()
    }), 201


@groups_bp.route('/<int:group_id>/members/<int:member_user_id>', methods=['DELETE'])
@jwt_required()
def remove_member(group_id, member_user_id):
    """Remove a member from the group."""
    user_id = int(get_jwt_identity())

    # Check admin permission or self-removal
    membership = GroupMember.query.filter_by(
        group_id=group_id, user_id=user_id
    ).first()
    if not membership:
        return jsonify({'error': 'You are not a member of this group'}), 403

    if user_id != member_user_id and membership.role != 'admin':
        return jsonify({'error': 'Only admins can remove other members'}), 403

    target = GroupMember.query.filter_by(
        group_id=group_id, user_id=member_user_id
    ).first()
    if not target:
        return jsonify({'error': 'Member not found'}), 404

    db.session.delete(target)
    db.session.commit()
    return jsonify({'message': 'Member removed successfully'}), 200
