import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { registerRequest } from "../api/auth";
import { useAuth } from "../context/AuthContext";

export default function Register() {
  const [form, setForm] = useState({ name: "", email: "", password: "" }); const [error, setError] = useState(""); const [busy, setBusy] = useState(false);
  const { saveSession } = useAuth(); const navigate = useNavigate();
  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });
  const submit = async (e) => {
    e.preventDefault(); setError(""); setBusy(true);
    try {
      const data = await registerRequest(form);
      const token = data.token || data.accessToken || data.jwt;
      if (token) { saveSession(data.user || data.customer || { name: form.name, email: form.email }, token); navigate("/"); }
      else { alert("Account created. Please sign in."); navigate("/login"); }
    } catch (err) { setError(err.response?.data?.message || "Registration failed. Check the backend API contract."); }
    finally { setBusy(false); }
  };
  return <section className="auth-page"><form className="auth-card" onSubmit={submit}><span className="eyebrow">JOIN SHOPMATE</span><h1>Create account</h1><p>A few details and you're ready to shop.</p>{error && <div className="form-error">{error}</div>}<label>Full name<input name="name" required value={form.name} onChange={change} placeholder="Your name"/></label><label>Email address<input name="email" type="email" required value={form.email} onChange={change} placeholder="you@example.com"/></label><label>Password<input name="password" type="password" minLength="8" required value={form.password} onChange={change} placeholder="At least 8 characters"/></label><button className="primary-btn full-btn" disabled={busy}>{busy ? "Creating..." : "Create account"}</button><div className="auth-switch">Already registered? <Link to="/login">Sign in</Link></div></form></section>;
}