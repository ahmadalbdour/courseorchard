export function Loading({ what }: { what: string }) {
  return <p role="status">Loading {what}…</p>;
}

export function ErrorMessage({ error }: { error: Error }) {
  return <p className="message message-error" role="alert">Sorry, something went wrong: {error.message}</p>;
}
