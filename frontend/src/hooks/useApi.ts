import { useCallback, useEffect, useState } from "react";

/** The three states every request goes through: the page shows one of them. */
export type Loadable<T> =
  | { status: "loading" }
  | { status: "error"; error: Error }
  | { status: "ready"; data: T };

/**
 * Loads data when the component appears and again when a key changes.
 * keys: the simple values the request depends on (a slug, a user id ...).
 * The old request is cancelled (AbortController) when the keys change or the page closes.
 */
export function useApi<T>(load: (signal: AbortSignal) => Promise<T>, keys: (string | number)[]) {
  const [version, setVersion] = useState(0);
  const key = JSON.stringify([...keys, version]);
  const [result, setResult] = useState<{ key: string; value: Loadable<T> } | null>(null);

  useEffect(() => {
    const controller = new AbortController();
    load(controller.signal)
      .then((data) => setResult({ key, value: { status: "ready", data } }))
      .catch((error: unknown) => {
        if (!controller.signal.aborted) {
          const e = error instanceof Error ? error : new Error(String(error));
          setResult({ key, value: { status: "error", error: e } });
        }
      });
    return () => controller.abort();
    // load is a new function on every render; the key says when to load again
  }, [key]); // eslint-disable-line react-hooks/exhaustive-deps

  const reload = useCallback(() => setVersion((v) => v + 1), []);
  // an answer for older keys is not shown: while the new one loads, the state is "loading"
  const state: Loadable<T> = result?.key === key ? result.value : { status: "loading" };
  return [state, reload] as const;
}
