<template>
  <div>
    <h2>Administratorsko sucelje</h2>
    <router-link to="/admin/users">Upravljanje korisnicima</router-link>
    <router-link to="/admin/books">Upravljanje knjigama</router-link>
    <router-link to="/admin/genres">Upravljanje zanrovima</router-link>
    <button type="button" @click="logout">Odjava</button>
    <router-view></router-view>
  </div>
</template>

<script>
export default {
  name: "AdminDashboard",
  methods: {
    async logout() {
      await this.$store.dispatch("logout");
      this.$router.push("/login");
    },
  },
};
</script>
