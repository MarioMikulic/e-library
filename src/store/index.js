import { createStore } from "vuex";
import axios from "axios";

export default createStore({
  state: {
    user: null,
    role: null,
    isAuthenticated: false,
    authChecked: false,
  },
  mutations: {
    setUser(state, user) {
      state.user = user;
      state.role = user.role;
      state.isAuthenticated = true;
    },
    setAuthChecked(state, checked) {
      state.authChecked = checked;
    },
    logout(state) {
      state.user = null;
      state.role = null;
      state.isAuthenticated = false;
    },
  },
  actions: {
    async login({ commit }, userData) {
      const formData = new URLSearchParams();
      formData.append("username", userData.username);
      formData.append("password", userData.password);

      const response = await axios.post("/api/login", formData, {
        headers: {
          "Content-Type": "application/x-www-form-urlencoded",
        },
      });
      commit("setUser", response.data);
      return response.data;
    },
    async fetchCurrentUser({ commit }) {
      try {
        const response = await axios.get("/api/me");
        commit("setUser", response.data);
      } catch {
        commit("logout");
      } finally {
        commit("setAuthChecked", true);
      }
    },
    async logout({ commit }) {
      try {
        await axios.post("/api/logout");
      } finally {
        commit("logout");
      }
    },
  },
});
