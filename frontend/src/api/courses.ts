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

export function myCourses(token: string, signal?: AbortSignal) {
  return get<CourseDetails[]>("/me/courses", { token, signal });
}

export function createCourse(course: CreateCourseRequest, token: string) {
  return post<CourseDetails>("/courses", course, { token });
}

export function addLesson(courseId: number, lesson: { title: string; durationMinutes: number }, token: string) {
  return post<Lesson>(`/courses/${courseId}/lessons`, lesson, { token });
}

export function publishCourse(courseId: number, token: string) {
  return post<CourseDetails>(`/courses/${courseId}/publish`, undefined, { token });
}
