import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { jsonResponse, renderAt } from "../../test/render";

const page = {
  content: [{
    id: 3, slug: "spring-boot-rest-apis", title: "Spring Boot: REST APIs", summary: "Build the backend.",
    level: "INTERMEDIATE", price: "29.99", instructorName: "Oliver King", lessonCount: 3, totalMinutes: 75,
    rating: { average: null, count: 0 },
  }],
  page: 0, size: 20, totalElements: 1, totalPages: 1,
};

describe("CatalogPage", () => {
  it("asks the API with the words from the URL and shows the cards", async () => {
    const fetch = vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse(page));

    renderAt("/courses?query=spring&level=INTERMEDIATE");

    expect(await screen.findByRole("link", { name: "Spring Boot: REST APIs" })).toBeInTheDocument();
    expect(screen.getByText("1 course")).toBeInTheDocument();
    expect(fetch).toHaveBeenCalledWith("/api/v1/courses?query=spring&level=INTERMEDIATE", expect.anything());
  });

  it("searches again when the form is sent", async () => {
    const fetch = vi.spyOn(globalThis, "fetch").mockImplementation(async () => jsonResponse(page));
    renderAt("/courses");
    await screen.findByText("1 course");

    await userEvent.type(screen.getByRole("searchbox", { name: "Search courses" }), "java");
    await userEvent.click(screen.getByRole("button", { name: "Search" }));

    expect(fetch).toHaveBeenLastCalledWith("/api/v1/courses?query=java&level=", expect.anything());
  });

  it("suggests titles while typing, after a short pause", async () => {
    const fetch = vi.spyOn(globalThis, "fetch").mockImplementation(async (input) =>
      String(input).includes("/suggest")
        ? jsonResponse([{ slug: "spring-boot-rest-apis", title: "Spring Boot: REST APIs" }])
        : jsonResponse(page));
    renderAt("/courses");
    await screen.findByText("1 course");

    await userEvent.type(screen.getByRole("searchbox", { name: "Search courses" }), "sp");

    const list = await screen.findByRole("list", { name: "Suggestions" });
    expect(list).toHaveTextContent("Spring Boot: REST APIs");
    expect(fetch).toHaveBeenCalledWith("/api/v1/courses/suggest?prefix=sp", expect.anything());
  });

  it("shows the server's message when the API fails", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(
      jsonResponse({ title: "Server error", status: 500, detail: "Something went wrong on our side." }, 500));

    renderAt("/courses");

    expect(await screen.findByRole("alert")).toHaveTextContent("Something went wrong on our side.");
  });
});
