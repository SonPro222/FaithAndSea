<template>
  <div class="artist-detail-page mt-5" v-if="profile">

    <div class="artist-hero">
      <div class="container-fluid p-0">
        <div class="row g-0">
          <div class="col-lg-5 col-md-12 hero-image-col reveal-element reveal-right">
            <div class="portrait-wrapper">
              <img :src="mainStory.thumbnailUrl || 'https://via.placeholder.com/800x1200'"
                   :alt="profile.artistInfo.name" class="artist-portrait">
              <div class="signature-overlay">
                <span class="signature-text">{{ profile.artistInfo.name }}</span>
              </div>
            </div>
          </div>

          <div class="col-lg-7 col-md-12 hero-info-col d-flex flex-column justify-content-center">
            <div class="info-content reveal-element reveal-left">
              <span class="label-top">Họa Sĩ Đương Đại</span>
              <h1 class="artist-name">{{ profile.artistInfo.name }}</h1>

              <div class="quote-box">
                <p>"{{ mainStory?.title }}"</p>
              </div>

              <div class="stat-row">
                <div class="stat-item">
                  <span class="num">{{ profile.totalArtworks }}</span>
                  <span class="lbl">Tác Phẩm</span>
                </div>
                <div class="stat-item">
                  <span class="num">{{ profile.stories.length }}</span>
                  <span class="lbl">Sự Kiện</span>
                </div>
                <div class="stat-item">
                  <span class="num">{{ getYear(profile.artistInfo.createdAt) }}</span>
                  <span class="lbl">Tham Gia</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="container bio-section">
      <div class="row">
        <div class="col-lg-8 bio-text-col reveal-element reveal-up">
          <h2 class="section-heading">Câu Chuyện</h2>
          <div class="bio-content" v-if="mainStory">


            <p class="drop-cap" style="white-space: pre-line;">{{ mainStory.content }}</p>
          </div>
          <button class="btn-follow mt-4">
            <span class="icon">+</span> Theo dõi Họa sĩ
          </button>
        </div>

        <div class="col-lg-4 timeline-col reveal-element reveal-up" style="transition-delay: 0.2s;">
          <h3 class="sidebar-heading">Chặng Đường</h3>
          <ul class="timeline-list">
            <li class="timeline-item" v-for="post in profile.stories" :key="post.id">
              <span class="year">{{ getYear(post.createdAt) }}</span>
              <span class="event">{{ post.title }}</span>
            </li>
          </ul>
        </div>
      </div>
    </div>

    <div class="artist-gallery-section">
      <div class="container">
        <div class="gallery-header text-center reveal-element reveal-up">
          <span class="sub-head">Bộ Sưu Tập Của</span>
          <h2 class="gallery-title">{{ profile.artistInfo.name }}</h2>
          <div class="divider"></div>
        </div>

        <div class="row g-4">
          <div v-for="(art, index) in displayedArtworks"
               :key="art.id"
               class="col-md-4 col-sm-6 reveal-element reveal-up"
               :style="{ transitionDelay: (index % 9 * 0.1) + 's' }">

            <div class="art-card" @click="goToArtwork(art.id)">
              <div class="img-box">
                <img :src="art.imageUrl" :alt="art.title">
                <div class="hover-overlay">
                  <span>Xem chi tiết</span>
                </div>
              </div>
              <div class="meta-box">
                <h3>{{ art.title }}</h3>
                <span class="cat">Lượt xem: {{ art.viewCount }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="text-center mt-5 reveal-element reveal-up"
             v-if="profile && profile.artworks && profile.artworks.length > displayLimit">
          <button class="btn-show-more" @click="showMoreArtworks">
            Xem thêm tác phẩm
            <span class="ms-2">↓</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const route = useRoute();
const artistId = 1; // Lấy ID từ URL
const displayLimit = ref(9); // Mặc định hiển thị 9 tác phẩm

// --- DATA STATES ---
const profile = ref(null); // Lưu toàn bộ cục JSON trả về

// --- API FETCHING ---
const fetchArtistProfile = async () => {
  try {
    const res = await axios.get(`/api/artists/${artistId}/profile`);
    profile.value = res.data;

    // Khởi tạo lại hiệu ứng reveal sau khi DOM đã render dữ liệu mới
    setTimeout(() => initRevealEffect(), 300);
  } catch (error) {
    console.error("Lỗi fetch profile:", error);
  }
};

// --- COMPUTED PROPERTIES (Xử lý dữ liệu) ---

// 1. Lấy bài viết số 4 cho phần "Câu chuyện"
const mainStory = computed(() => {
  if (!profile.value?.stories) return null;
  // Tìm bài viết có ID = 4, nếu không thấy lấy bài đầu tiên làm fallback
  return profile.value.stories.find(s => s.id === 4) || profile.value.stories[0];
});

// 2. Định dạng năm
const getYear = (dateStr) => dateStr ? new Date(dateStr).getFullYear() : '2024';

// 3. Chuyển hướng
const goToArtwork = (id) => {
  router.push(`/artwork/${id}`);
};

// --- ANIMATION ---
const initRevealEffect = () => {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('active');
      }
    });
  }, { threshold: 0.15 });

  document.querySelectorAll('.reveal-element').forEach(el => observer.observe(el));
};
// Thêm vào trong <script setup>

