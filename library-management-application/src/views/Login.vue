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
    login() {
      const userData = {
        username: this.username,
        password: this.password,
      };

      // Napomena: Zamijenite '/api/login' sa stvarnim URL-om za prijavu na vašem back-endu
      this.$http
        .post('/api/login', userData)
        .then((response) => {
          // Uspješna prijava
          const { user } = response.data; // Pretpostavljamo da API vraća korisničke podatke
          this.$store.commit('setUser', user); // Pozovite Vuex mutaciju za postavljanje korisnika
          this.$router.push('/admin'); // Preusmjerite korisnika na administratorsko sučelje nakon prijave
        })
        .catch((error) => {
          // Neuspješna prijava, prikažite poruku o grešci korisniku
          console.error('Pogreška pri prijavi:', error);
          // Možete dodati logiku za prikaz poruke o grešci na sučelju
        });
    },
  },
};
</script>
