import type { Problem } from "./types";

// The ONLY place that knows where the API lives. In development Vite forwards /api to
// Spring Boot on port 8080 (vite.config.ts), so the browser never leaves its own origin.
export const BASE_URL = "/api/v1";

/** An HTTP error with the server's problem details, so a form can show field messages. */
export class ApiError extends Error {
  readonly status: number;
  readonly problem: Problem | null;

  constructor(status: number, problem: Problem | null, path: string) {
    super(problem?.detail ?? `HTTP ${status} for ${path}`);
    this.name = "ApiError";
    this.status = status;
    this.problem = problem;
  }
}

export interface RequestOptions {
  token?: string; // the JWT from login (Chapter 10): who is calling, signed by the server
  signal?: AbortSignal; // lets a page cancel a request it no longer needs
}

// Called when the server answers 401 to a request that HAD a token: the token expired → log out.
let onExpired: () => void = () => {};
export function whenTokenExpires(handler: () => void) {
  onExpired = handler;
}

async function request<T>(path: string, init: RequestInit, options: RequestOptions): Promise<T> {
  const headers = new Headers(init.headers);
  if (init.body !== undefined) {
    headers.set("Content-Type", "application/json");
  }
  if (options.token !== undefined) {
    headers.set("Authorization", `Bearer ${options.token}`);
  }
  const response = await fetch(BASE_URL + path, { ...init, headers, signal: options.signal });
  if (!response.ok) {
    const problem = (await response.json().catch(() => null)) as Problem | null;
    if (response.status === 401 && options.token !== undefined) {
      onExpired();
    }
    throw new ApiError(response.status, problem, path);
  }
  return (await response.json()) as T;
}

export function get<T>(path: string, options: RequestOptions = {}): Promise<T> {
  return request<T>(path, {}, options);
}

export function post<T>(path: string, body: unknown, options: RequestOptions = {}): Promise<T> {
  return request<T>(path, { method: "POST", body: body === undefined ? undefined : JSON.stringify(body) },
    options);
}

export function put<T>(path: string, body: unknown, options: RequestOptions): Promise<T> {
  return request<T>(path, { method: "PUT", body: JSON.stringify(body) }, options);
}
