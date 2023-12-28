<template>
  <div>
    <nav>
      <nav-bar />
    </nav>
    <router-view />
  </div>
</template>

<script>
import NavBar from '@/components/NavBar';

export default {
  components: { NavBar },
  name: 'App',
};
</script>

<style lang="scss">
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
}

body {
  margin: 0;
}

a {
  text-decoration: none;
  color: inherit;
}
</style>
