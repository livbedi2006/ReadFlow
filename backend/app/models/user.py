
import uuid

from sqlalchemy import Boolean, Column, DateTime, String, Uuid, func

from app.db.database import Base


class User(Base):
    __tablename__ = "users"

    # Unique internal ID for every BookFlow user
    id = Column(
        Uuid(as_uuid=True),
        primary_key=True,
        default=uuid.uuid4
    )

    # Firebase authentication identifier
    firebase_uid = Column(
        String(128),
        unique=True,
        nullable=False,
        index=True
    )

    # User's email address
    email = Column(
        String(320),
        unique=True,
        nullable=False,
        index=True
    )

    # User's display name
    display_name = Column(
        String(120),
        nullable=True
    )

    # Account status
    is_active = Column(
        Boolean,
        default=True,
        nullable=False
    )

    # Account creation timestamp
    created_at = Column(
        DateTime(timezone=True),
        server_default=func.now(),
        nullable=False
    )
