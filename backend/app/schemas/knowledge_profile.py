
from datetime import datetime
from typing import Literal
from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field


ProficiencyLevel = Literal["beginner", "intermediate", "advanced"]
PreferredDifficulty = Literal["easy", "medium", "challenging"]


class KnowledgeProfileCreate(BaseModel):
    proficiency_level: ProficiencyLevel = "beginner"

    vocabulary_score: int = Field(default=0, ge=0, le=100)

    comprehension_score: int = Field(default=0, ge=0, le=100)

    preferred_difficulty: PreferredDifficulty = "easy"

    assessment_completed: bool = False


class KnowledgeProfileUpdate(BaseModel):
    proficiency_level: ProficiencyLevel | None = None

    vocabulary_score: int | None = Field(default=None, ge=0, le=100)

    comprehension_score: int | None = Field(default=None, ge=0, le=100)

    preferred_difficulty: PreferredDifficulty | None = None

    assessment_completed: bool | None = None


class KnowledgeProfileResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: UUID
    user_id: UUID
    proficiency_level: str
    vocabulary_score: int
    comprehension_score: int
    preferred_difficulty: str
    assessment_completed: bool
    updated_at: datetime
