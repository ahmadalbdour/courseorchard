import { searchCourses } from "./api.js";
import { courseCard, showError } from "./ui.js";

const form = document.querySelector("#filters");
const results = document.querySelector("#results");
const count = document.querySelector("#count");

// courses.html?query=java&level=BEGINNER: the filters live in the URL, so a search can be shared
const params = new URLSearchParams(window.location.search);
form.query.value = params.get("query") ?? "";
form.level.value = params.get("level") ?? "";

async function show() {
  results.setAttribute("aria-busy", "true");
  try {
    const page = await searchCourses(form.query.value, form.level.value);
    count.textContent = `${page.totalElements} course${page.totalElements === 1 ? "" : "s"}`;
    results.innerHTML = page.totalElements === 0
      ? "<p>No course matches. Try another word.</p>"
      : page.content.map(courseCard).join("");
  } catch (error) {
    showError(results, error);
  } finally {
    results.removeAttribute("aria-busy");
  }
}

form.addEventListener("submit", (event) => {
  event.preventDefault();                       // stay on the page: no reload
  const query = new URLSearchParams({ query: form.query.value, level: form.level.value });
  history.replaceState(null, "", `?${query}`);
  show();
});

form.level.addEventListener("change", () => form.requestSubmit());

show();
