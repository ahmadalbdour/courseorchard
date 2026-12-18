// The JSON contract of the plan (section 6) written as TypeScript types.
// Each type mirrors a Java record of the API (CourseViews, EnrollmentController ...).

export type Level = "BEGINNER" | "INTERMEDIATE" | "ADVANCED";
export type CourseStatus = "DRAFT" | "PUBLISHED" | "ARCHIVED";

export interface Rating {
  average: number | null; // null while count is 0
  count: number;
}

export interface CourseSummary {
  id: number;
  slug: string;
  title: string;
  summary: string;
  level: Level;
  price: string; // "29.99": a string, so no cents are lost
  instructorName: string;
  lessonCount: number;
  totalMinutes: number;
  rating: Rating;
}

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Lesson {
  id: number;
  position: number;
  title: string;
  durationMinutes: number;
}

export interface CourseLink {
  slug: string;
  title: string;
}

export interface CourseDetails {
  id: number;
  slug: string;
  title: string;
  summary: string;
  level: Level;
  price: string;
  status: CourseStatus;
  instructor: { id: number; fullName: string };
  lessons: Lesson[];
  totalMinutes: number;
  prerequisites: CourseLink[];
  rating: Rating;
}

export interface LearningPath {
  courseId: number;
  steps: { slug: string; title: string; totalMinutes: number }[];
  totalMinutes: number;
}

export interface Enrollment {
  id: number;
  courseId: number;
  courseSlug: string;
  courseTitle: string;
  status: "ACTIVE" | "COMPLETED" | "CANCELLED";
  progress: { done: number; total: number; percent: number };
  completedLessonIds: number[];
}

export interface Notification {
  id: number;
  message: string;
  read: boolean;
  createdAt: string; // ISO-8601 instant
}

/** RFC 9457 problem details, as ApiErrors (8.6) writes them. */
export interface Problem {
  title: string;
  status: number;
  detail: string;
  errors?: Record<string, string>;
}

export type Role = "STUDENT" | "INSTRUCTOR" | "ADMIN";

export interface AuthUser {
  id: number;
  fullName: string;
  email: string;
  role: Role;
}

/** The answer to POST /auth/login and /auth/register (AuthController.TokenResponse). */
export interface TokenResponse {
  token: string;
  tokenType: "Bearer";
  expiresIn: number; // seconds
  user: AuthUser;
}

export interface CreateCourseRequest {
  title: string;
  summary: string;
  level: Level;
  price: number;
}
