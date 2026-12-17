
const AI_BASE_URL = "http://localhost:8001";

export async function sendChatMessage(message, sessionId) {

    const response = await fetch(`${AI_BASE_URL}/chat`, {
        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        body: JSON.stringify({
            message: message,
            session_id: sessionId
        })
    });

    if (!response.ok) {
        throw new Error("Unable to connect to ShopMate AI.");
    }

    return await response.json();
}
