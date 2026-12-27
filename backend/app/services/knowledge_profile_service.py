
from sqlalchemy.orm import Session

from app.models.knowledge_profile import KnowledgeProfile
from app.models.user import User
from app.schemas.knowledge_profile import (
    KnowledgeProfileCreate,
    KnowledgeProfileUpdate,
)


def get_knowledge_profile(
    db: Session,
    user: User,
):
    """Get the knowledge profile belonging to a user."""
    return (
        db.query(KnowledgeProfile)
        .filter(KnowledgeProfile.user_id == user.id)
        .first()
    )


def create_knowledge_profile(
    db: Session,
    user: User,
    profile_data: KnowledgeProfileCreate,
):
    """Create a knowledge profile for a user."""
    existing_profile = get_knowledge_profile(db, user)

    if existing_profile:
        return existing_profile

    profile = KnowledgeProfile(
        user_id=user.id,
        **profile_data.model_dump(),
    )

    db.add(profile)
    db.commit()
    db.refresh(profile)

    return profile


def update_knowledge_profile(
    db: Session,
    user: User,
    profile_data: KnowledgeProfileUpdate,
):
    """Update selected knowledge profile fields."""
    profile = get_knowledge_profile(db, user)

    if not profile:
        return None

    updates = profile_data.model_dump(exclude_unset=True)

    for field, value in updates.items():
        setattr(profile, field, value)

    db.commit()
    db.refresh(profile)

    return profile
