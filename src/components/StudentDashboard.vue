<template>
  <div>
    <h2>Studentsko sucelje</h2>

    <nav>
      <router-link to="/student">Dashboard</router-link>
      <router-link to="/student/books">Knjige</router-link>
      <router-link to="/student/activities">Moje aktivnosti</router-link>
      <button type="button" @click="logout">Odjava</button>
    </nav>

    <router-view>
      <p>Odaberite knjige ili moje aktivnosti.</p>
    </router-view>
  </div>
</template>

<script>
export default {
  name: "StudentDashboard",
  methods: {
    async logout() {
      await this.$store.dispatch("logout");
      this.$router.push("/login");
    },
  },
};
</script>
