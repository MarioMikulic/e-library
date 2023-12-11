import { createApp } from 'vue';

import axios from 'axios';
import App from './App';
import router from './router';
import store from './store';

const app = createApp(App);
app.use(store).use(router);
axios.defaults.baseURL = 'http://localhost:8080';
axios.defaults.withCredentials = true;
app.config.globalProperties.$http = axios;
app.mount('#app');
