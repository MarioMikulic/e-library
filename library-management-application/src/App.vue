<template>
  <div>
    <nav>
      <router-link to="/login">Login</router-link> |
      <router-link to="/admin">Admin</router-link>
    </nav>
    <router-view />
  </div>
</template>

<script>
export default {
  name: 'App',
  methods: {
    async fetchUserinfo() {
      try {
        const response = await this.$http.get('/korisnik');
        if (response.data) {
          const user = response.data; // Pretpostavljamo da API vraća korisničke podatke
          console.log(user);
          this.$store.commit('setUser', user); // Pozovite mutaciju za postavljanje korisnika
        }
      } catch (error) {
        // Nastavi normalan rad
      }
    },
  },
  created() {
    this.fetchUserinfo();
  },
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

nav {
  padding: 30px;

  a {
    font-weight: bold;
    color: #2c3e50;

    &.router-link-exact-active {
      color: #42b983;
    }
  }
}
</style>
