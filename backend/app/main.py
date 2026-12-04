
from fastapi import FastAPI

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
