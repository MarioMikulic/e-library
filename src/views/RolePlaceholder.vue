<template>
  <main>
    <h2>{{ $route.meta.title }}</h2>
    <button type="button" @click="logout">Odjavi se</button>
  </main>
</template>

<script>
export default {
  name: "RolePlaceholder",
  methods: {
    async logout() {
      await this.$store.dispatch("logout");
      this.$router.push("/login");
    },
  },
};
</script>
