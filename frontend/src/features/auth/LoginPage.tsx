import { useState, type FormEvent } from "react";

const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;                // the same rule as Email.java (P3)

/** The login form of 7.3, in React. Logging in for real (Spring Security, JWT) arrives in Chapter 10. */
export function LoginPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [submitted, setSubmitted] = useState(false);

  const emailError = EMAIL.test(email.trim()) ? "" : "Enter an email like sara@example.com";
  const passwordError = password.length >= 8 ? "" : "The password needs at least 8 characters";
  const valid = emailError === "" && passwordError === "";

  function submit(event: FormEvent) {
    event.preventDefault();
    setSubmitted(true);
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
          <button className="button" type="submit">Log in</button>
        </form>
        {submitted && valid && (
          <p className="message" role="status">
            Welcome back, {email.trim().toLowerCase()}! (Logging in for real arrives in Chapter 10.)
          </p>
        )}
      </section>
    </main>
  );
}
