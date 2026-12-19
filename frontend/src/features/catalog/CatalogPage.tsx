import { useState, type FormEvent } from "react";
import { useSearchParams } from "react-router";
import { searchCourses } from "../../api/courses";
import type { Level } from "../../api/types";
import { CourseCard } from "../../components/CourseCard";
import { ErrorMessage, Loading } from "../../components/Status";
import { useApi } from "../../hooks/useApi";
import { plural } from "../../lib/format";
import { sortCourses, type CourseSort } from "../../lib/sort";
import { SearchBox } from "./SearchBox";

export function CatalogPage() {
  // /courses?query=java&level=BEGINNER: the filters live in the URL, so a search can be shared (7.7)
  const [params, setParams] = useSearchParams();
  const query = params.get("query") ?? "";
  const level = (params.get("level") ?? "") as Level | "";
  const sort = (params.get("sort") ?? "") as CourseSort;
  const [typed, setTyped] = useState(query);
  const [page] = useApi((signal) => searchCourses(query, level, signal), [query, level]);

  function submit(event: FormEvent) {
    event.preventDefault();
    setParams({ query: typed, level, sort });
  }

  return (
    <main className="container">
      <h1>Courses</h1>
      <form className="search" role="search" onSubmit={submit}>
        <SearchBox value={typed} onChange={setTyped} />
        <label className="visually-hidden" htmlFor="level">Level</label>
        <select id="level" value={level} onChange={(e) => setParams({ query: typed, level: e.target.value, sort })}>
          <option value="">All levels</option>
          <option value="BEGINNER">Beginner</option>
          <option value="INTERMEDIATE">Intermediate</option>
          <option value="ADVANCED">Advanced</option>
        </select>
        <label className="visually-hidden" htmlFor="sort">Sort by</label>
        <select id="sort" value={sort} onChange={(e) => setParams({ query, level, sort: e.target.value })}>
          <option value="">Default</option>
          <option value="price">Price (low to high)</option>
          <option value="rating">Best rated</option>
          <option value="title">Title (A-Z)</option>
        </select>
        <button className="button" type="submit">Search</button>
      </form>
      {page.status === "loading" && <Loading what="courses" />}
      {page.status === "error" && <ErrorMessage error={page.error} />}
      {page.status === "ready" && (
        <>
          <p className="meta" role="status">{plural(page.data.totalElements, "course")}</p>
          {page.data.totalElements === 0
            ? <p>No course matches. Try another word.</p>
            : <div className="grid" data-testid="catalog-grid">
                {sortCourses(page.data.content, sort).map((c) => <CourseCard key={c.id} course={c} />)}
              </div>}
        </>
      )}
    </main>
  );
}
