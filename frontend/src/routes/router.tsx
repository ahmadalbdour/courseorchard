import { createBrowserRouter } from "react-router";
import { Layout } from "../components/Layout";
import { LoginPage } from "../features/auth/LoginPage";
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
      { path: "/dashboard", element: <DashboardPage /> },
      { path: "/learn/:courseId/:lessonId?", element: <LearnPage /> },
      { path: "/instructor", element: <InstructorPage /> },
      { path: "/login", element: <LoginPage /> },
      { path: "*", element: <NotFoundPage /> },
    ],
  },
];

export const router = createBrowserRouter(routes);
