import Vuex from 'vuex';

export default new Vuex.Store({
  state: {
    user: null,
    isAuthenticated: false,
    checkedAuth: false,
  },
  getters: {
    user: (state) => state.user,
    isAuthenticated: (state) => state.isAuthenticated,
  },
  mutations: {
    setUser(state, user) {
      state.user = user;
      state.isAuthenticated = true;
    },
    setCheckedAuth(state) {
      state.checkedAuth = true;
    },
    logout(state) {
      state.user = null;
      state.isAuthenticated = false;
    },
  },
  actions: {
    // Akcija za odjavu korisnika
    async logout({ commit }) {
      try {
        // Ovdje možete implementirati bilo kakvu logiku vezanu za odjavu, na primjer, pozivanje API-a za odjavu
        // Nakon što je korisnik odjavljen, pozovite mutaciju za postavljanje korisnika na null i isAuthenticated na false
        commit('logout');
      } catch (error) {
        console.error('Pogreška pri odjavi:', error);
        throw error; // Možete obraditi grešku ili je prosljeđivati dalje
      }
    },
  },
});
