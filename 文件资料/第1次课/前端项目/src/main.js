import { createApp } from 'vue'
import App from './App.vue'
import Vant from 'vant';
import router from './router/index'
import pinia from "./store/index";
import 'vant/lib/index.css';

let app = createApp(App);
app.use(Vant);
app.use(router);
app.use(pinia);
app.mount('#app')