import { get, post } from "./client";
import type { Enrollment, Notification } from "./types";

export function enroll(courseId: number, token: string) {
  return post<Enrollment>(`/courses/${courseId}/enrollments`, undefined, { token });
}

export function myEnrollments(token: string, signal?: AbortSignal) {
  return get<Enrollment[]>("/me/enrollments", { token, signal });
}

export function completeLesson(enrollmentId: number, lessonId: number, token: string) {
  return post<Enrollment>(`/enrollments/${enrollmentId}/lessons/${lessonId}/complete`, undefined, { token });
}

export function myNotifications(token: string, signal?: AbortSignal) {
  return get<Notification[]>("/me/notifications", { token, signal });
}
