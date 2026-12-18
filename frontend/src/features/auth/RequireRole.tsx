import type { ReactNode } from "react";
import { Navigate, useLocation } from "react-router";
import type { Role } from "../../api/types";
import { useUser } from "./user";

/**
 * Shows the page only to logged-in users with one of the roles. This is for a good user experience:
 * the real protection is on the server (SecurityConfig), because anyone can call the API without this page.
 */
export function RequireRole({ roles, children }: { roles: Role[]; children: ReactNode }) {
  const { user } = useUser();
  const location = useLocation();
  if (user === null) {
    return <Navigate to={`/login?${new URLSearchParams({ next: location.pathname })}`} replace />;
  }
  if (!roles.includes(user.role)) {
    return (
      <main className="container">
        <h1>Not for your role</h1>
        <p>This page is for {roles.map((r) => r.toLowerCase()).join(" or ")} accounts.</p>
      </main>
    );
  }
  return children;
}
