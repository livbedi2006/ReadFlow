
from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from firebase_admin import auth as firebase_auth
from sqlalchemy.orm import Session

from app.db.database import get_db
from app.models.user import User
# Import Firebase initialization
from app.core import firebase

# Read the Bearer token from the Authorization header
bearer_scheme = HTTPBearer(auto_error=False)


def get_current_user(
    credentials: HTTPAuthorizationCredentials = Depends(bearer_scheme)
):
    # Reject requests without a Bearer token
    if credentials is None:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authentication token is missing",
            headers={"WWW-Authenticate": "Bearer"},
        )

    try:
        # Verify the Firebase ID token
        decoded_token = firebase_auth.verify_id_token(
            credentials.credentials
        )

        # Return verified user information
        return decoded_token

    except Exception:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid or expired authentication token",
            headers={"WWW-Authenticate": "Bearer"},
        )

def get_current_user_record(
    firebase_user: dict = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> User:
    """
    Find or create the PostgreSQL user
    associated with the verified Firebase account.
    """

    firebase_uid = firebase_user.get("uid")
    email = firebase_user.get("email")
    display_name = firebase_user.get("name")

    if not firebase_uid or not email:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Firebase account information is incomplete",
        )

    user = (
        db.query(User)
        .filter(User.firebase_uid == firebase_uid)
        .first()
    )

    if user is None:
        user = User(
            firebase_uid=firebase_uid,
            email=email,
            display_name=display_name,
        )
        db.add(user)

    else:
        # Keep account information synchronized.
        user.email = email
        if display_name:
            user.display_name = display_name

    try:
        db.commit()
        db.refresh(user)
    except Exception:
        db.rollback()
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="Unable to synchronize user account",
        )

    return user
