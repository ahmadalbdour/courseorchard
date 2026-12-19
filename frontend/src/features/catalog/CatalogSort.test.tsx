import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { jsonResponse, renderAt } from "../../test/render";

// Acceptance tests for catalog sorting, written BEFORE the code (A8).
const course = (id: number, title: string, price: string, average: number | null) => ({
  id, slug: `c${id}`, title, summary: "s", level: "BEGINNER", price, instructorName: "Oliver King",
  lessonCount: 1, totalMinutes: 10, rating: { average, count: average === null ? 0 : 3 },
});
const page = {
  content: [course(1, "Spring Boot", "29.99", 4.0), course(2, "Java from Zero", "0.00", null),
    course(3, "SQL", "9.99", 4.5)],
  page: 0, size: 20, totalElements: 3, totalPages: 1,
};
const titles = () => within(screen.getByTestId("catalog-grid")).getAllByRole("heading").map((h) => h.textContent);

describe("Catalog sorting", () => {
  it("keeps the server's order by default", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse(page));
    renderAt("/courses");
    await screen.findByText("3 courses");
    expect(titles()).toEqual(["Spring Boot", "Java from Zero", "SQL"]);
  });

  it("sorts by price as numbers, from the URL", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse(page));
    renderAt("/courses?sort=price");
    await screen.findByText("3 courses");
    expect(titles()).toEqual(["Java from Zero", "SQL", "Spring Boot"]);
  });

  it("puts the best rated first and unrated courses last", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse(page));
    renderAt("/courses?sort=rating");
    await screen.findByText("3 courses");
    expect(titles()).toEqual(["SQL", "Spring Boot", "Java from Zero"]);
  });

  it("sorts on the page without asking the server again", async () => {
    const fetch = vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse(page));
    renderAt("/courses");
    await screen.findByText("3 courses");
    await userEvent.selectOptions(screen.getByRole("combobox", { name: "Sort by" }), "title");
    // dictionary order for people (localeCompare): "Spring" before "SQL" because p < q, case ignored
    expect(titles()).toEqual(["Java from Zero", "Spring Boot", "SQL"]);
    expect(fetch).toHaveBeenCalledTimes(1);
  });
});
