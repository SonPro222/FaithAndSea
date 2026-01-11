<template>
  <div class="favorites-page">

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
            <p class="user-meta">
              ID: {{ currentUser.id }} • Đã lưu {{ favoriteArtworks.length }} tác phẩm
            </p>
          </div>
        </div>
      </div>
    </div>

    <div class="favorites-content-wrapper">
      <div class="container">

        <div class="section-controls d-flex justify-content-between align-items-center mb-5 reveal-element">
          <h2 class="section-title">Bộ Sưu Tập Của Tôi</h2>
          <button class="btn-explore-link" @click="$router.push('/artwork')">
            Khám phá thêm →
          </button>
        </div>

        <transition-group name="list-complete" tag="div" class="row g-4">

          <div v-for="(art, index) in favoriteArtworks"
               :key="art.id"
               class="col-lg-4 col-md-6 list-complete-item reveal-element reveal-up"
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
                    <div class="artist">Họa sĩ ID: {{ art.artistId }}</div>
                  </div>
                  <span class="category-badge">{{ art.medium || 'Artwork' }}</span>
                </div>

                <div class="meta-row">
                  <span>{{ art.widthCm }}x{{ art.heightCm }} cm</span>
                  <span>•</span>
                  <span>{{ art.yearCreated }}</span>
                </div>
              </div>

            </div>
          </div>

        </transition-group>

        <div v-if="favoriteArtworks.length === 0" class="empty-state text-center reveal-element">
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
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();

// --- 1. THÔNG TIN NGƯỜI DÙNG (Giả lập theo yêu cầu) ---
const userId = 1; // ID cố định là 1 (Admin)
const currentUser = ref({
  id: userId,
  name: "Admin",
  avatar: "https://ui-avatars.com/api/?name=Admin&background=0D8ABC&color=fff",
});

// --- 2. DATA TÁC PHẨM YÊU THÍCH ---
const favoriteArtworks = ref([]);

// Hàm lấy danh sách yêu thích
// LƯU Ý: Do API bạn cung cấp không có endpoint "Lấy danh sách yêu thích của User",
// nên tôi sẽ giả lập bằng cách:
// 1. Gọi API lấy toàn bộ Artworks (/api/artworks)
// 2. Gọi API check xem user đã like chưa (API này thiếu), nên tôi sẽ giả định
//    là server trả về list những cái đã like, hoặc tôi sẽ mock data mẫu
//    để bạn thấy giao diện hoạt động.
const fetchFavorites = async () => {
  try {
    // Gọi API lấy toàn bộ artwork
    const res = await axios.get('/api/artworks');
    const allArtworks = res.data;

    // --- GIẢ LẬP LOGIC LỌC FAVORITES ---
    // Vì không có API "Get Favorites By User", tôi sẽ lấy ngẫu nhiên 3-4 cái từ list
    // để giả vờ là user này đã like chúng.
    // Trong thực tế, Backend cần cung cấp API: GET /api/users/{id}/favorites
    favoriteArtworks.value = allArtworks.slice(0, 5); // Lấy 5 cái đầu làm mẫu

  } catch (error) {
    console.error("Lỗi tải dữ liệu:", error);
  }
};

// --- 3. XỬ LÝ BỎ YÊU THÍCH ---
const removeFavorite = async (artworkId) => {
  if(!confirm("Bạn muốn xóa tác phẩm này khỏi danh sách yêu thích?")) return;

  try {
    // Gọi API Toggle Like (Vì đã like rồi, gọi lần nữa sẽ thành unlike)
    // POST /api/likes/artwork/{artworkId}?userId=1
    await axios.post(`/api/likes/artwork/${artworkId}`, null, {
      params: { userId: userId }
    });

    // Xóa khỏi mảng hiển thị (Hiệu ứng list-complete sẽ lo phần animation)
    const index = favoriteArtworks.value.findIndex(art => art.id === artworkId);
    if (index !== -1) {
      favoriteArtworks.value.splice(index, 1);
    }

  } catch (error) {
    console.error("Lỗi khi bỏ yêu thích:", error);
    alert("Có lỗi xảy ra, vui lòng thử lại.");
  }
};

// --- 4. ĐIỀU HƯỚNG ---
const goToDetail = (id) => {
  router.push(`/details/${id}`); // Khớp với router: path: '/details/:id'
};

// --- ANIMATION ON SCROLL ---
onMounted(() => {
  fetchFavorites();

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
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@700&family=Inter:wght@300;400;500;600&display=swap');

.favorites-page {
  background-color: #f9f9f9;
  min-height: 100vh;
  padding-top: 80px;
  font-family: 'Inter', sans-serif;
}

/* --- HEADER USER --- */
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

/* --- GRID CONTENT --- */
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

/* --- CARD ITEM STYLE --- */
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

/* IMAGE WRAPPER (Tỷ lệ 3:2 = Height 2/3 Width) */
.image-wrapper {
  position: relative;
  width: 100%;
  padding-top: 66.66%; /* 2/3 = 66.66% */
  overflow: hidden;
}

/* Ken Burns Box & Animation */
.ken-burns-box {
  position: absolute;
  top: 0; left: 0; width: 100%; height: 100%;
  overflow: hidden;
}
.art-img-motion {
  width: 100%;
  height: 100%;
  object-fit: cover;
  /* Animation nhẹ nhàng liên tục */
  animation: kenBurns 20s infinite alternate linear;
}

@keyframes kenBurns {
  0% { transform: scale(1) translate(0, 0); }
  50% { transform: scale(1.1) translate(-2%, 1%); }
  100% { transform: scale(1.05) translate(1%, -2%); }
}

/* Overlay & Button */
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

/* INFO */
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

/* EMPTY STATE */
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

/* TRANSITIONS */
.list-complete-item { transition: all 0.6s ease; display: inline-block; width: 100%; }
.list-complete-enter-from, .list-complete-leave-to { opacity: 0; transform: translateY(30px); }
.list-complete-leave-active { position: absolute; }

.reveal-element { opacity: 0; transition: all 0.8s ease; }
.reveal-up { transform: translateY(30px); }
.reveal-element.active { opacity: 1; transform: translateY(0); }
</style>