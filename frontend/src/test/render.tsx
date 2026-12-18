import { render } from "@testing-library/react";
import { createMemoryRouter, RouterProvider } from "react-router";
import { UserProvider } from "../features/auth/UserProvider";
import { routes } from "../routes/router";

/** Renders the real app at one address, in memory (no browser, no server). */
export function renderAt(url: string) {
  const router = createMemoryRouter(routes, { initialEntries: [url] });
  return render(<UserProvider><RouterProvider router={router} /></UserProvider>);
}

/** A fake fetch answer, like the in-memory fakes of 5.7. */
export function jsonResponse(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": status < 400 ? "application/json" : "application/problem+json" },
  });
}
