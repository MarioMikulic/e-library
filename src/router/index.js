import Vue from "vue";
import VueRouter from "vue-router";
import store from "@/store";

import AdminDashboard from "@/components/AdminDashboard.vue";
import UserManagement from "@/components/UserManagement.vue";
import BookManagement from "@/components/BookManagement.vue";
import GenreManagement from "@/components/GenreManagement.vue";

Vue.use(VueRouter);

const routes = [
  {
    path: "/login",
    name: "login",
    component: () => import("../views/Login.vue"),
  },
  {
    path: "/admin",
    component: AdminDashboard,
    children: [
      {
        path: "users",
        component: UserManagement,
        name: "admin-users",
        meta: { requiresAuth: true },
      },
      {
        path: "books",
        component: BookManagement,
        name: "admin-books",
        meta: { requiresAuth: true },
      },
      {
        path: "genres",
        component: GenreManagement,
        name: "admin-genres",
        meta: { requiresAuth: true },
      },
    ],
  },
];

const router = new VueRouter({
  mode: "history",
  base: process.env.BASE_URL,
  routes,
});

router.beforeEach((to, from, next) => {
  if (to.matched.some((record) => record.meta.requiresAuth)) {
    if (!store.state.isAuthenticated) {
      next({ path: "/login" });
    } else {
      next();
    }
  } else {
    next();
  }
});

export default router;
