import { useState } from "react";
import { Link, Navigate, useParams } from "react-router";
import { getCourse } from "../../api/courses";
import { completeLesson, myEnrollments } from "../../api/enrollments";
import type { Enrollment } from "../../api/types";
import { ErrorMessage, Loading } from "../../components/Status";
import { useApi } from "../../hooks/useApi";
import { formatMinutes } from "../../lib/format";
import { useSession } from "../auth/user";

/** /learn/:courseId/:lessonId — one lesson, the list of lessons with ✓, and "Mark as done". */
export function LearnPage() {
  const { courseId = "", lessonId } = useParams();
  const { token } = useSession();
  const [data] = useApi(async (signal) => {
    const all = await myEnrollments(token, signal);
    const enrollment = all.find((e) => e.courseId === Number(courseId));
    if (!enrollment) {
      throw new Error("you are not enrolled in this course");
    }
    return { enrollment, course: await getCourse(enrollment.courseSlug, signal) };
  }, [courseId, token]);
  const [updated, setUpdated] = useState<Enrollment | null>(null);

  if (data.status === "loading") return <main className="container"><Loading what="the lesson" /></main>;
  if (data.status === "error") return <main className="container"><ErrorMessage error={data.error} /></main>;
  const { course } = data.data;
  const enrollment = updated ?? data.data.enrollment;          // the newest answer from the server wins
  const first = course.lessons[0];
  if (!lessonId && first) return <Navigate to={`/learn/${courseId}/${first.id}`} replace />;
  const index = course.lessons.findIndex((l) => l.id === Number(lessonId));
  const lesson = course.lessons[index];
  if (!lesson) return <main className="container"><p>No such lesson.</p></main>;
  const next = course.lessons[index + 1];
  const done = enrollment.completedLessonIds.includes(lesson.id);

  async function markDone() {
    setUpdated(await completeLesson(enrollment.id, lesson!.id, token));
  }

  return (
    <main className="container">
      <p><Link to="/dashboard">← My learning</Link></p>
      <div className="course-layout">
        <article className="panel">
          <p className="meta">{course.title} · lesson {lesson.position} of {course.lessons.length}</p>
          <h1>{lesson.title}</h1>
          <p>{formatMinutes(lesson.durationMinutes)} · the lesson's video and text come in a later version.</p>
          {done
            ? <p className="message" role="status">✓ Done</p>
            : <button className="button" type="button" onClick={markDone}>Mark as done</button>}
          {next && <p><Link to={`/learn/${courseId}/${next.id}`}>Next: {next.title} →</Link></p>}
        </article>
        <aside className="panel">
          <h2>Lessons</h2>
          <p className="meta">{enrollment.progress.done} of {enrollment.progress.total} done ·{" "}
            {enrollment.progress.percent}%</p>
          <ol className="lesson-nav">
            {course.lessons.map((l) => (
              <li key={l.id} aria-current={l.id === lesson.id ? "step" : undefined}>
                <span aria-hidden="true">{enrollment.completedLessonIds.includes(l.id) ? "✓" : "○"}</span>{" "}
                <Link to={`/learn/${courseId}/${l.id}`}>{l.title}</Link>
              </li>
            ))}
          </ol>
        </aside>
      </div>
    </main>
  );
}
