import { useState } from "react";
import { Bot, X, Send, Sparkles, MessageCircle } from "lucide-react";
import { sendChatMessage } from "../api/chat";

const makeId = () => `shopmate-${Date.now()}`;
export default function ChatWidget() {
  const [open, setOpen] = useState(false);
  const [sessionId] = useState(makeId);
  const [messages, setMessages] = useState([{ role: "assistant", text: "Hi! I'm ShopMate AI. Tell me what you're looking for, and I'll help you discover products." }]);
  const [input, setInput] = useState("");
  const [busy, setBusy] = useState(false);
  const send = async (e) => {
    e.preventDefault();
    const message = input.trim();
    if (!message || busy) return;
    setMessages((m) => [...m, { role: "user", text: message }]);
    setInput(""); setBusy(true);
    try {
      const data = await sendChatMessage(sessionId, message);
      setMessages((m) => [...m, { role: "assistant", text: data.response || "ShopMate AI returned an empty response." }]);
    } catch (error) {
  console.error("ChatWidget error:", error);

  setMessages((m) => [
    ...m,
    {
      role: "assistant",
      text: "Sorry, something went wrong. Please try again."
    }
  ]);
} finally { setBusy(false); }
  };
  return <>
    {open && <section className="chat-panel">
      <div className="chat-head"><div className="chat-avatar"><Bot size={19}/></div><div><b>ShopMate AI</b><small><span className="online-dot"/> Shopping assistant</small></div><button className="chat-close" onClick={() => setOpen(false)}><X size={19}/></button></div>
      <div className="chat-messages">{messages.map((m, i) => <div key={i} className={`chat-bubble ${m.role}`}>{m.text}</div>)}{busy && <div className="chat-bubble assistant typing">Thinking…</div>}</div>
      <div className="chat-suggestions"><Sparkles size={14}/> Try “Find a laptop under ₹70,000”</div>
      <form className="chat-input" onSubmit={send}><input value={input} onChange={(e) => setInput(e.target.value)} placeholder="Ask me anything..." disabled={busy}/><button disabled={busy || !input.trim()}><Send size={17}/></button></form>
    </section>}
    <button className="chat-launcher" onClick={() => setOpen(!open)} aria-label="Open ShopMate AI">{open ? <X/> : <><MessageCircle size={21}/><span>Ask ShopMate AI</span></>}</button>
  </>;
}