import { get, post } from "./client";
import type { Enrollment, Notification } from "./types";

export function enroll(courseId: number, userId: number) {
  return post<Enrollment>(`/courses/${courseId}/enrollments`, undefined, { userId });
}

export function myEnrollments(userId: number, signal?: AbortSignal) {
  return get<Enrollment[]>("/me/enrollments", { userId, signal });
}

export function completeLesson(enrollmentId: number, lessonId: number, userId: number) {
  return post<Enrollment>(`/enrollments/${enrollmentId}/lessons/${lessonId}/complete`, undefined, { userId });
}

export function myNotifications(userId: number, signal?: AbortSignal) {
  return get<Notification[]>("/me/notifications", { userId, signal });
}
