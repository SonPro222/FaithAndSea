<template>
  <nav class="navbar navbar-expand-lg navbar-light bg-transparent main-navbar fixed-top"
       :class="{ 'nav-hidden': isNavHidden, 'mobile-menu-active': isMobileMenuOpen }">
    <div class="container-fluid px-lg-5">

      <router-link to="/" class="navbar-brand p-0" @click="closeMobileMenu">
        <img
            src="https://res.cloudinary.com/dboqvs1mt/image/upload/v1768643065/tunglogo_lodfkn.png"
            alt="Logo"
            class="nav-logo-img"
        >
      </router-link>

      <button
          class="navbar-toggler border-0"
          type="button"
          @click="toggleMobileMenu"
          aria-label="Toggle navigation"
      >
        <span class="navbar-toggler-icon"></span>
      </button>

      <div class="collapse navbar-collapse" :class="{ 'show': isMobileMenuOpen }" id="navbarNav">

        <div class="nav-center-container mx-auto">
          <ul class="navbar-nav nav-menu">
            <li class="nav-item">
              <router-link to="/" class="nav-link" @click="closeMobileMenu">Trang chủ</router-link>
            </li>
            <li class="nav-item lg-ml-20">
              <router-link to="/artist" class="nav-link" @click="closeMobileMenu">Họa sĩ</router-link>
            </li>
            <li class="nav-item lg-ml-20">
              <router-link to="/favorite" class="nav-link" @click="closeMobileMenu">Yêu Thích</router-link>
            </li>
            <li class="nav-item lg-ml-20" v-if="userStore.user && userStore.user.role === 'ADMIN'">
              <router-link to="/admin" class="nav-link" @click="closeMobileMenu">Quản Trị</router-link>
            </li>
          </ul>
        </div>

        <div class="nav-right-actions d-flex align-items-center mt-3 mt-lg-0">

          <div class="search-box me-3" style="position: relative;">
            <input
                v-model="searchQuery"
                type="text"
                class="form-control-sm border-0 border-bottom search-input"
                :class="{ 'mobile-search-visible': isMobileMenuOpen }"
                placeholder="Tìm kiếm..."
                @input="handleInput"
                @focus="handleInput"
            />
            <button class="action-btn">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="11" cy="11" r="8"></circle>
                <path d="m21 21-4.3-4.3"></path>
              </svg>
            </button>

            <div v-if="showDropdown && searchResults.length > 0" class="search-dropdown-custom">
              <div v-for="(item, index) in searchResults" :key="index" class="search-item-custom" @click="selectResult(item)">
                <img :src="item.image || 'https://via.placeholder.com/40'" class="thumb-custom" alt="">
                <div class="info-custom">
                  <div class="title-custom">{{ item.title }}</div>
                  <div class="desc-custom">
                    <span class="type-badge">{{ formatType(item.type) }}</span> {{ item.description }}
                  </div>
                </div>
              </div>
            </div>

            <div v-if="showDropdown && searchQuery && searchResults.length === 0 && !loading" class="search-dropdown-custom p-2 text-center text-muted">
              <small style="font-size: 11px;">Không tìm thấy kết quả.</small>
            </div>
          </div>

          <button v-if="!userStore.user" class="action-btn me-3" @click="loginWithGoogle" title="Đăng nhập Google">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"></path>
              <circle cx="12" cy="7" r="4"></circle>
            </svg>
          </button>

          <div v-else class="dropdown me-3">
            <div class="user-avatar-wrapper" data-bs-toggle="dropdown" aria-expanded="false">
              <img :src="userStore.user?.avatarUrl || 'https://via.placeholder.com/32'" alt="User" class="avatar-img">
            </div>

            <ul class="dropdown-menu dropdown-menu-end custom-user-menu fade-up">
              <li class="px-3 py-2">
                <div class="fw-bold text-dark">{{ userStore.user.fullName }}</div>
                <div class="small text-muted" style="font-size: 11px;">{{ userStore.user.email }}</div>
              </li>
              <li><hr class="dropdown-divider"></li>
              <li><button class="dropdown-item text-danger" @click="handleLogout">Đăng xuất</button></li>
            </ul>
          </div>

        </div>
      </div>
    </div>
  </nav>

  <div v-if="isMobileMenuOpen" class="mobile-overlay" @click="closeMobileMenu"></div>
