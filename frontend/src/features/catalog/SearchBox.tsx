import { useEffect, useState } from "react";
import { Link } from "react-router";
import { suggestCourses } from "../../api/courses";
import type { CourseLink } from "../../api/types";

/** A search input that suggests course titles while you type (300 ms after the last key). */
export function SearchBox({ value, onChange }: { value: string; onChange: (value: string) => void }) {
  const prefix = value.trim();
  const [focused, setFocused] = useState(false);
  const [found, setFound] = useState<{ prefix: string; items: CourseLink[] }>({ prefix: "", items: [] });

  useEffect(() => {
    if (prefix.length < 2) return;                         // too short: nothing to ask
    const controller = new AbortController();
    const timer = setTimeout(() => {                       // debounce: wait until typing stops
      suggestCourses(prefix, controller.signal)
        .then((items) => setFound({ prefix, items }))
        .catch(() => setFound({ prefix, items: [] }));
    }, 300);
    return () => {                                         // a new key: cancel the old timer and request
      clearTimeout(timer);
      controller.abort();
    };
  }, [prefix]);

  // derived during render: show only the suggestions that belong to what is typed now
  const suggestions = focused && prefix.length >= 2 && found.prefix === prefix ? found.items : [];

  return (
    <div className="suggest">
      <label className="visually-hidden" htmlFor="query">Search courses</label>
      <input id="query" type="search" placeholder="Search by title or topic" autoComplete="off"
             value={value} onChange={(e) => onChange(e.target.value)}
             onFocus={() => setFocused(true)} onBlur={() => setFocused(false)} />
      {suggestions.length > 0 && (
        // onMouseDown: keep the focus in the input, so the click on a link is not lost by onBlur
        <ul className="suggestions" aria-label="Suggestions" onMouseDown={(e) => e.preventDefault()}>
          {suggestions.map((s) => (
            <li key={s.slug}><Link to={`/courses/${s.slug}`}>{s.title}</Link></li>
          ))}
        </ul>
      )}
    </div>
  );
}
