import { useState, type FormEvent } from "react";
import { Link, useNavigate, useSearchParams } from "react-router";
import { ApiError } from "../../api/client";
import type { Role } from "../../api/types";
import { useUser } from "./user";

const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;                // the same rule as Email.java (P3)
const HOME: Record<Role, string> = { STUDENT: "/dashboard", INSTRUCTOR: "/instructor", ADMIN: "/admin" };

/** The login form of 7.3, now for real: POST /auth/login, then the token is kept by UserProvider. */
export function LoginPage() {
  const { login } = useUser();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [submitted, setSubmitted] = useState(false);
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);

  const emailError = EMAIL.test(email.trim()) ? "" : "Enter an email like sara@example.com";
  const passwordError = password.length > 0 ? "" : "Enter your password";

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSubmitted(true);
    setMessage("");
    if (emailError !== "" || passwordError !== "") return;
    setBusy(true);
    try {
      const user = await login(email.trim(), password);
      navigate(params.get("next") ?? HOME[user.role], { replace: true });
    } catch (error) {
      setMessage(error instanceof ApiError ? error.message : "Network error: is the API running?");
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="container">
      <section className="panel narrow">
        <h1>Log in</h1>
        <form onSubmit={submit} noValidate>
          <div className="field">
            <label htmlFor="email">Email</label>
            <input id="email" type="email" autoComplete="email" value={email}
                   onChange={(e) => setEmail(e.target.value)} aria-invalid={submitted && emailError !== ""} />
            <p className="error">{submitted && emailError}</p>
          </div>
          <div className="field">
            <label htmlFor="password">Password</label>
            <input id="password" type="password" autoComplete="current-password" value={password}
                   onChange={(e) => setPassword(e.target.value)} aria-invalid={submitted && passwordError !== ""} />
            <p className="error">{submitted && passwordError}</p>
          </div>
          <button className="button" type="submit" disabled={busy}>{busy ? "Logging in…" : "Log in"}</button>
        </form>
        {message && <p className="message message-error" role="alert">{message}</p>}
        <p className="meta">New here? <Link to="/register">Create a student account</Link>.</p>
      </section>
    </main>
  );
}