</template>
<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import { useUserStore } from '@/stores/userStore';

const router = useRouter();
const userStore = useUserStore();
const searchQuery = ref('');
const isNavHidden = ref(false);

// State mới để quản lý menu mobile
const isMobileMenuOpen = ref(false);

// --- MOBILE MENU LOGIC ---
const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value;
};

const closeMobileMenu = () => {
  isMobileMenuOpen.value = false;
};

// --- SEARCH LOGIC ---
const searchResults = ref([]);
const showDropdown = ref(false);
const loading = ref(false);
let debounceTimeout = null;

const handleInput = () => {
  if (!searchQuery.value.trim()) {
    searchResults.value = [];
    showDropdown.value = false;
    return;
  }
  if (debounceTimeout) clearTimeout(debounceTimeout);
  debounceTimeout = setTimeout(async () => {
    loading.value = true;
    showDropdown.value = true;
    try {
      const res = await axios.get('/api/search', { params: { keyword: searchQuery.value } });
      searchResults.value = res.data;
    } catch (error) { console.error(error); }
    finally { loading.value = false; }
  }, 300);
};

const selectResult = (item) => {
  showDropdown.value = false;
  searchQuery.value = '';
  searchResults.value = [];
  closeMobileMenu(); // Đóng menu mobile khi chọn kết quả

  switch (item.type) {
    case 'ARTWORK': router.push({ name: 'Detail', params: { id: item.id } }); break;
    case 'POST': router.push({ name: 'Detail', params: { id: item.id } }); break;
    case 'COLLECTION': router.push({ name: 'Artwork', query: { collection: item.id } }); break;
    case 'ARTIST': router.push({ path: '/artist', query: { id: item.id } }); break;
  }
};

const formatType = (type) => {
  const map = { ARTWORK: 'Tác phẩm', POST: 'Bài viết', COLLECTION: 'Bộ sưu tập', ARTIST: 'Họa sĩ' };
  return map[type] || 'Khác';
};

// --- AUTH LOGIC ---
const loginWithGoogle = () => {
  window.location.href = 'http://localhost:8080/oauth2/authorization/google';
};

const handleLogout = () => {
  userStore.logout();
  window.location.href = 'http://localhost:8080/api/auth/logout';
};

// --- SCROLL LOGIC ---
const handleScroll = () => {
  if (isMobileMenuOpen.value) return; // Không ẩn nav khi đang mở menu mobile

  if (window.scrollY > 100) isNavHidden.value = true;
  else isNavHidden.value = false;
};

onMounted(() => {
  window.addEventListener('scroll', handleScroll);
  document.addEventListener('click', (e) => {
    // Đóng dropdown search khi click ra ngoài
    if (e.target instanceof Element && !e.target.closest('.search-box')) {
      showDropdown.value = false;
    }
  });
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
});
</script>
<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400..900;1,400..900&family=Inter:wght@300;400;500&display=swap');

/* --- LOGO --- */
.nav-logo-img {
  height: 60px; /* Mặc định nhỏ hơn cho mobile */
  width: auto;
  object-fit: contain;
  mix-blend-mode: multiply;
  display: block;
  transition: height 0.3s ease;
}

@media (min-width: 992px) {
  .nav-logo-img { height: 70px; } /* Lớn hơn trên desktop */
  .lg-ml-20 { margin-left: 20px; } /* Chỉ áp dụng margin left trên desktop */
}

/* --- NAVBAR CHUNG --- */
.main-navbar {
  padding: 0.8rem 0;
  font-family: 'Inter', sans-serif;
  z-index: 1050;
  transition: all 0.4s ease;
}
.main-navbar.nav-hidden { opacity: 0; pointer-events: none; transform: translateY(-20px); }

/* --- MENU ITEMS (Desktop) --- */
.nav-menu .nav-link {
  text-decoration: none;
  color: #000 !important;
  font-family: 'Playfair Display', serif;
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 1.5px;
  position: relative;
  padding: 0.5rem 1.2rem;
  text-transform: uppercase;
}

