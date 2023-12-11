<template>
  <div>
    <h2>Prijava</h2>
    <form @submit.prevent="login">
      <input aria-label="no" type="text" v-model="username" placeholder="Korisničko ime" />
      <input aria-label="no" type="password" v-model="password" placeholder="Lozinka" />
      <button type="submit">Prijavi se</button>
    </form>
  </div>
</template>

<script>
export default {
  name: 'LoginComponent',
  data() {
    return {
      username: '',
      password: '',
    };
  },
  methods: {
    async login() {
      const userData = {
        username: this.username,
        password: this.password,
      };
      try {
        // Zamijenite '/api/login' sa stvarnim URL-om za prijavu na vašem back-endu
        const response = await this.$http.post('/korisnik/prijava', userData, { withCredentials: true });
        const user = response.data; // Pretpostavljamo da API vraća korisničke podatke
        console.log(user);
        this.$store.commit('setUser', user); // Pozovite mutaciju za postavljanje korisnika
        this.$router.push('/admin');
      } catch (error) {
        console.error('Pogreška pri prijavi:', error);
      }
    },
  },
};
</script>
