
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { loginRequest } from "../api/auth";
import { useAuth } from "../context/AuthContext";

export default function Login() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const { saveSession } = useAuth();
  const navigate = useNavigate();

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    setBusy(true);

    try {
      const data = await loginRequest({ email, password });
      const token = data.token || data.accessToken || data.jwt;

      if (!token) {
        throw new Error("Login response did not contain a token.");
      }

      const profile = data.user || data.customer || data.profile;

      if (!profile) {
        throw new Error("Login response did not contain user details.");
      }

      saveSession(profile, token);

      const role = String(profile.role || "")
        .replace("ROLE_", "")
        .toUpperCase();

      navigate(role === "ADMIN" ? "/admin" : "/");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.message ||
        "Login failed. Check your credentials."
      );
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="auth-page">
      <form className="auth-card" onSubmit={submit}>
        <span className="eyebrow">WELCOME BACK</span>
        <h1>Sign in</h1>
        <p>Sign in to continue with ShopMate.</p>

        {error && <div className="form-error">{error}</div>}

        <label>
          Email address
          <input
            type="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="you@example.com"
          />
        </label>

        <label>
          Password
          <input
            type="password"
            required
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="Your password"
          />
        </label>

        <button className="primary-btn full-btn" disabled={busy}>
          {busy ? "Signing in..." : "Sign in"}
        </button>

        <div className="auth-switch">
          New to ShopMate? <Link to="/register">Create an account</Link>
        </div>
      </form>
    </section>
  );
}
