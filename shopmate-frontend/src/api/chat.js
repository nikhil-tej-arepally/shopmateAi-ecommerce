
import { aiApi } from "./client";

export async function sendChatMessage(sessionId, message) {
  try {
    const { data } = await aiApi.post("/chat", {
      session_id: sessionId,
      message
    });

    return data;

  } catch (error) {
    console.error("ShopMate AI Error:", error);
    console.error("Response:", error.response?.data);
    console.error("Status:", error.response?.status);
    console.error("Message:", error.message);

    throw error;
  }
}
