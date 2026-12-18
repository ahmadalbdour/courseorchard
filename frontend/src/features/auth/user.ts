import { createContext, useContext } from "react";

// TEMPORARY until Chapter 10: choose who you are from a list. Login with a password and a token
// (JWT) replaces this file; the pages keep calling useUser().
export interface DemoUser {
  id: number;
  name: string;
  role: "STUDENT" | "INSTRUCTOR";
}

export const DEMO_USERS: DemoUser[] = [
  { id: 5, name: "Walter Nelson", role: "STUDENT" },
  { id: 4, name: "Sara Fox", role: "STUDENT" },
  { id: 2, name: "Oliver King", role: "INSTRUCTOR" },
];

export interface UserState {
  user: DemoUser;
  setUser: (user: DemoUser) => void;
}

export const UserContext = createContext<UserState | null>(null);

/** The current user, from any component under <UserProvider>. */
export function useUser(): UserState {
  const state = useContext(UserContext);
  if (state === null) {
    throw new Error("useUser() must be used inside <UserProvider>");
  }
  return state;
}
