import type { CourseSummary } from "../api/types";

export type CourseSort = "" | "price" | "rating" | "title";

/** Sorts the courses of one page on the client. "" keeps the server's order. */
export function sortCourses(courses: CourseSummary[], sort: CourseSort): CourseSummary[] {
  switch (sort) {
    case "price":
      return courses.toSorted((a, b) => Number(a.price) - Number(b.price));
    case "rating":
      return courses.toSorted((a, b) => (b.rating.average ?? -1) - (a.rating.average ?? -1));
    case "title":
      return courses.toSorted((a, b) => a.title.localeCompare(b.title));
    default:
      return courses;
  }
}
