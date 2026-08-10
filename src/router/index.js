import { createRouter, createWebHistory } from "vue-router";
import store from "@/store";

import AdminDashboard from "@/components/AdminDashboard.vue";
import UserManagement from "@/components/UserManagement.vue";
import BookManagement from "@/components/BookManagement.vue";
import GenreManagement from "@/components/GenreManagement.vue";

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
    name: "librarian-placeholder",
    component: () => import("../views/RolePlaceholder.vue"),
    meta: {
      requiresAuth: true,
      role: "KNJIZNICAR",
      title: "Knjiznicarsko sucelje jos nije implementirano.",
    },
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
