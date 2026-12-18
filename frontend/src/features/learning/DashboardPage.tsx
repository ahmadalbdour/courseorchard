import { Link } from "react-router";
import { myEnrollments, myNotifications } from "../../api/enrollments";
import { ErrorMessage, Loading } from "../../components/Status";
import { useApi } from "../../hooks/useApi";
import { useSession } from "../auth/user";

/** "My learning": the enrollments and notifications of the current user. */
export function DashboardPage() {
  const { token } = useSession();
  const [enrollments] = useApi((signal) => myEnrollments(token, signal), [token]);
  const [notifications] = useApi((signal) => myNotifications(token, signal), [token]);

  return (
    <main className="container">
      <h1>My learning</h1>
      <div className="course-layout">
        <section>
          {enrollments.status === "loading" && <Loading what="your courses" />}
          {enrollments.status === "error" && <ErrorMessage error={enrollments.error} />}
          {enrollments.status === "ready" && enrollments.data.length === 0 && (
            <p>No courses yet. <Link to="/courses">Find one</Link>.</p>
          )}
          {enrollments.status === "ready" && (
            <ul className="progress-list">
              {enrollments.data.map((e) => (
                <li key={e.id} className="card">
                  <h3><Link to={`/courses/${e.courseSlug}`}>{e.courseTitle}</Link></h3>
                  <progress max={e.progress.total} value={e.progress.done}
                            aria-label={`${e.courseTitle} progress`} />
                  <p className="meta">{e.progress.done} of {e.progress.total} lessons · {e.progress.percent}% ·{" "}
                    {e.status.toLowerCase()}</p>
                  <p><Link to={`/learn/${e.courseId}`}>Continue →</Link></p>
                </li>
              ))}
            </ul>
          )}
        </section>
        <aside className="panel">
          <h2>Notifications</h2>
          {notifications.status === "ready" && notifications.data.length === 0 && <p className="meta">Nothing new.</p>}
          {notifications.status === "ready" && (
            <ul>{notifications.data.map((n) => <li key={n.id}>{n.message}</li>)}</ul>
          )}
          {notifications.status === "error" && <ErrorMessage error={notifications.error} />}
        </aside>
      </div>
    </main>
  );
}
