import Vue from "vue";
import Vuex from "vuex";

Vue.use(Vuex);

export default new Vuex.Store({
  state: {
    user: null,
    isAuthenticated: false,
  },
  mutations: {
    setUser(state, user) {
      state.user = user;
      state.isAuthenticated = true;
    },
    logout(state) {
      state.user = null;
      state.isAuthenticated = false;
    },
  },
  actions: {
    // Akcija za prijavu korisnika
    async login({ commit }, userData) {
      try {
        // Zamijenite '/api/login' sa stvarnim URL-om za prijavu na vašem back-endu
        const response = await this.$http.post("/api/login", userData);
        const user = response.data.user; // Pretpostavljamo da API vraća korisničke podatke
        commit("setUser", user); // Pozovite mutaciju za postavljanje korisnika
        return user; // Opciono, vratite korisnika za daljnju upotrebu
      } catch (error) {
        console.error("Pogreška pri prijavi:", error);
        throw error; // Možete obraditi grešku ili je prosljeđivati dalje
      }
    },
    // Akcija za odjavu korisnika
    async logout({ commit }) {
      try {
        // Ovdje možete implementirati bilo kakvu logiku vezanu za odjavu, na primjer, pozivanje API-a za odjavu
        // Nakon što je korisnik odjavljen, pozovite mutaciju za postavljanje korisnika na null i isAuthenticated na false
        commit("logout");
      } catch (error) {
        console.error("Pogreška pri odjavi:", error);
        throw error; // Možete obraditi grešku ili je prosljeđivati dalje
      }
    },
  },
});
