<template>
  <div>
    <h2>Knjiznicarsko sucelje</h2>

    <nav>
      <router-link to="/knjiznicar">Dashboard</router-link>
      <router-link to="/knjiznicar/books">Knjige</router-link>
      <router-link to="/knjiznicar/students">Studenti</router-link>
      <button type="button" @click="logout">Odjava</button>
    </nav>

    <router-view>
      <p>Odaberite knjige ili studente.</p>
    </router-view>
  </div>
</template>

<script>
export default {
  name: "LibrarianDashboard",
  methods: {
    async logout() {
      await this.$store.dispatch("logout");
      this.$router.push("/login");
    },
  },
};
</script>
