import { Link } from "react-router";

export function NotFoundPage() {
  return (
    <main className="container">
      <h1>Page not found</h1>
      <p>This address does not exist. <Link to="/">Go to the home page</Link>.</p>
    </main>
  );
}
