import { searchCourses } from "./api.js";
import { courseCard, showError } from "./ui.js";

const list = document.querySelector("#popular");

try {
  const page = await searchCourses();
  list.innerHTML = page.content.map(courseCard).join("");
} catch (error) {
  showError(list, error);
}
