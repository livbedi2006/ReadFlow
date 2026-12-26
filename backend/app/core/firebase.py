
import firebase_admin
from firebase_admin import credentials
from pathlib import Path

# Locate the backend directory
BACKEND_DIR = Path(__file__).resolve().parents[2]

# Locate the Firebase service-account JSON file
SERVICE_ACCOUNT_FILE = BACKEND_DIR / "serviceAccountKey.json"

# Initialize Firebase only once
if not firebase_admin._apps:
    if not SERVICE_ACCOUNT_FILE.exists():
        raise FileNotFoundError(
            f"Firebase service account not found: {SERVICE_ACCOUNT_FILE}"
        )

    credential = credentials.Certificate(str(SERVICE_ACCOUNT_FILE))

    firebase_admin.initialize_app(credential)

