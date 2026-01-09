<template>
  <div class="favorites-page">

    <!-- 1. USER HEADER SECTION -->
    <div class="user-header-section">
      <div class="container">
        <div class="user-profile-card reveal-element reveal-down">
          <div class="avatar-wrapper">
            <img :src="currentUser.avatar" alt="User Avatar" class="user-avatar">
            <div class="status-indicator"></div>
          </div>
          <div class="user-info">
            <span class="greeting">Xin chào,</span>
            <h1 class="user-name">{{ currentUser.name }}</h1>
            <p class="user-meta">Thành viên từ 2024 • {{ favoriteArtworks.length }} tác phẩm yêu thích</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 2. FAVORITES GRID SECTION -->
    <div class="favorites-content-wrapper">
      <div class="container">

        <div class="section-controls d-flex justify-content-between align-items-center mb-5 reveal-element">
          <h2 class="section-title">Bộ Sưu Tập Cá Nhân</h2>
          <div class="filter-group">
            <span class="filter-label">Sắp xếp:</span>
            <select class="custom-select">
              <option>Mới nhất</option>
              <option>Cũ nhất</option>
              <option>Tên A-Z</option>
            </select>
          </div>
        </div>

        <!-- LIST ITEMS (Transition Group cho hiệu ứng xóa mượt) -->
        <transition-group name="list-complete" tag="div" class="row artwork-grid">

          <div v-for="(art, index) in favoriteArtworks"
               :key="art.id"
               class="col-lg-4 col-md-6 mb-5 list-complete-item reveal-element reveal-up"
               :style="{ transitionDelay: (index * 0.1) + 's' }">

            <div class="fav-item-card">
              <!-- Image Container -->
              <div class="image-container">
                <img :src="art.url" :alt="art.title" class="art-img">

                <!-- Overlay Actions -->
                <div class="overlay-actions">
                  <button class="btn-view-detail" @click="goToDetail(art.id)">
                    Xem chi tiết
                  </button>
                  <button class="btn-remove-fav" @click="removeFromFavorites(art.id)" title="Bỏ yêu thích">
                    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="currentColor" stroke="none"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>
                  </button>
                </div>
              </div>

              <!-- Info Container -->
              <div class="info-container">
                <span class="category">{{ art.category }}</span>
                <h3 class="title">{{ art.title }}</h3>
                <div class="artist">bởi {{ art.artist }}</div>
                <div class="added-date">Đã lưu: {{ formatDate(art.addedAt) }}</div>
              </div>
            </div>

          </div>

        </transition-group>

        <!-- EMPTY STATE (Hiện khi xóa hết) -->
        <div v-if="favoriteArtworks.length === 0" class="empty-state text-center reveal-element">
          <div class="empty-icon">♡</div>
          <h3>Chưa có tác phẩm nào</h3>
          <p>Hãy khám phá và lưu lại những tác phẩm bạn yêu thích nhé.</p>
          <button class="btn-explore-now" @click="$router.push('/artworks')">Khám phá ngay</button>
        </div>

      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();

// --- DATA GIẢ LẬP ---
const currentUser = ref({
  name: "Em Yêu",
  avatar: "https://lh3.googleusercontent.com/a/default-user=s96-c", // Avatar Google giả lập
  email: "emyeu@gmail.com"
});

const favoriteArtworks = ref([
  {
    id: 1,
    title: "Giấc Mơ Màu Lam",
    artist: "Lê Thiết Cương",
    category: "Sơn Dầu",
    url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807632/108_egeqhu.jpg",
    addedAt: "2024-10-20"
  },
  {
    id: 4,
    title: "Dáng Hình Em",
    artist: "Bùi Xuân Phái",
    category: "Chân Dung",
    url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807630/114_m9acs6.jpg",
    addedAt: "2024-11-05"
  },
  {
    id: 7,
    title: "Hoa Sen Mùa Hạ",
    artist: "Nguyễn Phan Chánh",
    category: "Lụa",
    url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807630/111_pgtpwq.jpg",
    addedAt: "2024-12-01"
  },
  {
    id: 11,
    title: "Đêm Đầy Sao",
    artist: "Hồng Việt Dũng",
    category: "Sơn Dầu",
    url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807625/106_nbbrif.jpg",
    addedAt: "2025-01-02"
  },
  {
    id: 2,
    title: "Chiều Thu Hà Nội",
    artist: "Phạm Luận",
    category: "Màu Nước",
    url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807630/116_vr2wsq.jpg",
    addedAt: "2025-01-08"
  },
  {
    id: 12,
    title: "Bến Vắng",
    artist: "Đỗ Quang Em",
    category: "Màu Nước",
    url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807625/93_rcjmzf.jpg",
    addedAt: "2025-01-09"
  }
]);

// --- METHODS ---
const removeFromFavorites = (id) => {
  // Tìm index và xóa khỏi mảng -> Vue TransitionGroup sẽ lo phần hiệu ứng
  const index = favoriteArtworks.value.findIndex(art => art.id === id);
  if (index !== -1) {
    favoriteArtworks.value.splice(index, 1);
  }
};

const goToDetail = (id) => {
  router.push(`/artwork/${id}`);
};

const formatDate = (dateStr) => {
  const date = new Date(dateStr);
  return date.toLocaleDateString('vi-VN', { day: 'numeric', month: 'long', year: 'numeric' });
};

