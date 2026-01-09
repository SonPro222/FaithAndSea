<template>
  <div class="admin-login-container">
    <div class="split-layout">

      <!-- Cột Tranh Nghệ Thuật -->
      <div class="art-column">
        <img src="https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807609/52_byhnah.jpg" alt="Admin Art" class="art-bg">
        <div class="art-overlay">
          <div class="quote-box">
            <p class="quote">"Nghệ thuật không phải là điều bạn thấy, mà là điều bạn khiến người khác thấy."</p>
            <span class="author">— Edgar Degas</span>
          </div>
        </div>
      </div>

      <!-- Cột Form Đăng Nhập -->
      <div class="form-column">
        <div class="form-wrapper reveal-up">
          <div class="brand">
            <span class="brand-subtitle">Hệ Thống Quản Trị</span>
            <h1 class="brand-title">ART GALLERY.</h1>
          </div>

          <form @submit.prevent="handleLogin" class="login-form">
            <div class="input-group">
              <label>Email Quản Trị</label>
              <input type="email" v-model="email" placeholder="admin@gallery.com" required>
            </div>

            <div class="input-group">
              <label>Mật Khẩu</label>
              <input type="password" v-model="password" placeholder="••••••••" required>
            </div>

            <button type="submit" class="btn-login" :disabled="isLoading">
              <span v-if="!isLoading">Truy Cập Studio</span>
              <span v-else class="loader"></span>
            </button>
          </form>

          <div class="footer-note">
            <p>Dành riêng cho Authorized Curators & Admins.</p>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const email = ref('');
const password = ref('');
const isLoading = ref(false);

const handleLogin = () => {
  isLoading.value = true;
  // Giả lập API call
  setTimeout(() => {
    isLoading.value = false;
    // Chuyển hướng vào Dashboard
    router.push('/admin/dashboard');
  }, 1500);
};
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Inter:wght@300;400;500;600&display=swap');

.admin-login-container {
  height: 100vh;
  font-family: 'Inter', sans-serif;
  overflow: hidden;
}

.split-layout {
  display: flex;
  height: 100%;
}

/* CỘT TRANH */
.art-column {
  flex: 1.2;
  position: relative;
  background: #000;
}

.art-bg {
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0.8;
}

.art-overlay {
  position: absolute;
  bottom: 0; left: 0; right: 0;
  padding: 60px;
  background: linear-gradient(to top, rgba(0,0,0,0.8), transparent);
  color: #fff;
}

.quote {
  font-family: 'Playfair Display', serif;
  font-size: 1.5rem;
  font-style: italic;
  margin-bottom: 10px;
  line-height: 1.4;
}

.author {
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 2px;
  opacity: 0.8;
}

/* CỘT FORM */
.form-column {
  flex: 1;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.form-wrapper {
  width: 100%;
  max-width: 400px;
}

.brand { margin-bottom: 50px; }
.brand-subtitle {
  display: block;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 3px;
  color: #888;
  margin-bottom: 5px;
}
.brand-title {
  font-family: 'Playfair Display', serif;
  font-size: 2.5rem;
  font-weight: 700;
  color: #111;
  margin: 0;
}

.input-group { margin-bottom: 25px; }
.input-group label {
  display: block;
  font-size: 12px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}
.input-group input {
  width: 100%;
  padding: 15px 0;
  border: none;
  border-bottom: 1px solid #ddd;
  font-size: 16px;
  outline: none;
  transition: border-color 0.3s;
  background: transparent;
}
.input-group input:focus {
  border-bottom-color: #000;
}

.btn-login {
  width: 100%;
  background: #111;
  color: #fff;
  border: none;
  padding: 15px;
  font-size: 13px;
  text-transform: uppercase;
  letter-spacing: 2px;
  cursor: pointer;
  margin-top: 20px;
  transition: background 0.3s;
}
.btn-login:hover { background: #333; }
.btn-login:disabled { opacity: 0.7; cursor: wait; }

.footer-note {
  margin-top: 40px;
  font-size: 12px;
  color: #999;
  text-align: center;
}

/* Animation */
.reveal-up {
  animation: fadeUp 1s ease-out;
}
@keyframes fadeUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 768px) {
  .art-column { display: none; }
}
</style>