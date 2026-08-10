import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import store from "./store";
import axios from "axios";

axios.defaults.baseURL = "http://localhost:8081";
axios.defaults.withCredentials = true;
axios.defaults.xsrfCookieName = "XSRF-TOKEN";
axios.defaults.xsrfHeaderName = "X-XSRF-TOKEN";

axios.interceptors.request.use((config) => {
  const method = config.method ? config.method.toLowerCase() : "get";
  const needsCsrf = ["post", "put", "delete", "patch"].includes(method);
  const csrfToken = document.cookie
    .split("; ")
    .find((cookie) => cookie.startsWith("XSRF-TOKEN="))
    ?.split("=")[1];

  if (needsCsrf && csrfToken) {
    config.headers["X-XSRF-TOKEN"] = decodeURIComponent(csrfToken);
  }

  return config;
});

const app = createApp(App);

app.config.globalProperties.$http = axios;

store.dispatch("fetchCurrentUser").finally(() => {
  app.use(store).use(router).mount("#app");
});