/* Hiệu ứng gạch chân chỉ cho Desktop */
@media (min-width: 992px) {
  .nav-menu .nav-link::after { content: ''; position: absolute; bottom: 0; left: 50%; width: 0; height: 1.5px; background-color: #000; transition: all 0.5s ease; transform: translateX(-50%); }
  .nav-menu .nav-link:hover::after, .nav-menu .router-link-active::after { width: 70%; }
}

/* --- SEARCH BOX --- */
.search-box { display: flex; align-items: center; }
.search-input {
  width: 0; opacity: 0;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  outline: none; border-radius: 0;
  background: transparent !important; color: #000;
  border-bottom: 1px solid #000;
}

/* Desktop hover effect */
@media (min-width: 992px) {
  .search-box:hover .search-input, .search-input:focus { width: 180px; opacity: 1; padding: 0 10px; }
}

/* --- USER & BUTTONS --- */
.action-btn { background: none; border: none; cursor: pointer; color: #000; display: flex; align-items: center; transition: all 0.3s ease; }
.user-avatar-wrapper { width: 35px; height: 35px; border-radius: 50%; overflow: hidden; cursor: pointer; border: 1px solid #333; }
.avatar-img { width: 100%; height: 100%; object-fit: cover; }

/* Dropdown Search Results */
.search-dropdown-custom { position: absolute; top: 100%; right: 0; width: 320px; max-height: 400px; overflow-y: auto; background: #fff; box-shadow: 0 10px 30px rgba(0,0,0,0.15); border-radius: 4px; z-index: 2000; margin-top: 10px; border: 1px solid #eee; }
.search-item-custom { display: flex; align-items: center; padding: 10px; cursor: pointer; border-bottom: 1px solid #f9f9f9; }
.search-item-custom:hover { background-color: #f5f5f5; }
.thumb-custom { width: 40px; height: 40px; object-fit: cover; border-radius: 4px; margin-right: 10px; }
.info-custom { flex: 1; overflow: hidden; }
.title-custom { font-size: 13px; font-weight: 600; color: #333; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.desc-custom { font-size: 11px; color: #777; margin-top: 2px; }
.type-badge { background: #eee; color: #555; padding: 1px 4px; border-radius: 3px; font-size: 9px; text-transform: uppercase; font-weight: bold; }

/* --- MOBILE SPECIFIC STYLES --- */
@media (max-width: 991px) {
  /* Menu Container */
  .navbar-collapse {
    position: fixed;
    top: 75px; /* Chiều cao header mobile khoảng 75px */
    left: 0;
    right: 0;
    background: #fff; /* Nền trắng đặc, không trong suốt */
    padding: 20px;
    border-bottom: 1px solid #eee;
    box-shadow: 0 10px 20px rgba(0,0,0,0.05);
    max-height: 80vh;
    overflow-y: auto;
    z-index: 1060;
  }

  /* Menu Items */
  .nav-menu .nav-link {
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    width: 100%;
    display: block;
    text-align: center; /* Căn giữa cho đẹp trên mobile */
  }

  /* Search Box Mobile Fix */
  .nav-right-actions {
    margin-top: 20px;
    justify-content: center; /* Căn giữa các action */
    width: 100%;
  }

  .search-box {
    position: relative;
    width: 100%;
    max-width: 250px; /* Giới hạn chiều rộng trên mobile */
    margin-right: 15px !important;
  }

  /* Hiển thị ô tìm kiếm luôn trên mobile khi mở menu */
  .search-input.mobile-search-visible {
    width: 100%;
    opacity: 1;
    padding: 5px 10px;
  }

  /* Search Dropdown Mobile Fix */
  .search-dropdown-custom {
    position: fixed; /* Fixed để thoát khỏi container cha */
    left: 20px;
    right: 20px;
    width: auto;
    top: 180px; /* Vị trí tương đối dưới ô search */
    max-height: 50vh;
  }
}

/* Mobile Overlay Background */
.mobile-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0,0,0,0.5);
  z-index: 1040; /* Nằm dưới navbar nhưng trên content */
  backdrop-filter: blur(2px);
}

/* Khi menu mở, navbar có nền trắng */
.main-navbar.mobile-menu-active {
  background-color: #fff !important;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
}
</style>