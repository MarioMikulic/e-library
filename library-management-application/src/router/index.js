import { createRouter, createWebHistory } from 'vue-router';
import store from '@/store';

import AdminDashboard from '@/components/AdminDashboard';
import UserManagement from '@/components/UserManagement';
import BookManagement from '@/components/BookManagement';
import GenreManagement from '@/components/GenreManagement';

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue'),
  },
  {
    path: '/admin',
    component: AdminDashboard,
    children: [
      {
        path: 'users',
        component: UserManagement,
        name: 'admin-users',
        meta: { requiresAuth: true },
      },
      {
        path: 'books',
        component: BookManagement,
        name: 'admin-books',
        meta: { requiresAuth: true },
      },
      {
        path: 'genres',
        component: GenreManagement,
        name: 'admin-genres',
        meta: { requiresAuth: true },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  base: process.env.BASE_URL,
  routes,
});

router.beforeEach((to, from, next) => {
  if (to.matched.some((record) => record.meta.requiresAuth)) {
    if (!store.state.isAuthenticated) {
      next({ path: '/login' });
    } else {
      next();
    }
  } else {
    next();
  }
});

export default router;