// Hàm xử lý khi nhấn Xem thêm
const showMoreArtworks = () => {
  displayLimit.value += 9;
  // Sau khi tăng limit, cần kích hoạt lại hiệu ứng reveal cho các tấm mới hiện
  setTimeout(() => initRevealEffect(), 100);
};
// Tạo một computed để lọc danh sách hiển thị
const displayedArtworks = computed(() => {
  if (!profile.value?.artworks) return [];
  return profile.value.artworks.slice(0, displayLimit.value);
});
onMounted(() => {
  fetchArtistProfile();
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Inter:wght@300;400;500;600&family=Dancing+Script:wght@500&display=swap');

.artist-detail-page {
  background-color: #fff;
  font-family: 'Inter', sans-serif;
  overflow-x: hidden;
  padding-top: 80px; /* Tránh header fixed */
}

/* 1. HERO SECTION */
.artist-hero {
  min-height: 90vh;
  background: #fdfdfd;
  display: flex;
  align-items: center;
}

.portrait-wrapper {
  position: relative;
  height: 90vh;
  overflow: hidden;
}

.artist-portrait {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: grayscale(20%); /* Làm ảnh nghệ thuật hơn */
  transition: transform 1.5s ease;
}

.portrait-wrapper:hover .artist-portrait {
  transform: scale(1.03);
  filter: grayscale(0%);
}

.signature-overlay {
  position: absolute;
  bottom: 40px;
  right: -20px;
  z-index: 2;
  background: #fff;
  padding: 10px 30px;
}

.signature-text {
  font-family: 'Dancing Script', cursive; /* Font chữ ký */
  font-size: 2rem;
  color: #111;
}

.hero-info-col {
  padding: 60px 80px;
}

.label-top {
  display: block;
  font-size: 13px;
  text-transform: uppercase;
  letter-spacing: 4px;
  color: #999;
  margin-bottom: 10px;
}

.artist-name {
  font-family: 'Playfair Display', serif;
  font-size: 5rem;
  font-weight: 700;
  color: #111;
  line-height: 1;
  margin-bottom: 40px;
}

.quote-box {
  border-left: 3px solid #111;
  padding-left: 30px;
  margin-bottom: 50px;
}
.quote-box p {
  font-family: 'Playfair Display', serif;
  font-size: 1.5rem;
  font-style: italic;
  color: #444;
  margin: 0;
}

.stat-row {
  display: flex;
  gap: 50px;
}
.stat-item {
  display: flex;
  flex-direction: column;
}
.stat-item .num {
  font-size: 2.5rem;
  font-weight: 700;
  font-family: 'Playfair Display', serif;
  color: #111;
}
.stat-item .lbl {
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #888;
}

/* 2. BIO SECTION */
.bio-section {
  padding: 100px 0;
}

.section-heading {
  font-family: 'Playfair Display', serif;
  font-size: 2.5rem;
  margin-bottom: 30px;
}

.bio-content {
  font-size: 18px;
  line-height: 1.8;
  color: #333;
  text-align: justify;
}

/* Drop Cap: Chữ cái đầu to */
.drop-cap::first-letter {
  font-family: 'Playfair Display', serif;
  font-size: 4rem;
  float: left;
  line-height: 0.8;
  padding-right: 15px;
  padding-top: 5px;
  font-weight: 700;
  color: #111;
}

.btn-follow {
  background: #111;
  color: #fff;
  border: none;
  padding: 12px 30px;
  text-transform: uppercase;
  font-size: 12px;
  letter-spacing: 2px;
  cursor: pointer;
  transition: all 0.3s;
}
.btn-follow:hover {
  background: #333;
  transform: translateY(-2px);
}

.sidebar-heading {
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 2px;
  color: #111;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
  margin-bottom: 25px;
  margin-top: 10px;
}

.timeline-list {
  list-style: none;
  padding: 0;
}
.timeline-item {
  display: flex;
  margin-bottom: 20px;
  align-items: baseline;
}
.timeline-item .year {
  font-weight: 700;
  width: 60px;
  color: #111;
}
.timeline-item .event {
  color: #666;
  font-size: 15px;
}

/* 3. GALLERY SECTION */
.artist-gallery-section {
  background: #f8f8f8;
  padding: 100px 0;
}

.gallery-header { margin-bottom: 60px; }
.sub-head { font-size: 12px; text-transform: uppercase; letter-spacing: 3px; color: #888; }
.gallery-title { font-family: 'Playfair Display', serif; font-size: 3rem; margin: 10px 0 20px; }
.divider { width: 50px; height: 2px; background: #111; margin: 0 auto; }

.art-card {
  cursor: pointer;
}

.img-box {
  position: relative;
  height: 350px;
  overflow: hidden;
  margin-bottom: 15px;
}

.img-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.hover-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}
.hover-overlay span {
  color: #fff;
  border: 1px solid #fff;
  padding: 10px 20px;
  text-transform: uppercase;
  font-size: 12px;
  letter-spacing: 2px;
}

.art-card:hover .img-box img { transform: scale(1.05); }
.art-card:hover .hover-overlay { opacity: 1; }

.meta-box h3 {
  font-family: 'Playfair Display', serif;
  font-size: 1.4rem;
  margin: 0;
  color: #222;
}
.meta-box .cat {
  font-size: 12px;
  color: #777;
  text-transform: uppercase;
}

/* ANIMATION */
.reveal-element { opacity: 0; transition: all 1s cubic-bezier(0.25, 0.46, 0.45, 0.94); }
.reveal-up { transform: translateY(50px); }
.reveal-left { transform: translateX(50px); }
.reveal-right { transform: translateX(-50px); }

.reveal-element.active {
  opacity: 1;
  transform: translateY(0) translateX(0);
}

/* RESPONSIVE */
@media (max-width: 991px) {
  .hero-info-col { padding: 40px 20px; }
  .artist-name { font-size: 3.5rem; }
  .portrait-wrapper { height: 60vh; }
  .stat-row { gap: 20px; }
  .bio-text-col { margin-bottom: 40px; }
}
.btn-show-more {
  background: transparent;
  color: #111;
  border: 1px solid #111;
  padding: 15px 40px;
  text-transform: uppercase;
  font-size: 13px;
  letter-spacing: 2px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.4s ease;
  position: relative;
  overflow: hidden;
}

.btn-show-more:hover {
  background: #111;
  color: #fff;
  padding-right: 50px; /* Hiệu ứng giãn nút nhẹ */
}

.btn-show-more span {
  transition: transform 0.3s ease;
}

.btn-show-more:hover span {
  display: inline-block;
  transform: translateY(3px); /* Mũi tên đi xuống khi hover */
}
</style>