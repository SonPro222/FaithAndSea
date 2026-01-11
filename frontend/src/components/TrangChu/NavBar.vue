
<template>
  <!-- Thêm class binding để ẩn hiện -->
  <nav class="navbar navbar-expand-lg navbar-light bg-transparent main-navbar fixed-top"
       :class="{ 'nav-hidden': isNavHidden }">
    <div class="container-fluid px-lg-5">
      <router-link to="/" class="navbar-brand logo">ART GALLERY.</router-link>

      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
        <span class="navbar-toggler-icon"></span>
      </button>

      <div class="collapse navbar-collapse" id="navbarNav">
        <div class="nav-center-container mx-auto">
          <ul class="navbar-nav nav-menu">
            <li class="nav-item">
              <router-link to="/" class="nav-link">Trang chủ</router-link>
            </li>
            <li class="nav-item">
              <router-link to="/artist" class="nav-link">Họa sĩ</router-link>
            </li>
            <li class="nav-item">
              <router-link to="/artwork" class="nav-link">Tác Phẩm</router-link>
            </li>
            <li class="nav-item">
              <router-link to="/favorite" class="nav-link">Yêu Thích</router-link>
            </li>
<!--            <li class="nav-item">-->
<!--              <router-link to="/details/1" class="nav-link">Chi tiết</router-link>-->
<!--            </li>-->
            <li class="nav-item">
              <router-link to="/admin" class="nav-link">Quản Lý Bài Viết</router-link>
            </li>
          </ul>
        </div>

        <div class="nav-right-actions d-flex align-items-center">
          <div class="search-box me-3">
            <input
                v-model="searchQuery"
                type="text"
                class="form-control-sm border-0 border-bottom search-input"
                placeholder="Tìm kiếm..."
                @keyup.enter="handleSearch"
            />
            <button class="action-btn" @click="handleSearch">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="11" cy="11" r="8"></circle>
                <path d="m21 21-4.3-4.3"></path>
              </svg>
            </button>
          </div>

          <button class="action-btn me-3" @click="loginWithGoogle">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"></path>
              <circle cx="12" cy="7" r="4"></circle>
            </svg>
          </button>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const searchQuery = ref('');
const isNavHidden = ref(false); // Biến trạng thái ẩn/hiện nav

const handleSearch = async () => {
  if (!searchQuery.value) return;
  console.log('Searching for:', searchQuery.value);
  router.push({ name: 'SearchResults', query: { q: searchQuery.value } });
};

const loginWithGoogle = () => {
  window.location.href = 'http://localhost:8080/oauth2/authorization/google';
};

// --- LOGIC CUỘN CHUỘT ---
const handleScroll = () => {
  // Nếu cuộn xuống quá 100px (qua khỏi header một chút) thì ẩn đi
  // Nếu quay lại gần đỉnh trang (< 100px) thì hiện lại
  if (window.scrollY > 100) {
    isNavHidden.value = true;
  } else {
    isNavHidden.value = false;
  }
};

onMounted(() => {
  window.addEventListener('scroll', handleScroll);
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400..900;1,400..900&family=Inter:wght@300;400;500&display=swap');

.main-navbar {
  padding: 1.5rem 0;
  font-family: 'Inter', sans-serif;
  z-index: 1050;
  /* Thêm transition để mờ dần mượt mà */
  transition: opacity 0.6s ease, transform 0.6s ease;
  opacity: 1;
  transform: translateY(0);
}

/* Class ẩn nav */
.main-navbar.nav-hidden {
  opacity: 0;
  pointer-events: none; /* Quan trọng: Cho phép click xuyên qua khi nav ẩn */
  transform: translateY(-20px); /* Hiệu ứng bay nhẹ lên trên */
}

/* Các style cũ giữ nguyên, anh có chỉnh lại màu chữ thành trắng (#fff)
   hoặc màu sáng để hiển thị đẹp trên nền ảnh tối ở hero section,
   nếu em dùng nền trắng thì đổi lại thành #000 nhé */

.logo {
  font-family: 'Playfair Display', serif;
  font-weight: 800;
  font-size: 26px;
  letter-spacing: -1px;
  color: #000 !important; /* Đổi thành #fff nếu nền Hero là ảnh tối */
}

.nav-menu .nav-link {
  text-decoration: none;
  color: #000 !important; /* Đổi thành #fff nếu nền Hero là ảnh tối */
  font-family: 'Playfair Display', serif;
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 1.5px;
  position: relative;
  padding: 0.5rem 1.2rem;
  text-transform: uppercase;
}

.nav-menu .nav-link::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  width: 0;
  height: 1.5px;
  background-color: #000; /* Đổi thành #fff nếu nền Hero là ảnh tối */
  transition: all 0.5s ease;
  transform: translateX(-50%);
}

.nav-menu .nav-link:hover::after,
.nav-menu .router-link-active::after {
  width: 70%;
}

.search-box {
  display: flex;
  align-items: center;
}

.search-input {
  width: 0;
  opacity: 0;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  outline: none;
  border-radius: 0;
  background: transparent !important;
  color: #000; /* Đổi thành #fff nếu nền Hero là ảnh tối */
  border-bottom: 1px solid #000; /* Đổi thành #fff nếu nền Hero là ảnh tối */
}

.search-box:hover .search-input,
.search-input:focus {
  width: 180px;
  opacity: 1;
  padding: 0 10px;
}

.action-btn {
  background: none;
  border: none;
  cursor: pointer;
  color: #000; /* Đổi thành #fff nếu nền Hero là ảnh tối */
  display: flex;
  align-items: center;
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
  opacity: 0.6;
}

@media (max-width: 991px) {
  .navbar-collapse {
    background: rgba(255, 255, 255, 0.95);
    padding: 20px;
    border-radius: 10px;
    margin-top: 15px;
  }
  .search-input {
    width: 120px;
    opacity: 1;
    color: #000; /* Mobile thường nền trắng nên chữ đen là ok */
  }
}
</style>