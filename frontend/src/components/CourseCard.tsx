import { Link } from "react-router";
import type { CourseSummary } from "../api/types";
import { formatMinutes, formatPrice, formatRating, plural } from "../lib/format";
import { LevelBadge } from "./LevelBadge";

/** One course card: the courseCard() string of v1.0, now a component. React escapes every value. */
export function CourseCard({ course }: { course: CourseSummary }) {
  return (
    <article className="card">
      <LevelBadge level={course.level} />
      <h3>
        <Link to={`/courses/${course.slug}`}>{course.title}</Link>
      </h3>
      <p>{course.summary}</p>
      <p className="meta">
        {course.instructorName} · {plural(course.lessonCount, "lesson")} · {formatMinutes(course.totalMinutes)}
      </p>
      <p className="footer">
        <span>{formatPrice(course.price)}</span>
        <span>{formatRating(course.rating)}</span>
      </p>
    </article>
  );
}
