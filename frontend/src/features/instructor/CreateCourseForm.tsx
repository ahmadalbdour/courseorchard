import { useState, type FormEvent } from "react";
import { ApiError } from "../../api/client";
import { createCourse } from "../../api/courses";
import type { CourseDetails, Level } from "../../api/types";

type Errors = Partial<Record<"title" | "summary" | "price", string>>;

/** The same rules as the CreateCourse record (8.6). The browser checks first; the server checks again. */
function validate(title: string, summary: string, price: string): Errors {
  const errors: Errors = {};
  if (title.trim() === "") errors.title = "must not be blank";
  else if (title.length > 120) errors.title = "size must be between 0 and 120";
  if (summary.trim() === "") errors.summary = "must not be blank";
  if (price === "" || Number.isNaN(Number(price)) || Number(price) < 0) {
    errors.price = "must be greater than or equal to 0.00";
  }
  return errors;
}

export function CreateCourseForm({ userId, onCreated }: { userId: number; onCreated: (c: CourseDetails) => void }) {
  const [title, setTitle] = useState("");
  const [summary, setSummary] = useState("");
  const [level, setLevel] = useState<Level>("BEGINNER");
  const [price, setPrice] = useState("0");
  const [errors, setErrors] = useState<Errors>({});
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(event: FormEvent) {
    event.preventDefault();
    const found = validate(title, summary, price);
    setErrors(found);
    setMessage("");
    if (Object.keys(found).length > 0) return;
    setBusy(true);
    try {
      const course = await createCourse({ title, summary, level, price: Number(price) }, userId);
      onCreated(course);
      setTitle("");
      setSummary("");
      setMessage(`Created "${course.title}" as a draft.`);
    } catch (error) {
      if (error instanceof ApiError && error.problem?.errors) {
        setErrors(error.problem.errors as Errors);           // the server's field messages (8.6)
      } else {
        setMessage(error instanceof Error ? error.message : "Something went wrong");
      }
    } finally {
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate aria-label="New course">
      <div className="field">
        <label htmlFor="title">Title</label>
        <input id="title" value={title} onChange={(e) => setTitle(e.target.value)}
               aria-invalid={errors.title !== undefined} aria-describedby="title-error" />
        <p id="title-error" className="error">{errors.title}</p>
      </div>
      <div className="field">
        <label htmlFor="summary">Summary</label>
        <input id="summary" value={summary} onChange={(e) => setSummary(e.target.value)}
               aria-invalid={errors.summary !== undefined} aria-describedby="summary-error" />
        <p id="summary-error" className="error">{errors.summary}</p>
      </div>
      <div className="field">
        <label htmlFor="course-level">Level</label>
        <select id="course-level" value={level} onChange={(e) => setLevel(e.target.value as Level)}>
          <option value="BEGINNER">Beginner</option>
          <option value="INTERMEDIATE">Intermediate</option>
          <option value="ADVANCED">Advanced</option>
        </select>
      </div>
      <div className="field">
        <label htmlFor="price">Price ($)</label>
        <input id="price" inputMode="decimal" value={price} onChange={(e) => setPrice(e.target.value)}
               aria-invalid={errors.price !== undefined} aria-describedby="price-error" />
        <p id="price-error" className="error">{errors.price}</p>
      </div>
      <button className="button" type="submit" disabled={busy}>{busy ? "Saving…" : "Create course"}</button>
      <p role="status">{message}</p>
    </form>
  );
}
