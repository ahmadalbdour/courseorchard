// Small helpers that turn data into HTML. Used by every page.

/** "1 lesson", "5 lessons". */
export function plural(count, word) {
  return `${count} ${word}${count === 1 ? "" : "s"}`;
}

/** Escapes text before it goes into HTML: data must never become markup (like SQL injection, 6.9). */
export function escapeHtml(text) {
  return String(text)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

export function formatPrice(price) {
  return Number(price) === 0 ? "Free" : `$${price}`;
}

export function formatMinutes(minutes) {
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return h > 0 ? `${h} h ${m} min` : `${m} min`;
}

export function formatRating(rating) {
  return rating.count === 0 ? "No ratings yet" : `★ ${rating.average.toFixed(1)} (${rating.count})`;
}

export function levelBadge(level) {
  const css = level === "BEGINNER" ? "badge" : "badge badge-intermediate";
  const label = level.charAt(0) + level.slice(1).toLowerCase();
  return `<span class="${css}">${label}</span>`;
}

/** One course card (the same component on the home page and in the catalog). */
export function courseCard(course) {
  return `
    <article class="card">
      ${levelBadge(course.level)}
      <h3><a href="course.html?slug=${encodeURIComponent(course.slug)}">${escapeHtml(course.title)}</a></h3>
      <p>${escapeHtml(course.summary)}</p>
      <p class="meta">${escapeHtml(course.instructorName)} · ${plural(course.lessonCount, "lesson")} ·
         ${formatMinutes(course.totalMinutes)}</p>
      <p class="footer"><span>${formatPrice(course.price)}</span><span>${formatRating(course.rating)}</span></p>
    </article>`;
}

export function showError(element, error) {
  element.innerHTML = `<p class="message message-error">Sorry, something went wrong: ${escapeHtml(error.message)}</p>`;
}
