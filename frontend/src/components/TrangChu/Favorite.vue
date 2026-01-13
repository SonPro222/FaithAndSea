<template>
  <div class="favorites-page">

    <div v-if="!userStore.user" class="login-required-container reveal-element reveal-up active">
      <div class="container text-center">
        <div class="lock-icon mb-4">
          <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="#555" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect><path d="M7 11V7a5 5 0 0 1 10 0v4"></path></svg>
        </div>
        <h2 class="section-title mb-3">Vui lòng đăng nhập</h2>
        <p class="text-muted mb-4" style="max-width: 500px; margin: 0 auto;">
          Bạn cần đăng nhập để xem và quản lý bộ sưu tập yêu thích của mình.
          Hệ thống sẽ đồng bộ danh sách yêu thích theo tài khoản Google của bạn.
        </p>
        <button class="btn-login-google" @click="loginWithGoogle">
          <svg class="me-2" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"></path><circle cx="12" cy="7" r="4"></circle></svg>
          Đăng nhập bằng Google
        </button>
      </div>
    </div>

    <div v-else>
      <div class="user-header-section">
        <div class="container">
          <div class="user-profile-card reveal-element reveal-down active">
            <div class="avatar-wrapper">
              <img :src="userStore.user.avatarUrl || 'https://via.placeholder.com/90'" alt="User Avatar" class="user-avatar">
              <div class="status-indicator"></div>
            </div>
            <div class="user-info">
              <span class="greeting">Xin chào,</span>
              <h1 class="user-name">{{ userStore.user.fullName }}</h1>
              <p class="user-meta">
                Email: {{ userStore.user.email }} • Đã lưu {{ favoriteArtworks.length }} tác phẩm
              </p>
            </div>
          </div>
        </div>
      </div>

      <div class="favorites-content-wrapper">
        <div class="container">

          <div class="section-controls d-flex justify-content-between align-items-center mb-5 reveal-element active">
            <h2 class="section-title">Bộ Sưu Tập Của Tôi</h2>
            <button class="btn-explore-link" @click="$router.push('/artwork')">
              Khám phá thêm →
            </button>
          </div>

          <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-secondary" role="status"></div>
          </div>

          <transition-group v-else name="list-complete" tag="div" class="row g-4">

            <div v-for="(art, index) in favoriteArtworks"
                 :key="art.id"
                 class="col-lg-4 col-md-6 list-complete-item reveal-element reveal-up active"
                 :style="{ transitionDelay: (index * 0.1) + 's' }">

              <div class="fav-item-card">

                <div class="image-wrapper" @click="goToDetail(art.id)">
                  <div class="ken-burns-box">
                    <img :src="art.imageUrl" :alt="art.title" class="art-img-motion">
                  </div>
                  <div class="overlay-gradient"></div>

                  <button class="btn-toggle-fav" @click.stop="removeFavorite(art.id)" title="Bỏ yêu thích">
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="#e74c3c" stroke="#e74c3c" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path></svg>
                  </button>
                </div>

                <div class="info-container" @click="goToDetail(art.id)">
                  <div class="d-flex justify-content-between align-items-start">
                    <div>
                      <h3 class="title">{{ art.title }}</h3>
                      <div class="artist">{{ art.artistName || 'Họa sĩ' }}</div>
                    </div>
                    <span class="category-badge">{{ art.medium || 'Artwork' }}</span>
                  </div>

                  <div class="meta-row">
                    <span>{{ art.widthCm || '?' }}x{{ art.heightCm || '?' }} cm</span>
                    <span>•</span>
                    <span>{{ art.yearCreated || 'N/A' }}</span>
                  </div>
                </div>

              </div>
            </div>

          </transition-group>

          <div v-if="!loading && favoriteArtworks.length === 0" class="empty-state text-center reveal-element active">
            <div class="empty-icon">💔</div>
            <h3>Danh sách trống</h3>
            <p>Bạn chưa yêu thích tác phẩm nào.</p>
            <button class="btn-explore-now" @click="$router.push('/artwork')">
              Xem tranh ngay
            </button>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import { useUserStore } from '@/stores/userStore'; // Import Store Pinia

const router = useRouter();
const userStore = useUserStore(); // Khởi tạo Store để lấy thông tin user
const favoriteArtworks = ref([]);
const loading = ref(false);

// --- 1. LẤY DANH SÁCH YÊU THÍCH ---
const fetchFavorites = async () => {
  // Nếu chưa đăng nhập thì không gọi API
  if (!userStore.user) return;

  loading.value = true;
  try {
    // Gọi API Backend: Lấy list tranh user ID đã like
    // Endpoint này mình vừa tạo xong
    const res = await axios.get(`/api/likes/user/${userStore.user.id}`);
    favoriteArtworks.value = res.data;
  } catch (error) {
    console.error("Lỗi tải danh sách yêu thích:", error);
  } finally {
    loading.value = false;
  }
};

// --- 2. XỬ LÝ BỎ YÊU THÍCH ---
const removeFavorite = async (artworkId) => {
  if(!confirm("Bạn muốn xóa tác phẩm này khỏi danh sách yêu thích?")) return;

  try {
    // Gọi API Toggle Like
    // Lưu ý: userId truyền vào params lấy từ store thật
    await axios.post(`/api/likes/artwork/${artworkId}`, null, {
      params: { userId: userStore.user.id }
    });

    // Xóa khỏi danh sách hiển thị
    const index = favoriteArtworks.value.findIndex(art => art.id === artworkId);
    if (index !== -1) {
      favoriteArtworks.value.splice(index, 1);
    }

  } catch (error) {
    console.error("Lỗi khi bỏ yêu thích:", error);
    alert("Có lỗi xảy ra, vui lòng thử lại.");
  }
};

