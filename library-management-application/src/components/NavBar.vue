<template>
  <div class="nav-bar">
    <div class="nav-left">
      <span>eLibrary</span>
    </div>
    <div class="nav-right">
      <router-link :to="item.link" v-for="item in navItems" :key="item.name" class="nav-item">{{item.name}}</router-link>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      navItems: [
        {
          name: 'Admin sučelje',
          link: '/admin',
        },
        {
          name: 'Prijava',
          link: '/login',
        },
      ],
    };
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
