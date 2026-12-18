import { useEffect, useState, type ReactNode } from "react";
import { login as apiLogin, register as apiRegister } from "../../api/auth";
import { whenTokenExpires } from "../../api/client";
import type { AuthUser, TokenResponse } from "../../api/types";
import { UserContext } from "./user";

const KEY = "courseorchard.session";

interface Session {
  token: string;
  user: AuthUser;
  expiresAt: number; // ms since 1970, from expiresIn
}

/** Reads the saved session; an expired one is thrown away (the server would refuse it anyway). */
function savedSession(): Session | null {
  const text = sessionStorage.getItem(KEY);
  if (text === null) return null;
  const session = JSON.parse(text) as Session;
  return session.expiresAt > Date.now() ? session : null;
}

/**
 * Holds the login in ONE place. The token is kept in sessionStorage: it survives a reload, not a closed
 * tab. Any script on the page could read it, so XSS must never happen (7.7, 9.3, Content-Security-Policy).
 */
export function UserProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(savedSession);

  function start(answer: TokenResponse): AuthUser {
    const next = { token: answer.token, user: answer.user, expiresAt: Date.now() + answer.expiresIn * 1000 };
    sessionStorage.setItem(KEY, JSON.stringify(next));
    setSession(next);
    return answer.user;
  }

  function logout() {
    sessionStorage.removeItem(KEY);
    setSession(null);
  }

  // the API answered 401 to our token: it expired or was rejected → forget it
  useEffect(() => whenTokenExpires(logout), []);

  return (
    <UserContext value={{
      user: session?.user ?? null,
      token: session?.token ?? null,
      login: async (email, password) => start(await apiLogin(email, password)),
      register: async (fullName, email, password) => start(await apiRegister(fullName, email, password)),
      logout,
    }}>
      {children}
    </UserContext>
  );
}
