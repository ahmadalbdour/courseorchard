import { createContext, useContext } from "react";
import type { AuthUser } from "../../api/types";

// Chapter 10: the current user comes from a real login (a JWT signed by the server).
// The "Acting as" list of v2.0 is gone; the pages still call useUser().

export interface AuthState {
  user: AuthUser | null;                 // null = nobody logged in
  token: string | null;
  login: (email: string, password: string) => Promise<AuthUser>;
  register: (fullName: string, email: string, password: string) => Promise<AuthUser>;
  logout: () => void;
}

export const UserContext = createContext<AuthState | null>(null);

/** The login state, from any component under <UserProvider>. */
export function useUser(): AuthState {
  const state = useContext(UserContext);
  if (state === null) {
    throw new Error("useUser() must be used inside <UserProvider>");
  }
  return state;
}

/** For pages behind <RequireRole>: the user and the token are there for sure. */
export function useSession(): { user: AuthUser; token: string } {
  const { user, token } = useUser();
  if (user === null || token === null) {
    throw new Error("useSession() needs a logged-in user: wrap the page in <RequireRole>");
  }
  return { user, token };
}
