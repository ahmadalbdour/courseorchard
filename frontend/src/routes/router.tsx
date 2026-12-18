import { createBrowserRouter } from "react-router";
import { Layout } from "../components/Layout";
import { AdminPage } from "../features/admin/AdminPage";
import { LoginPage } from "../features/auth/LoginPage";
import { RegisterPage } from "../features/auth/RegisterPage";
import { RequireRole } from "../features/auth/RequireRole";
import { CatalogPage } from "../features/catalog/CatalogPage";
import { CoursePage } from "../features/courses/CoursePage";
import { HomePage } from "../features/home/HomePage";
import { InstructorPage } from "../features/instructor/InstructorPage";
import { DashboardPage } from "../features/learning/DashboardPage";
import { LearnPage } from "../features/learning/LearnPage";
import { NotFoundPage } from "./NotFoundPage";

// One table of every address in the app (plan, section 7). Layout wraps them all.
export const routes = [
  {
    element: <Layout />,
    children: [
      { path: "/", element: <HomePage /> },
      { path: "/courses", element: <CatalogPage /> },
      { path: "/courses/:slug", element: <CoursePage /> },
      { path: "/dashboard", element: <RequireRole roles={["STUDENT"]}><DashboardPage /></RequireRole> },
      { path: "/learn/:courseId/:lessonId?", element: <RequireRole roles={["STUDENT"]}><LearnPage /></RequireRole> },
      { path: "/instructor", element: <RequireRole roles={["INSTRUCTOR", "ADMIN"]}><InstructorPage /></RequireRole> },
      { path: "/admin", element: <RequireRole roles={["ADMIN"]}><AdminPage /></RequireRole> },
      { path: "/login", element: <LoginPage /> },
      { path: "/register", element: <RegisterPage /> },
      { path: "*", element: <NotFoundPage /> },
    ],
  },
];

export const router = createBrowserRouter(routes);
