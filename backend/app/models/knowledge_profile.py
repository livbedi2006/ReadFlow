
import uuid

from sqlalchemy import (
    Column,
    String,
    Integer,
    Boolean,
    DateTime,
    ForeignKey,
    func,
)
from sqlalchemy.dialects.postgresql import UUID

from app.db.database import Base


class KnowledgeProfile(Base):
    __tablename__ = "knowledge_profiles"

    id = Column(
        UUID(as_uuid=True),
        primary_key=True,
        default=uuid.uuid4
    )

    user_id = Column(
        UUID(as_uuid=True),
        ForeignKey("users.id", ondelete="CASCADE"),
        unique=True,
        nullable=False,
        index=True
    )

    proficiency_level = Column(
        String(30),
        nullable=False,
        default="beginner"
    )

    vocabulary_score = Column(
        Integer,
        nullable=False,
        default=0
    )

    comprehension_score = Column(
        Integer,
        nullable=False,
        default=0
    )

    preferred_difficulty = Column(
        String(30),
        nullable=False,
        default="easy"
    )

    assessment_completed = Column(
        Boolean,
        nullable=False,
        default=False
    )

    updated_at = Column(
        DateTime(timezone=True),
        server_default=func.now(),
        onupdate=func.now(),
        nullable=False
    )
