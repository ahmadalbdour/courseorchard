// The ONLY file that knows where the data comes from.
// v1.0 read JSON files shaped like the REST API contract ("/mock-api/v1").
// v1.5 (Chapter 8): the real Spring Boot API. This line changed; the pages did not.
export const BASE_URL = "http://localhost:8080/api/v1";

const MOCK = BASE_URL.startsWith("/mock-api");

// TEMPORARY until Chapter 10: we act as the demo student Walter (id 5). Login and tokens replace this.
const DEMO_USER_ID = "5";

/** Throws an Error whose message is the server's "detail" (problem+json), or the HTTP status. */
async function fail(response, path) {
  const problem = await response.json().catch(() => null);
  throw new Error(problem?.detail ?? `HTTP ${response.status} for ${path}`);
}

/** GET a JSON document. */
async function getJson(path) {
  const url = MOCK ? BASE_URL + path.split("?")[0] + ".json" : BASE_URL + path;
  const response = await fetch(url);
  if (!response.ok) {
    await fail(response, path);
  }
  return response.json();
}

/** POST, as the demo user, and return the JSON answer. */
async function postJson(path, body) {
  const response = await fetch(BASE_URL + path, {
    method: "POST",
    headers: { "Content-Type": "application/json", "X-User-Id": DEMO_USER_ID },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  if (!response.ok) {
    await fail(response, path);
  }
  return response.json();
}

/** GET /courses?query=&level=  → a page of course summaries. */
export async function searchCourses(query = "", level = "") {
  const params = new URLSearchParams({ query, level });
  const page = await getJson(`/courses?${params}`);
  if (MOCK) {
    // a static file cannot filter: here we imitate what the real server will do (a fake, 5.7)
    const words = query.trim().toLowerCase();
    page.content = page.content.filter((c) =>
      (words === "" || c.title.toLowerCase().includes(words) || c.summary.toLowerCase().includes(words)) &&
      (level === "" || c.level === level));
    page.totalElements = page.content.length;
  }
  return page;
}

/** GET /courses/{slug} → one course with its lessons. */
export function getCourse(slug) {
  return getJson(`/courses/${encodeURIComponent(slug)}`);
}

/** GET /courses/{id}/learning-path → the courses to take first, in order (3.15). */
export function getLearningPath(courseId) {
  return getJson(`/courses/${courseId}/learning-path`);
}

/** POST /courses/{id}/enrollments → the new enrollment with its progress. */
export function enroll(courseId) {
  return postJson(`/courses/${courseId}/enrollments`);
}