// --- ANIMATION ON SCROLL ---
onMounted(() => {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('active');
      }
    });
  }, { threshold: 0.1 });

  document.querySelectorAll('.reveal-element').forEach(el => observer.observe(el));
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Inter:wght@300;400;500;600&display=swap');

.favorites-page {
  background-color: #f8f8f8;
  min-height: 100vh;
  padding-top: 100px; /* Tránh header fixed */
  font-family: 'Inter', sans-serif;
}

/* 1. USER HEADER */
.user-header-section {
  padding: 40px 0 60px;
  background: linear-gradient(to bottom, #fff 0%, #f8f8f8 100%);
  border-bottom: 1px solid #eee;
}

.user-profile-card {
  display: flex;
  align-items: center;
  gap: 30px;
}

.avatar-wrapper {
  position: relative;
}

.user-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #fff;
  box-shadow: 0 5px 15px rgba(0,0,0,0.08);
}

.status-indicator {
  position: absolute;
  bottom: 5px;
  right: 5px;
  width: 18px;
  height: 18px;
  background-color: #2ecc71; /* Online green */
  border: 3px solid #fff;
  border-radius: 50%;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.greeting {
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 2px;
  color: #888;
  margin-bottom: 5px;
}

.user-name {
  font-family: 'Playfair Display', serif;
  font-size: 2.5rem;
  font-weight: 700;
  color: #111;
  margin: 0;
}

.user-meta {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

/* 2. FAVORITES GRID */
.favorites-content-wrapper {
  padding: 60px 0 100px;
}

.section-title {
  font-family: 'Playfair Display', serif;
  font-size: 1.8rem;
  font-style: italic;
  color: #333;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
}

.filter-label { color: #888; }

.custom-select {
  border: none;
  background: transparent;
  font-weight: 600;
  color: #111;
  cursor: pointer;
  outline: none;
}

/* ITEM CARD STYLE */
.fav-item-card {
  background: #fff;
  border-radius: 4px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0,0,0,0.03);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  height: 100%;
}

.fav-item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 40px rgba(0,0,0,0.08);
}

.image-container {
  position: relative;
  width: 100%;
  height: 300px; /* Chiều cao ảnh */
  overflow: hidden;
}

.art-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.image-container:hover .art-img {
  transform: scale(1.05);
}

/* Overlay Actions */
.overlay-actions {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.4);
  opacity: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 15px;
  transition: opacity 0.3s ease;
}

.image-container:hover .overlay-actions {
  opacity: 1;
}

.btn-view-detail {
  padding: 10px 25px;
  background: #fff;
  color: #111;
  border: none;
  font-size: 13px;
  text-transform: uppercase;
  letter-spacing: 1px;
  cursor: pointer;
  transform: translateY(20px);
  transition: all 0.3s ease;
}

.btn-remove-fav {
  position: absolute;
  top: 15px;
  right: 15px;
  background: #fff;
  border: none;
  width: 35px;
  height: 35px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #e74c3c; /* Màu đỏ */
  cursor: pointer;
  transform: scale(0.8);
  transition: all 0.3s ease;
}

.image-container:hover .btn-view-detail {
  transform: translateY(0);
}
.image-container:hover .btn-remove-fav {
  transform: scale(1);
}

.btn-remove-fav:hover {
  background: #e74c3c;
  color: #fff;
}

/* INFO CONTAINER */
.info-container {
  padding: 20px 25px;
}

.category {
  font-size: 11px;
  text-transform: uppercase;
  color: #999;
  letter-spacing: 1px;
  display: block;
  margin-bottom: 5px;
}

.title {
  font-family: 'Playfair Display', serif;
  font-size: 1.4rem;
  margin: 0 0 5px;
  color: #111;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.artist {
  font-size: 13px;
  color: #555;
  font-style: italic;
  margin-bottom: 15px;
}

.added-date {
  font-size: 11px;
  color: #bbb;
  border-top: 1px solid #f0f0f0;
  padding-top: 10px;
}

/* EMPTY STATE */
.empty-state {
  padding: 80px 0;
}
.empty-icon {
  font-size: 60px;
  color: #ddd;
  margin-bottom: 20px;
}
.btn-explore-now {
  margin-top: 20px;
  padding: 12px 30px;
  background: #111;
  color: #fff;
  border: none;
  text-transform: uppercase;
  font-size: 13px;
  cursor: pointer;
}

/* VUE TRANSITION GROUP: LIST COMPLETE */
.list-complete-item {
  transition: all 0.6s ease;
  display: inline-block; /* Quan trọng để transition hoạt động */
  width: 100%; /* Đảm bảo grid column hoạt động đúng */
}

.list-complete-enter-from,
.list-complete-leave-to {
  opacity: 0;
  transform: translateY(30px);
}

.list-complete-leave-active {
  position: absolute; /* Giúp item bị xóa không chiếm chỗ khi đang fade out */
}

/* ANIMATION REVEAL */
.reveal-element {
  opacity: 0;
  transition: all 0.8s ease;
}
.reveal-up { transform: translateY(30px); }
.reveal-down { transform: translateY(-30px); }

.reveal-element.active {
  opacity: 1;
  transform: translateY(0);
}
</style>