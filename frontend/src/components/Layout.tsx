import { NavLink, Outlet } from "react-router";
import { DEMO_USERS, useUser } from "../features/auth/user";

/** Header + page + footer: every route is shown inside <Outlet />. */
export function Layout() {
  const { user, setUser } = useUser();
  return (
    <>
      <header className="site-header">
        <div className="container">
          <NavLink className="logo" to="/">Course<span>Orchard</span></NavLink>
          <nav aria-label="Main">
            <ul className="nav">
              <li><NavLink to="/" end>Home</NavLink></li>
              <li><NavLink to="/courses">Courses</NavLink></li>
              {user.role === "STUDENT" && <li><NavLink to="/dashboard">My learning</NavLink></li>}
              {user.role === "INSTRUCTOR" && <li><NavLink to="/instructor">Teach</NavLink></li>}
              <li><NavLink to="/login">Log in</NavLink></li>
            </ul>
          </nav>
          <div className="acting-as">
            <label htmlFor="acting-as">Acting as</label>
            <select id="acting-as" value={user.id}
                    onChange={(e) => setUser(DEMO_USERS.find((u) => u.id === Number(e.target.value))!)}>
              {DEMO_USERS.map((u) => (
                <option key={u.id} value={u.id}>{u.name} ({u.role.toLowerCase()})</option>
              ))}
            </select>
          </div>
        </div>
      </header>
      <Outlet />
      <footer className="site-footer">
        <p>CourseOrchard · built step by step in the book Console to Cloud</p>
      </footer>
    </>
  );
}
