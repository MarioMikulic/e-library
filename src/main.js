import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import store from "./store";
import axios from "axios";

axios.defaults.baseURL = "http://localhost:8081";
axios.defaults.withCredentials = true;

const app = createApp(App);

app.config.globalProperties.$http = axios;

store.dispatch("fetchCurrentUser").finally(() => {
  app.use(store).use(router).mount("#app");
});
