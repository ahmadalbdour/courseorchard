import { useState } from "react";
import { Link, useParams } from "react-router";
import { ApiError } from "../../api/client";
import { getCourse, getLearningPath } from "../../api/courses";
import { enroll } from "../../api/enrollments";
import type { Enrollment } from "../../api/types";
import { LevelBadge } from "../../components/LevelBadge";
import { ErrorMessage, Loading } from "../../components/Status";
import { useApi } from "../../hooks/useApi";
import { formatMinutes, formatPrice, formatRating, plural } from "../../lib/format";
import { useUser } from "../auth/user";

export function CoursePage() {
  const { slug = "" } = useParams();
  const { user, token } = useUser();
  // two requests, one after the other: the path needs the course id
  const [data] = useApi(async (signal) => {
    const course = await getCourse(slug, signal);
    const path = await getLearningPath(course.id, signal);
    return { course, path };
  }, [slug]);
  const [enrollment, setEnrollment] = useState<Enrollment | null>(null);
  const [message, setMessage] = useState("");

  if (data.status === "loading") return <main className="container"><Loading what="the course" /></main>;
  if (data.status === "error") return <main className="container"><ErrorMessage error={data.error} /></main>;
  const { course, path } = data.data;

  async function onEnroll() {
    try {
      const created = await enroll(course.id, token!);
      setEnrollment(created);
      setMessage(`You are enrolled! Progress: ${created.progress.done} of ${plural(created.progress.total, "lesson")}.`);
    } catch (error) {
      setMessage(`Could not enroll: ${error instanceof ApiError ? error.message : "network error"}.`);
    }
  }

  return (
    <main className="container">
      <title>{`${course.title} · CourseOrchard`}</title>
      <p><Link to="/courses">← All courses</Link></p>
      <div className="course-layout">
        <div>
          <LevelBadge level={course.level} />
          <h1>{course.title}</h1>
          <p>{course.summary}</p>
          <p className="meta">Taught by <strong>{course.instructor.fullName}</strong> · {formatRating(course.rating)}</p>
          <h2>Lessons</h2>
          <ol className="lessons">
            {course.lessons.map((l) => (
              <li key={l.id}><span>{l.title}</span><span>{formatMinutes(l.durationMinutes)}</span></li>
            ))}
          </ol>
        </div>
        <aside className="panel">
          <p><strong>{formatPrice(course.price)}</strong> · {plural(course.lessons.length, "lesson")} ·{" "}
            {formatMinutes(course.totalMinutes)}</p>
          {user?.role === "STUDENT" && <button className="button" type="button" onClick={onEnroll}>Enroll</button>}
          {user === null && (
            <p><Link to={`/login?${new URLSearchParams({ next: `/courses/${course.slug}` })}`}>Log in to enroll</Link></p>
          )}
          <p role="status">{message}</p>
          {enrollment && course.lessons[0] && (
            <p><Link to={`/learn/${course.id}/${course.lessons[0].id}`}>Start the first lesson →</Link></p>
          )}
          {path.steps.length > 1 && (
            <>
              <h3>Your learning path</h3>
              <ol>
                {path.steps.map((s) => (
                  <li key={s.slug}><Link to={`/courses/${s.slug}`}>{s.title}</Link> ({formatMinutes(s.totalMinutes)})</li>
                ))}
              </ol>
              <p className="meta">Total: {formatMinutes(path.totalMinutes)}</p>
            </>
          )}
        </aside>
      </div>
    </main>
  );
}
