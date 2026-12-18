import { useState } from "react";
import { allUsers, changeRole } from "../../api/auth";
import type { Role } from "../../api/types";
import { ErrorMessage, Loading } from "../../components/Status";
import { useApi } from "../../hooks/useApi";
import { useSession } from "../auth/user";

const ROLES: Role[] = ["STUDENT", "INSTRUCTOR", "ADMIN"];

/** Admin only (RequireRole here, hasRole("ADMIN") on the server): list users, change a role. */
export function AdminPage() {
  const { user, token } = useSession();
  const [users, reload] = useApi((signal) => allUsers(token, signal), [token]);
  const [message, setMessage] = useState("");

  async function onChange(id: number, role: Role) {
    setMessage("");
    try {
      const changed = await changeRole(id, role, token);
      setMessage(`${changed.fullName} is now ${changed.role.toLowerCase()}. It applies from their next login.`);
      reload();
    } catch (error) {
      setMessage(error instanceof Error ? error.message : String(error));
    }
  }

  return (
    <main className="container">
      <h1>Users</h1>
      {users.status === "loading" && <Loading what="users" />}
      {users.status === "error" && <ErrorMessage error={users.error} />}
      {users.status === "ready" && (
        <table className="table">
          <thead><tr><th>Name</th><th>Email</th><th>Role</th></tr></thead>
          <tbody>
            {users.data.map((u) => (
              <tr key={u.id}>
                <td>{u.fullName}</td>
                <td>{u.email}</td>
                <td>
                  <label className="visually-hidden" htmlFor={`role-${u.id}`}>Role of {u.fullName}</label>
                  <select id={`role-${u.id}`} value={u.role} disabled={u.id === user.id}
                          onChange={(e) => onChange(u.id, e.target.value as Role)}>
                    {ROLES.map((r) => <option key={r} value={r}>{r.toLowerCase()}</option>)}
                  </select>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <p role="status">{message}</p>
    </main>
  );
}
