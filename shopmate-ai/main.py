
import os

from dotenv import load_dotenv
load_dotenv()

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

from agent import chat


app = FastAPI(
    title="ShopMate AI",
    description="AI shopping assistant for ShopMate",
    version="1.0.0"
)


# Allow React frontend to communicate with FastAPI
origins = [
    "http://localhost:5173",
    "http://127.0.0.1:5173",
    "http://localhost:3000",
    "http://127.0.0.1:3000"
]

app.add_middleware(
    CORSMiddleware,
    allow_origins=origins,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"]
)


class ChatRequest(BaseModel):
    message: str
    session_id: str


@app.get("/")
def home():
    return {
        "message": "ShopMate AI is running"
    }


@app.get("/health")
def health():
    return {
        "status": "healthy"
    }


@app.post("/chat")
def chat_endpoint(request: ChatRequest):

    answer = chat(
        request.message,
        request.session_id
    )

    return {
        "session_id": request.session_id,
        "user_message": request.message,
        "response": answer
    }
