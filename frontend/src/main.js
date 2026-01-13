import { createApp } from 'vue'
import { createPinia } from 'pinia' // 1. Import Pinia
import App from './App.vue'
import router from './router'
import axios from 'axios'

import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap/dist/js/bootstrap.bundle.min.js'

// --- CẤU HÌNH AXIOS TOÀN CỤC ---
axios.defaults.baseURL = 'http://localhost:8080'; // Link Backend
axios.defaults.withCredentials = true; // QUAN TRỌNG NHẤT: Cho phép gửi Cookie JSESSIONID

const app = createApp(App)

app.use(createPinia()) // 2. Dùng Pinia
app.use(router)

app.mount('#app')