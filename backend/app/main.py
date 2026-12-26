
from fastapi import FastAPI, Depends
from app.core.auth import get_current_user
# Create the FastAPI application
app = FastAPI(
    title="BookFlow API",
    description="Backend API for the BookFlow AI Reading Assistant",
    version="1.0.0"
)


# Welcome endpoint
@app.get("/")
def home():
    return {
        "message": "Welcome to BookFlow Backend!",
        "status": "running"
    }


# Health-check endpoint
@app.get("/health")
def health_check():
    return {
        "status": "healthy",
        "application": "BookFlow"
    }
# Protected authentication test endpoint
@app.get("/api/v1/auth/test")
def test_authentication(
    current_user: dict = Depends(get_current_user)
):
    return {
        "message": "Authentication successful!",
        "uid": current_user.get("uid"),
        "email": current_user.get("email")
    }