// The ONLY file that knows where the data comes from.
// v1.0: JSON files shaped exactly like the REST API contract (plan, section 6).
// Chapter 8: change BASE_URL to "http://localhost:8080/api/v1" and nothing else changes.
export const BASE_URL = "/mock-api/v1";

const MOCK = BASE_URL.startsWith("/mock-api");

/** GET a JSON document, or throw an Error with the HTTP status. */
async function getJson(path) {
  const url = MOCK ? BASE_URL + path.split("?")[0] + ".json" : BASE_URL + path;
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error(`HTTP ${response.status} for ${path}`);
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
