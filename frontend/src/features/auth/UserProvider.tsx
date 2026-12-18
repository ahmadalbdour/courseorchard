import { useState, type ReactNode } from "react";
import { DEMO_USERS, UserContext, type DemoUser } from "./user";

const KEY = "courseorchard.demoUserId";

function savedUser(): DemoUser {
  const id = Number(sessionStorage.getItem(KEY));
  return DEMO_USERS.find((u) => u.id === id) ?? DEMO_USERS[0]!;
}

/**
 * Keeps the current user in ONE place; every page below can read it (React context).
 * State lives in memory and a reload would forget it, so the choice is also kept in sessionStorage.
 */
export function UserProvider({ children }: { children: ReactNode }) {
  const [user, setUserState] = useState<DemoUser>(savedUser);   // a function: read storage only once

  function setUser(next: DemoUser) {
    sessionStorage.setItem(KEY, String(next.id));
    setUserState(next);
  }

  return <UserContext value={{ user, setUser }}>{children}</UserContext>;
}
