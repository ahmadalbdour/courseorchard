import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { describe, expect, it } from "vitest";
import type { CourseSummary } from "../api/types";
import { CourseCard } from "./CourseCard";

const java: CourseSummary = {
  id: 1, slug: "java-from-zero", title: "Java from Zero", summary: "Your first steps in programming with Java.",
  level: "BEGINNER", price: "0.00", instructorName: "Oliver King", lessonCount: 5, totalMinutes: 115,
  rating: { average: 4.5, count: 2 },
};

describe("CourseCard", () => {
  it("shows the course and links to its page", () => {
    render(<MemoryRouter><CourseCard course={java} /></MemoryRouter>);

    expect(screen.getByRole("link", { name: "Java from Zero" })).toHaveAttribute("href", "/courses/java-from-zero");
    expect(screen.getByText("Oliver King · 5 lessons · 1 h 55 min")).toBeInTheDocument();
    expect(screen.getByText("Free")).toBeInTheDocument();
    expect(screen.getByText("★ 4.5 (2)")).toBeInTheDocument();
  });

  it("shows a title as text, never as HTML", () => {
    const attack = { ...java, title: '<img src=x onerror="alert(1)">' };
    const { container } = render(<MemoryRouter><CourseCard course={attack} /></MemoryRouter>);

    expect(screen.getByRole("link", { name: attack.title })).toBeInTheDocument();
    expect(container.querySelector("img")).toBeNull();           // the XSS of 7.7 cannot happen
  });
});
