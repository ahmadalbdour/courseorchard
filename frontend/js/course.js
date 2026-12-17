import { getCourse, getLearningPath } from "./api.js";
import { escapeHtml, formatMinutes, formatPrice, formatRating, levelBadge, showError } from "./ui.js";

const page = document.querySelector("#course");
const slug = new URLSearchParams(window.location.search).get("slug");

try {
  if (!slug) {
    throw new Error("no course was chosen");
  }
  const course = await getCourse(slug);
  const path = await getLearningPath(course.id);
  document.title = `${course.title} · CourseOrchard`;
  page.innerHTML = `
    <p><a href="courses.html">← All courses</a></p>
    <div class="course-layout">
      <div>
        ${levelBadge(course.level)}
        <h1>${escapeHtml(course.title)}</h1>
        <p>${escapeHtml(course.summary)}</p>
        <p class="meta">Taught by <strong>${escapeHtml(course.instructor.fullName)}</strong> ·
           ${formatRating(course.rating)}</p>
        <h2>Lessons</h2>
        <ol class="lessons">
          ${course.lessons.map((l) => `
            <li><span>${escapeHtml(l.title)}</span><span>${formatMinutes(l.durationMinutes)}</span></li>`).join("")}
        </ol>
      </div>
      <aside class="panel">
        <p><strong>${formatPrice(course.price)}</strong> · ${course.lessons.length} lessons ·
           ${formatMinutes(course.totalMinutes)}</p>
        <button class="button" id="enroll" type="button">Enroll</button>
        <p id="enroll-message" role="status"></p>
        ${path.steps.length > 1 ? `
          <h3>Your learning path</h3>
          <ol>${path.steps.map((s) => `
            <li><a href="course.html?slug=${encodeURIComponent(s.slug)}">${escapeHtml(s.title)}</a>
                (${formatMinutes(s.totalMinutes)})</li>`).join("")}
          </ol>
          <p class="meta">Total: ${formatMinutes(path.totalMinutes)}</p>` : ""}
      </aside>
    </div>`;
  document.querySelector("#enroll").addEventListener("click", () => {
    document.querySelector("#enroll-message").innerHTML =
      'Please <a href="login.html">log in</a> to enroll. (Accounts arrive with the real API.)';
  });
} catch (error) {
  showError(page, error);
}
