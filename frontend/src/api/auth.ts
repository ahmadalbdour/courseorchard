import { get, post, put } from "./client";
import type { AuthUser, Role, TokenResponse } from "./types";

export function login(email: string, password: string) {
  return post<TokenResponse>("/auth/login", { email, password });
}

export function register(fullName: string, email: string, password: string) {
  return post<TokenResponse>("/auth/register", { fullName, email, password });   // no role: always STUDENT
}

export function allUsers(token: string, signal?: AbortSignal) {
  return get<AuthUser[]>("/admin/users", { token, signal });
}

export function changeRole(userId: number, role: Role, token: string) {
  return put<AuthUser>(`/admin/users/${userId}/role`, { role }, { token });
}
