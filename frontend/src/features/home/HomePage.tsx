import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router";
import { searchCourses } from "../../api/courses";
import { CourseCard } from "../../components/CourseCard";
import { ErrorMessage, Loading } from "../../components/Status";
import { useApi } from "../../hooks/useApi";

export function HomePage() {
  const navigate = useNavigate();
  const [query, setQuery] = useState("");
  const [courses] = useApi((signal) => searchCourses("", "", signal), []);

  function search(event: FormEvent) {
    event.preventDefault();
    navigate(`/courses?${new URLSearchParams({ query })}`);
  }

  return (
    <>
      <section className="hero">
        <div className="container">
          <h1>Learn anything, step by step</h1>
          <p>Short lessons, real projects and practice cards that remember what you forget.</p>
          <form className="search" role="search" onSubmit={search}>
            <label className="visually-hidden" htmlFor="home-query">Search courses</label>
            <input id="home-query" type="search" placeholder="What do you want to learn?"
                   value={query} onChange={(e) => setQuery(e.target.value)} />
            <button className="button" type="submit">Search</button>
          </form>
        </div>
      </section>
      <main className="container">
        <h2>Popular courses</h2>
        {courses.status === "loading" && <Loading what="courses" />}
        {courses.status === "error" && <ErrorMessage error={courses.error} />}
        {courses.status === "ready" && (
          <div className="grid">
            {courses.data.content.slice(0, 3).map((c) => <CourseCard key={c.id} course={c} />)}
          </div>
        )}
      </main>
    </>
  );
}
