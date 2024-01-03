<template>
  <div class="nav-bar">
    <div class="nav-left">
      <span>eLibrary</span>
    </div>
    <div class="nav-right">
      <router-link :to="item.link" v-for="item in filterItems(navItems)" :key="item.name" class="nav-item">{{item.name}}</router-link>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';
import { intersection } from 'lodash';

export default {
  data() {
    return {
      navItems: [
        {
          name: 'Admin sučelje',
          link: '/admin',
          authenticated: true,
          role: ['Administrator', 'Knjiznicar'],
        },
        {
          name: 'Prijava',
          link: '/login',
          authenticated: false,
        },
        {
          name: 'Odjava',
          link: '/logout',
          authenticated: true,
        },
      ],
    };
  },
  computed: {
    ...mapGetters(['user', 'isAuthenticated']),
  },
  methods: {
    filterItems(items) {
      return items.filter((i) => i.authenticated === this.isAuthenticated && (!i.role || intersection(this.user.razineOvlasti, i.role).length));
    },
  },
};
</script>

<style>
    .nav-bar {
        display: flex;
        width: 100%;
        height: 60px;
        position: sticky;
        top: 0;
        left: 0;
        right: 0;
        box-shadow: 0px 0px 16px #aaa;
    }

    .nav-left,
    .nav-right {
        width: 50%;
        height: 100%;
        display: flex;
        align-items: center;
    }

    .nav-right {
        justify-content: right;
    }

    .nav-item {
        height: 100%;
        padding: 0 20px;
        display: flex;
        align-items: center;
    }
</style>
