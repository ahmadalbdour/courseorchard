import { useState } from "react";
import { Link } from "react-router";
import { addLesson, myCourses, publishCourse } from "../../api/courses";
import type { CourseDetails } from "../../api/types";
import { ErrorMessage, Loading } from "../../components/Status";
import { useApi } from "../../hooks/useApi";
import { formatMinutes, plural } from "../../lib/format";
import { useUser } from "../auth/user";
import { CreateCourseForm } from "./CreateCourseForm";

export function InstructorPage() {
  const { user } = useUser();
  const [courses, reload] = useApi((signal) => myCourses(user.id, signal), [user.id]);

  if (user.role !== "INSTRUCTOR") {
    return <main className="container"><p>Choose an instructor in "Acting as" to teach.</p></main>;
  }
  return (
    <main className="container">
      <h1>Teach</h1>
      <div className="course-layout">
        <section>
          <h2>My courses</h2>
          {courses.status === "loading" && <Loading what="your courses" />}
          {courses.status === "error" && <ErrorMessage error={courses.error} />}
          {courses.status === "ready" && courses.data.map((c) => (
            <CourseRow key={c.id} course={c} userId={user.id} onChange={reload} />
          ))}
        </section>
        <aside className="panel">
          <h2>New course</h2>
          <CreateCourseForm userId={user.id} onCreated={reload} />
        </aside>
      </div>
    </main>
  );
}

function CourseRow({ course, userId, onChange }: { course: CourseDetails; userId: number; onChange: () => void }) {
  const [lessonTitle, setLessonTitle] = useState("");
  const [minutes, setMinutes] = useState("15");
  const [error, setError] = useState("");

  async function run(action: () => Promise<unknown>) {
    setError("");
    try {
      await action();
      onChange();                                    // load the list again: the server is the truth
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    }
  }

  return (
    <article className="card">
      <span className={course.status === "PUBLISHED" ? "badge" : "badge badge-draft"}>{course.status.toLowerCase()}</span>
      <h3><Link to={`/courses/${course.slug}`}>{course.title}</Link></h3>
      <p className="meta">{plural(course.lessons.length, "lesson")} · {formatMinutes(course.totalMinutes)}</p>
      {course.status === "DRAFT" && (
        <form className="inline-form" onSubmit={(e) => {
          e.preventDefault();
          run(() => addLesson(course.id, { title: lessonTitle, durationMinutes: Number(minutes) }, userId));
          setLessonTitle("");
        }}>
          <label className="visually-hidden" htmlFor={`lesson-${course.id}`}>Lesson title</label>
          <input id={`lesson-${course.id}`} placeholder="New lesson title" value={lessonTitle}
                 onChange={(e) => setLessonTitle(e.target.value)} />
          <label className="visually-hidden" htmlFor={`minutes-${course.id}`}>Minutes</label>
          <input id={`minutes-${course.id}`} className="minutes" inputMode="numeric" value={minutes}
                 onChange={(e) => setMinutes(e.target.value)} />
          <button className="button button-secondary" type="submit">Add lesson</button>
          <button className="button" type="button" onClick={() => run(() => publishCourse(course.id, userId))}>
            Publish
          </button>
        </form>
      )}
      {error && <p className="message message-error" role="alert">{error}</p>}
    </article>
  );
}