// --- 3. LOGIC AUTH ---
const loginWithGoogle = () => {
  // Chuyển hướng sang trang đăng nhập Google của Backend
  window.location.href = 'http://localhost:8080/oauth2/authorization/google';
};

const goToDetail = (id) => router.push(`/details/${id}`);

// --- 4. LIFECYCLE ---
onMounted(() => {
  // Nếu đã có user trong store (do App.vue load trước) -> gọi API luôn
  if (userStore.user) {
    fetchFavorites();
  }

  // Logic animation (Giữ nguyên của anh)
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('active');
      }
    });
  }, { threshold: 0.1 });

  setTimeout(() => {
    document.querySelectorAll('.reveal-element').forEach(el => observer.observe(el));
  }, 500);
});

// Watch: Nếu F5 trang, userStore load chậm, khi nào load xong user thì gọi API
watch(() => userStore.user, (newUser) => {
  if (newUser) fetchFavorites();
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@700&family=Inter:wght@300;400;500;600&display=swap');

/* --- CSS CHO MÀN HÌNH LOGIN REQUIRED (MỚI THÊM) --- */
.login-required-container {
  min-height: 70vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 50px 20px;
}
.lock-icon {
  width: 80px;
  height: 80px;
  background: #f5f5f5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
}
.btn-login-google {
  background: #000;
  color: #fff;
  border: none;
  padding: 12px 30px;
  border-radius: 30px;
  font-weight: 600;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  transition: 0.3s;
  cursor: pointer;
  margin-top: 10px;
}
.btn-login-google:hover {
  background: #333;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
}

/* --- CSS CŨ CỦA ANH (GIỮ NGUYÊN) --- */
.favorites-page {
  background-color: #f9f9f9;
  min-height: 100vh;
  padding-top: 80px;
  font-family: 'Inter', sans-serif;
}
.user-header-section {
  padding: 50px 0;
  background: #fff;
  border-bottom: 1px solid #eee;
}
.user-profile-card {
  display: flex;
  align-items: center;
  gap: 25px;
}
.user-avatar {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  border: 3px solid #eee;
  object-fit: cover;
}
.greeting {
  font-size: 13px;
  text-transform: uppercase;
  letter-spacing: 2px;
  color: #888;
}
.user-name {
  font-family: 'Playfair Display', serif;
  font-size: 2.2rem;
  color: #111;
  margin: 5px 0;
}
.user-meta {
  font-size: 14px;
  color: #666;
}
.favorites-content-wrapper {
  padding: 60px 0 100px;
}
.section-title {
  font-family: 'Playfair Display', serif;
  font-size: 1.8rem;
  color: #333;
}
.btn-explore-link {
  background: none;
  border: none;
  font-weight: 600;
  color: #111;
  cursor: pointer;
  border-bottom: 1px solid transparent;
  transition: 0.3s;
}
.btn-explore-link:hover {
  border-bottom: 1px solid #111;
}
.fav-item-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0,0,0,0.03);
  transition: transform 0.4s ease;
  height: 100%;
  cursor: pointer;
}
.fav-item-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 40px rgba(0,0,0,0.08);
}
.image-wrapper {
  position: relative;
  width: 100%;
  padding-top: 66.66%;
  overflow: hidden;
}
.ken-burns-box {
  position: absolute;
  top: 0; left: 0; width: 100%; height: 100%;
  overflow: hidden;
}
.art-img-motion {
  width: 100%;
  height: 100%;
  object-fit: cover;
  animation: kenBurns 20s infinite alternate linear;
}
@keyframes kenBurns {
  0% { transform: scale(1) translate(0, 0); }
  50% { transform: scale(1.1) translate(-2%, 1%); }
  100% { transform: scale(1.05) translate(1%, -2%); }
}
.overlay-gradient {
  position: absolute;
  bottom: 0; left: 0; right: 0;
  height: 50%;
  background: linear-gradient(to top, rgba(0,0,0,0.4), transparent);
  opacity: 0;
  transition: 0.3s;
}
.fav-item-card:hover .overlay-gradient { opacity: 1; }
.btn-toggle-fav {
  position: absolute;
  top: 15px;
  right: 15px;
  background: rgba(255, 255, 255, 0.9);
  border: none;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  transition: transform 0.2s;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}
.btn-toggle-fav:hover {
  transform: scale(1.1);
}
.btn-toggle-fav:active {
  transform: scale(0.9);
}
.info-container {
  padding: 20px;
}
.title {
  font-family: 'Playfair Display', serif;
  font-size: 1.3rem;
  margin: 0;
  color: #111;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.artist {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
  text-transform: uppercase;
  letter-spacing: 1px;
}
.category-badge {
  font-size: 10px;
  background: #f0f0f0;
  padding: 4px 8px;
  border-radius: 4px;
  text-transform: uppercase;
  color: #555;
  font-weight: 600;
}
.meta-row {
  margin-top: 15px;
  font-size: 12px;
  color: #999;
  display: flex;
  gap: 8px;
}
.empty-state { padding: 80px 0; }
.empty-icon { font-size: 50px; margin-bottom: 20px; }
.btn-explore-now {
  margin-top: 20px;
  padding: 12px 30px;
  background: #111;
  color: #fff;
  border: none;
  font-weight: 600;
  cursor: pointer;
  transition: 0.3s;
}
.btn-explore-now:hover { background: #333; }
.list-complete-item { transition: all 0.6s ease; display: inline-block; width: 100%; }
.list-complete-enter-from, .list-complete-leave-to { opacity: 0; transform: translateY(30px); }
.list-complete-leave-active { position: absolute; }
.reveal-element { opacity: 0; transition: all 0.8s ease; }
.reveal-up { transform: translateY(30px); }
.reveal-element.active { opacity: 1; transform: translateY(0); }
</style>