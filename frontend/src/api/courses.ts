import { get, post } from "./client";
import type { CourseDetails, CourseLink, CourseSummary, CreateCourseRequest, LearningPath, Lesson, Level, Page }
  from "./types";

export function searchCourses(query = "", level: Level | "" = "", signal?: AbortSignal) {
  const params = new URLSearchParams({ query, level });
  return get<Page<CourseSummary>>(`/courses?${params}`, { signal });
}

/** Search as you type: the trie of 3.16, behind GET /courses/suggest. */
export function suggestCourses(prefix: string, signal?: AbortSignal) {
  return get<CourseLink[]>(`/courses/suggest?${new URLSearchParams({ prefix })}`, { signal });
}

export function getCourse(slug: string, signal?: AbortSignal) {
  return get<CourseDetails>(`/courses/${encodeURIComponent(slug)}`, { signal });
}

export function getLearningPath(courseId: number, signal?: AbortSignal) {
  return get<LearningPath>(`/courses/${courseId}/learning-path`, { signal });
}

export function myCourses(userId: number, signal?: AbortSignal) {
  return get<CourseDetails[]>("/me/courses", { userId, signal });
}

export function createCourse(course: CreateCourseRequest, userId: number) {
  return post<CourseDetails>("/courses", course, { userId });
}

export function addLesson(courseId: number, lesson: { title: string; durationMinutes: number }, userId: number) {
  return post<Lesson>(`/courses/${courseId}/lessons`, lesson, { userId });
}

export function publishCourse(courseId: number, userId: number) {
  return post<CourseDetails>(`/courses/${courseId}/publish`, undefined, { userId });
}
