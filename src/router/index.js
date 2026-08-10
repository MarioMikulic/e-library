import { createRouter, createWebHistory } from "vue-router";
import store from "@/store";

import AdminDashboard from "@/components/AdminDashboard.vue";
import UserManagement from "@/components/UserManagement.vue";
import BookManagement from "@/components/BookManagement.vue";
import GenreManagement from "@/components/GenreManagement.vue";
import LibrarianDashboard from "@/components/LibrarianDashboard.vue";
import LibrarianStudents from "@/components/LibrarianStudents.vue";
import LibrarianStudentPlaceholder from "@/components/LibrarianStudentPlaceholder.vue";

function getHomePath() {
  if (!store.state.isAuthenticated) {
    return "/login";
  }
  if (store.state.role === "ADMIN") {
    return "/admin";
  }
  if (store.state.role === "KNJIZNICAR") {
    return "/knjiznicar";
  }
  if (store.state.role === "STUDENT") {
    return "/student";
  }
  return "/login";
}

const routes = [
  {
    path: "/",
    redirect: getHomePath,
  },
  {
    path: "/login",
    name: "login",
    component: () => import("../views/Login.vue"),
  },
  {
    path: "/admin",
    component: AdminDashboard,
    meta: { requiresAuth: true, role: "ADMIN" },
    children: [
      {
        path: "users",
        component: UserManagement,
        name: "admin-users",
      },
      {
        path: "books",
        component: BookManagement,
        name: "admin-books",
      },
      {
        path: "genres",
        component: GenreManagement,
        name: "admin-genres",
      },
    ],
  },
  {
    path: "/knjiznicar",
    component: LibrarianDashboard,
    meta: { requiresAuth: true, role: "KNJIZNICAR" },
    children: [
      {
        path: "books",
        component: BookManagement,
        name: "librarian-books",
      },
      {
        path: "students",
        component: LibrarianStudents,
        name: "librarian-students",
      },
      {
        path: "students/:id",
        component: LibrarianStudentPlaceholder,
        name: "librarian-student-placeholder",
      },
    ],
  },
  {
    path: "/student",
    name: "student-placeholder",
    component: () => import("../views/RolePlaceholder.vue"),
    meta: {
      requiresAuth: true,
      role: "STUDENT",
      title: "Studentsko sucelje jos nije implementirano.",
    },
  },
];

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes,
});

router.beforeEach((to, from, next) => {
  if (to.name === "login" && store.state.isAuthenticated) {
    next({ path: getHomePath() });
    return;
  }

  if (to.matched.some((record) => record.meta.requiresAuth)) {
    if (!store.state.isAuthenticated) {
      next({ path: "/login" });
      return;
    }

    const unauthorized = to.matched.some(
      (record) => record.meta.role && record.meta.role !== store.state.role
    );

    if (unauthorized) {
      next({ path: getHomePath() });
      return;
    }
  }

  next();
});

export default router;
