<template>
  <div>
    <h2>Prijava</h2>
    <form @submit.prevent="login">
      <input type="text" v-model="username" placeholder="Korisnicko ime" />
      <input type="password" v-model="password" placeholder="Lozinka" />
      <button type="submit" :disabled="isSubmitting">Prijavi se</button>
    </form>
    <p v-if="errorMessage">{{ errorMessage }}</p>
  </div>
</template>

<script>
export default {
  name: "LoginComponent",
  data() {
    return {
      username: "",
      password: "",
      errorMessage: "",
      isSubmitting: false,
    };
  },
  methods: {
    async login() {
      this.errorMessage = "";
      this.isSubmitting = true;

      try {
        const user = await this.$store.dispatch("login", {
          username: this.username,
          password: this.password,
        });
        this.$router.push(this.getRedirectPath(user.role));
      } catch {
        this.errorMessage = "Pogresno korisnicko ime ili lozinka.";
      } finally {
        this.isSubmitting = false;
      }
    },
    getRedirectPath(role) {
      if (role === "ADMIN") {
        return "/admin";
      }
      if (role === "KNJIZNICAR") {
        return "/knjiznicar";
      }
      if (role === "STUDENT") {
        return "/student";
      }
      return "/login";
    },
  },
};
</script>
