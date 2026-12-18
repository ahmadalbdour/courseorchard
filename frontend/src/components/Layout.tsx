import { NavLink, Outlet, useNavigate } from "react-router";
import { useUser } from "../features/auth/user";

/** Header + page + footer: every route is shown inside <Outlet />. */
export function Layout() {
  const { user, logout } = useUser();
  const navigate = useNavigate();

  function onLogout() {
    logout();
    navigate("/");
  }

  return (
    <>
      <header className="site-header">
        <div className="container">
          <NavLink className="logo" to="/">Course<span>Orchard</span></NavLink>
          <nav aria-label="Main">
            <ul className="nav">
              <li><NavLink to="/" end>Home</NavLink></li>
              <li><NavLink to="/courses">Courses</NavLink></li>
              {user?.role === "STUDENT" && <li><NavLink to="/dashboard">My learning</NavLink></li>}
              {user?.role === "INSTRUCTOR" && <li><NavLink to="/instructor">Teach</NavLink></li>}
              {user?.role === "ADMIN" && <li><NavLink to="/admin">Users</NavLink></li>}
              {user === null && <li><NavLink to="/login">Log in</NavLink></li>}
              {user === null && <li><NavLink to="/register">Register</NavLink></li>}
            </ul>
          </nav>
          {user !== null && (
            <div className="user-menu">
              <span>{user.fullName} · {user.role.toLowerCase()}</span>
              <button className="button button-secondary" type="button" onClick={onLogout}>Log out</button>
            </div>
          )}
        </div>
      </header>
      <Outlet />
      <footer className="site-footer">
        <p>CourseOrchard · built step by step in the book Console to Cloud</p>
      </footer>
    </>
  );
}
