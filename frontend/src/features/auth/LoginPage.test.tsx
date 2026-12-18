import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { jsonResponse, renderAt } from "../../test/render";

const sara = { token: "header.payload.signature", tokenType: "Bearer", expiresIn: 3600,
  user: { id: 4, fullName: "Sara Fox", email: "sara@example.com", role: "STUDENT" } };

describe("LoginPage", () => {
  beforeEach(() => sessionStorage.clear());

  it("shows the server's message for a wrong password", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(
      jsonResponse({ title: "Login failed", status: 401, detail: "Invalid email or password" }, 401));
    renderAt("/login");

    await userEvent.type(screen.getByLabelText("Email"), "sara@example.com");
    await userEvent.type(screen.getByLabelText("Password"), "wrong-password");
    await userEvent.click(screen.getByRole("button", { name: "Log in" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Invalid email or password");
    expect(sessionStorage.getItem("courseorchard.session")).toBeNull();
  });

  it("logs in, keeps the token and goes to the student's page", async () => {
    const fetch = vi.spyOn(globalThis, "fetch").mockImplementation(async (input) =>
      String(input).endsWith("/auth/login") ? jsonResponse(sara) : jsonResponse([]));
    renderAt("/login");

    await userEvent.type(screen.getByLabelText("Email"), "sara@example.com");
    await userEvent.type(screen.getByLabelText("Password"), "correct-horse-1");
    await userEvent.click(screen.getByRole("button", { name: "Log in" }));

    expect(await screen.findByRole("heading", { name: "My learning" })).toBeInTheDocument();
    expect(screen.getByText("Sara Fox · student")).toBeInTheDocument();
    const [, init] = fetch.mock.calls.at(-1)!;                  // the dashboard's request
    expect(new Headers(init?.headers).get("Authorization")).toBe("Bearer header.payload.signature");
  });
});

describe("RequireRole", () => {
  beforeEach(() => sessionStorage.clear());

  it("sends a visitor to the login page", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse([]));
    renderAt("/dashboard");

    expect(await screen.findByRole("heading", { name: "Log in" })).toBeInTheDocument();
  });

  it("tells a student that the admin page is not for them", async () => {
    sessionStorage.setItem("courseorchard.session", JSON.stringify({ ...sara, expiresAt: Date.now() + 60_000 }));
    vi.spyOn(globalThis, "fetch").mockResolvedValue(jsonResponse([]));
    renderAt("/admin");

    expect(await screen.findByRole("heading", { name: "Not for your role" })).toBeInTheDocument();
  });
});
