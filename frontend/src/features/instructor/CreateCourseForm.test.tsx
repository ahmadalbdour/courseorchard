import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { jsonResponse } from "../../test/render";
import { CreateCourseForm } from "./CreateCourseForm";

describe("CreateCourseForm", () => {
  it("checks the fields in the browser before calling the server", async () => {
    const fetch = vi.spyOn(globalThis, "fetch");
    render(<CreateCourseForm token="test-token" onCreated={() => {}} />);

    await userEvent.click(screen.getByRole("button", { name: "Create course" }));

    expect(screen.getByLabelText("Title")).toHaveAttribute("aria-invalid", "true");
    expect(screen.getByText("must not be blank", { selector: "#title-error" })).toBeInTheDocument();
    expect(fetch).not.toHaveBeenCalled();
  });

  it("shows the server's field errors next to the fields", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse({
      title: "Invalid request", status: 400, detail: "Some fields are not valid.",
      errors: { title: "size must be between 0 and 120" },
    }, 400));
    render(<CreateCourseForm token="test-token" onCreated={() => {}} />);

    await userEvent.type(screen.getByLabelText("Title"), "Docker for Java");
    await userEvent.type(screen.getByLabelText("Summary"), "Containers step by step.");
    await userEvent.click(screen.getByRole("button", { name: "Create course" }));

    expect(await screen.findByText("size must be between 0 and 120")).toBeInTheDocument();
  });

  it("sends the course as JSON with the bearer token and reports the new draft", async () => {
    const created = vi.fn();
    const fetch = vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse({ id: 5, title: "Docker for Java" }, 201));
    render(<CreateCourseForm token="test-token" onCreated={created} />);

    await userEvent.type(screen.getByLabelText("Title"), "Docker for Java");
    await userEvent.type(screen.getByLabelText("Summary"), "Containers step by step.");
    await userEvent.clear(screen.getByLabelText("Price ($)"));
    await userEvent.type(screen.getByLabelText("Price ($)"), "19.99");
    await userEvent.click(screen.getByRole("button", { name: "Create course" }));

    expect(await screen.findByText('Created "Docker for Java" as a draft.')).toBeInTheDocument();
    const [url, init] = fetch.mock.calls[0]!;
    expect(url).toBe("/api/v1/courses");
    expect(new Headers(init?.headers).get("Authorization")).toBe("Bearer test-token");
    expect(JSON.parse(String(init?.body))).toEqual(
      { title: "Docker for Java", summary: "Containers step by step.", level: "BEGINNER", price: 19.99 });
    expect(created).toHaveBeenCalledOnce();
  });
});
