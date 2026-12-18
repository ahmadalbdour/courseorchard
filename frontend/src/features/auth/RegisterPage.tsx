import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router";
import { ApiError } from "../../api/client";
import { useUser } from "./user";

type Errors = Partial<Record<"fullName" | "email" | "password", string>>;

/** Self-registration: always a student account. The form has no "role" field, and the API ignores one. */
export function RegisterPage() {
  const { register } = useUser();
  const navigate = useNavigate();
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [errors, setErrors] = useState<Errors>({});
  const [message, setMessage] = useState("");

  async function submit(event: FormEvent) {
    event.preventDefault();
    const found: Errors = {};
    if (fullName.trim().length < 2) found.fullName = "size must be between 2 and 80";
    if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email.trim())) found.email = "must be a well-formed email address";
    if (password.length < 8) found.password = "size must be between 8 and 72";
    setErrors(found);
    setMessage("");
    if (Object.keys(found).length > 0) return;
    try {
      await register(fullName.trim(), email.trim(), password);
      navigate("/dashboard", { replace: true });
    } catch (error) {
      if (error instanceof ApiError && error.problem?.errors) {
        setErrors(error.problem.errors as Errors);
      } else {
        setMessage(error instanceof Error ? error.message : "Something went wrong");
      }
    }
  }

  return (
    <main className="container">
      <section className="panel narrow">
        <h1>Create a student account</h1>
        <form onSubmit={submit} noValidate>
          <div className="field">
            <label htmlFor="fullName">Full name</label>
            <input id="fullName" autoComplete="name" value={fullName} onChange={(e) => setFullName(e.target.value)}
                   aria-invalid={errors.fullName !== undefined} />
            <p className="error">{errors.fullName}</p>
          </div>
          <div className="field">
            <label htmlFor="reg-email">Email</label>
            <input id="reg-email" type="email" autoComplete="email" value={email}
                   onChange={(e) => setEmail(e.target.value)} aria-invalid={errors.email !== undefined} />
            <p className="error">{errors.email}</p>
          </div>
          <div className="field">
            <label htmlFor="reg-password">Password (8 to 72 characters)</label>
            <input id="reg-password" type="password" autoComplete="new-password" value={password}
                   onChange={(e) => setPassword(e.target.value)} aria-invalid={errors.password !== undefined} />
            <p className="error">{errors.password}</p>
          </div>
          <button className="button" type="submit">Create account</button>
        </form>
        {message && <p className="message message-error" role="alert">{message}</p>}
      </section>
    </main>
  );
}
