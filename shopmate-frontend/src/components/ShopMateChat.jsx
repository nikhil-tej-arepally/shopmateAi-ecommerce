
import { useState } from "react";
import { sendChatMessage } from "../api/shopmateAi";
import "./ShopMateChat.css";

function ShopMateChat() {

    const [isOpen, setIsOpen] = useState(false);

    const [message, setMessage] = useState("");

    const [loading, setLoading] = useState(false);

    const [messages, setMessages] = useState([
        {
            role: "assistant",
            content: "Hi! I'm ShopMate AI. What are you looking for today?"
        }
    ]);

    const [sessionId] = useState(() => {
        let id = sessionStorage.getItem("shopmate-session");

        if (!id) {
            id = crypto.randomUUID();
            sessionStorage.setItem("shopmate-session", id);
        }

        return id;
    });


    async function handleSend() {

        const text = message.trim();

        if (!text || loading) {
            return;
        }

        setMessages(previous => [
            ...previous,
            {
                role: "user",
                content: text
            }
        ]);

        setMessage("");
        setLoading(true);

        try {

            const result = await sendChatMessage(
                text,
                sessionId
            );
            console.log("AI RESPONSE:", result);
            console.log("AI RESPONSE TYPE:", typeof result.response);

            setMessages(previous => [
                ...previous,
                {
                    role: "assistant",
                    content: result.response
                }
            ]);

        } catch (error) {

            setMessages(previous => [
                ...previous,
                {
                    role: "assistant",
                    content: "Sorry, I couldn't connect to ShopMate AI. Please try again."
                }
            ]);

        } finally {

            setLoading(false);

        }
    }


    function handleKeyDown(event) {

        if (event.key === "Enter" && !event.shiftKey) {
            event.preventDefault();
            handleSend();
        }
    }


    return (
        <div className="shopmate-chat">

            {!isOpen && (
                <button
                    className="chat-toggle"
                    onClick={() => setIsOpen(true)}
                >
                    <span>✦</span>
                    Ask ShopMate AI
                </button>
            )}


            {isOpen && (

                <div className="chat-window">

                    <div className="chat-header">

                        <div>
                            <h3>ShopMate AI</h3>
                            <p>Your personal shopping assistant</p>
                        </div>

                        <button
                            onClick={() => setIsOpen(false)}
                            className="chat-close"
                        >
                            ×
                        </button>

                    </div>


                    <div className="chat-messages">

                        {messages.map((item, index) => (

                            <div
                                key={index}
                                className={`chat-message ${item.role}`}
                            >
                                {item.content}
                            </div>

                        ))}


                        {loading && (
                            <div className="chat-message assistant">
                                ShopMate AI is thinking...
                            </div>
                        )}

                    </div>


                    <div className="chat-input-area">

                        <textarea
                            value={message}
                            onChange={event => setMessage(event.target.value)}
                            onKeyDown={handleKeyDown}
                            placeholder="Ask about products..."
                            rows="1"
                        />

                        <button
                            onClick={handleSend}
                            disabled={loading || !message.trim()}
                        >
                            Send
                        </button>

                    </div>

                </div>

            )}

        </div>
    );
}

export default ShopMateChat;
