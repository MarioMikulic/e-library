import { createRouter, createWebHistory } from 'vue-router';
import _ from 'lodash';
import fetchUserinfo from '@/util/auth';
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
    meta: {
      requiresAuth: true,
      authority: ['Administrator', 'Knjiznicar'],
    },
    children: [
      {
        path: 'users',
        component: UserManagement,
        name: 'admin-users',
        meta: {
          requiresAuth: true,
          authority: ['Administrator'],
        },
      },
      {
        path: 'books',
        component: BookManagement,
        name: 'admin-books',
        meta: {
          requiresAuth: true,
          authority: ['Administrator', 'Knjiznicar'],
        },
      },
      {
        path: 'genres',
        component: GenreManagement,
        name: 'admin-genres',
        meta: {
          requiresAuth: true,
          authority: ['Administrator', 'Knjiznicar'],
        },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  base: process.env.BASE_URL,
  routes,
});

router.beforeEach(async (to, from, next) => {
  if (!store.state.checkedAuth) {
    await fetchUserinfo();
    store.commit('setCheckedAuth');
  }
  if (to.meta.requiresAuth) {
    if (store.state.isAuthenticated && _.intersection(store.state.user.razineOvlasti, to.meta.authority).length) {
      next();
    } else {
      next({ path: '/' });
    }
  } else {
    next();
  }
});

export default router;
