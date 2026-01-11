<template>
  <div class="art-gallery-page">
    <!-- HERO SLIDESHOW (Giữ nguyên) -->
    <section class="hero-slideshow-section">
      <div class="slides-overlay-gradient"></div>
      <div v-for="(slide, index) in slides"
           :key="'hero-'+index"
           class="slide-item"
           :class="{ 'active': activeIndex === index }">
        <img :src="slide.url" class="slide-image-element" :alt="slide.title" />
        <div class="container hero-content-container d-flex justify-content-center align-items-center text-center">
          <div class="content-box">
            <span class="category-tag">{{ slide.category }}</span>
            <h1 class="art-title">{{ slide.title }}</h1>
            <p class="art-description mx-auto">{{ slide.description }}</p>
            <div class="cta-group">
              <button class="btn btn-dark btn-explore" @click="goToArtworkDetail(slide.id)">Khám phá tác phẩm</button>
            </div>
          </div>
        </div>
      </div>
      <div class="hero-footer">
        <div class="container d-flex justify-content-center">
          <div class="slide-indicators">
            <span v-for="(_, index) in slides"
                  :key="'ind-'+index"
                  :class="{ 'active': activeIndex === index }"
                  @click="activeIndex = index">
            </span>
          </div>
        </div>
      </div>
    </section>

    <div class="main-content-wrapper">
      <div class="container">

        <div class="section-header reveal-element reveal-up">
          <span class="section-label">Hành trình</span>
          <h2 class="section-title">Faith & Sea Collections</h2>
        </div>

        <!-- COLLECTION GRID (ĐÃ SỬA LAYOUT FLEXBOX & CLICK ROUTER) -->
        <div class="collection-grid">
          <div v-for="(item, idx) in collectionItems"
               :key="'col-'+idx"
               class="collection-item reveal-element reveal-up"
               :style="{ transitionDelay: (idx * 0.1) + 's' }"
               @click="handleCollectionClick(item.id)">

            <div class="image-zoom-wrapper">
              <img :src="item.url" class="collection-img" :alt="item.title">
            </div>

            <div class="collection-overlay">
              <span class="collection-icon">✦</span>
              <span class="collection-text">{{ item.title }}</span>
              <span class="collection-sub">Xem bộ sưu tập</span>
            </div>
          </div>
        </div>

        <div class="section-header reveal-element reveal-up" style="margin-top: 150px;">
          <span class="section-label">Góc Nhìn Nghệ Thuật</span>
          <h2 class="section-title">Câu Chuyện Đằng Sau Tác Phẩm</h2>
        </div>

        <!-- ARTICLES (Giữ nguyên logic click) -->
        <div v-for="(article, index) in displayArticles"
             :key="'art-'+article.id"
             class="row article-row reveal-element reveal-up"
             :class="{ 'flex-row-reverse': index % 2 !== 0 }">
          <div class="col-md-5 article-text-col">
            <div class="curator-note">
              <div class="article-meta">{{ article.meta }}</div>
              <h3 class="article-title">{{ article.title }}</h3>
              <p class="article-desc">{{ article.desc }}</p>
              <button class="read-more-btn" @click="handlePostClick(article.id)">Đọc chi tiết & Bình luận</button>
            </div>
          </div>
          <div class="col-md-7 article-image-col">
            <div class="article-image-wrapper" @click="handlePostClick(article.id)">
              <img :src="article.url" class="article-img" :alt="article.title">
            </div>
          </div>
        </div>

      </div>

      <!-- POSTER (Giữ nguyên) -->
      <section class="poster-section reveal-element reveal-up">
        <img src="https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807616/76_vtiixb.jpg" class="poster-bg" alt="Poster">
        <div class="poster-overlay"></div>
        <div class="container d-flex h-100 align-items-center w-100 poster-container-inner">
          <div class="poster-content">
            <span class="poster-tag">Triển lãm đặc biệt</span>
            <h2 class="poster-title">Nguyễn Văn Tùng<br>Miền Ký Ức</h2>
            <p class="poster-text">Khám phá tâm hồn qua những nét vẽ đầy đức tin.</p>
          </div>
        </div>
      </section>

      <!-- EVENTS GRID (Giữ nguyên) -->
      <div class="container" style="padding-bottom: 50px;">
        <div class="section-header reveal-element reveal-up">
          <span class="section-label">Tác phẩm tiêu biểu</span>
          <h2 class="section-title">Thư Viện Hình Ảnh</h2>
        </div>
        <div class="events-grid">
          <div v-for="(art, idx) in artworks"
               :key="'art-'+art.id"
               class="event-item reveal-element reveal-up"
               :style="{ transitionDelay: (idx * 0.1) + 's' }"
               @click="goToArtworkDetail(art.id)">
            <img :src="art.image_url || art.imageUrl" class="event-img" :alt="art.title">
            <div class="event-overlay">
              <span class="event-date">Xem chi tiết</span>
              <h4 class="event-title">{{ art.title }}</h4>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const router = useRouter();

// --- STATE ---
const artworks = ref([]);
const collections = ref([]);
const posts = ref([]);
const loading = ref(false);
const activeIndex = ref(0);

// --- FETCH DATA ---
const fetchAllData = async () => {
  loading.value = true;
  try {
    const [resArt, resCol, resPost] = await Promise.all([
      axios.get('/api/artworks'),
      axios.get('/api/collections'),
      axios.get('/api/posts')
    ]);
    artworks.value = resArt.data;
    collections.value = resCol.data;
    posts.value = resPost.data;
  } catch (err) {
    console.error("Lỗi kết nối Backend:", err);
  } finally {
    loading.value = false;
  }
};

// --- MAPPING ---
const slides = computed(() => {
  return artworks.value.slice(0, 8).map(art => ({
    id: art.id,
    url: art.image_url || art.imageUrl,
    title: art.title,
    description: art.description,
    category: 'Featured Artwork'
  }));
});

const collectionItems = computed(() => {
  return collections.value.map(c => ({
    id: c.id,
    title: c.title,
    url: c.thumbnail_url || c.thumbnailUrl
  }));
});

const displayArticles = computed(() => {
  return posts.value.map(post => ({
    id: post.id,
    title: post.title,
    meta: `Nghệ thuật • ${new Date(post.createdAt).toLocaleDateString('vi-VN')}`,
    desc: post.content ? post.content.substring(0, 160) + '...' : '',
    url: post.imageUrl || 'https://via.placeholder.com/600x400'
  }));
});

// --- NAVIGATION ---
const goToArtworkDetail = (artworkId) => {
  router.push(`/details/${artworkId}`);
};

const handlePostClick = (postId) => {
  // Logic tìm artwork tương ứng nếu có
  const post = posts.value.find(p => p.id === postId);
  if (post && post.artwork_id) {
    router.push(`/details/${post.artwork_id}`);
  } else {
    // Hoặc xử lý khác nếu chưa có logic blog riêng
    console.log("Post ID:", postId);
  }
};

const handleCollectionClick = (collectionId) => {
  console.log("Chuyển đến trang Artwork với Filter Collection:", collectionId);
  // Chuyển hướng sang trang 'Artwork' và kẹp theo query collectionId
  router.push({ name: 'Artwork', query: { collection: collectionId } });
};

// --- SLIDESHOW & ANIMATION ---
let slideInterval = null;
const startRotation = () => {
  slideInterval = setInterval(() => {
    if (slides.value.length) {
      activeIndex.value = (activeIndex.value + 1) % slides.value.length;
    }
  }, 6000);
};

const initScrollObserver = () => {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) entry.target.classList.add('active');
    });
  }, { threshold: 0.1 });
  document.querySelectorAll('.reveal-element').forEach(el => observer.observe(el));
};

onMounted(async () => {
  await fetchAllData();
  startRotation();
  nextTick(() => initScrollObserver());
});

onUnmounted(() => clearInterval(slideInterval));
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Inter:wght@300;400;500;600&display=swap');

/* --- COLLECTION GRID LAYOUT (NEW) --- */
.collection-grid {
  display: flex;
  flex-wrap: wrap; /* Cho phép xuống dòng */
  justify-content: center; /* Căn giữa tất cả các phần tử */
  gap: 30px; /* Khoảng cách giữa các ô */
  margin-bottom: 120px;
}

.collection-item {
  position: relative;
  overflow: hidden;
  height: 550px;
  cursor: pointer;
  /* Logic chia cột:
     - Flex-basis 30% để đảm bảo 3 cái nằm trên 1 hàng (30% * 3 + gap < 100%)
     - Nếu có 4 cái, cái thứ 4 sẽ rớt xuống và được justify-content: center căn giữa
  */
  flex: 0 0 calc(33.333% - 20px);
  max-width: 500px; /* Giới hạn chiều rộng tối đa */
  border-radius: 4px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.05);
  transition: transform 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94), box-shadow 0.6s ease;
}

.collection-item:hover {
  transform: translateY(-10px); /* Nổi nhẹ lên khi hover */
  box-shadow: 0 20px 40px rgba(0,0,0,0.15);
  z-index: 2;
}

.image-zoom-wrapper {
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.collection-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 1.2s cubic-bezier(0.19, 1, 0.22, 1); /* Zoom mượt */
}

.collection-item:hover .collection-img {
  transform: scale(1.1); /* Zoom ảnh bên trong */
}

/* OVERLAY MỚI */
.collection-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.4); /* Nền tối mờ */
  opacity: 0;
  transition: opacity 0.5s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.collection-icon {
  font-size: 2rem;
  color: #fff;
  transform: translateY(20px);
  transition: transform 0.5s ease 0.1s, opacity 0.5s ease 0.1s;
  opacity: 0;
  margin-bottom: 10px;
}

.collection-text {
  color: #fff;
  font-family: 'Playfair Display', serif;
  font-size: 2rem;
  transform: translateY(20px);
  transition: transform 0.5s ease 0.2s, opacity 0.5s ease 0.2s;
  opacity: 0;
}

.collection-sub {
  margin-top: 10px;
  font-family: 'Inter', sans-serif;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 2px;
  color: #ddd;
  border-bottom: 1px solid #ddd;
  padding-bottom: 3px;
  transform: translateY(20px);
  transition: transform 0.5s ease 0.3s, opacity 0.5s ease 0.3s;
  opacity: 0;
}

/* Hiệu ứng khi hover vào item */
.collection-item:hover .collection-overlay {
  opacity: 1;
}
.collection-item:hover .collection-icon,
.collection-item:hover .collection-text,
.collection-item:hover .collection-sub {
  transform: translateY(0);
  opacity: 1;
}

/* RESPONSIVE CHO COLLECTION */
@media (max-width: 992px) {
  .collection-item {
    flex: 0 0 calc(50% - 15px); /* Trên tablet chia 2 cột */
  }
}

@media (max-width: 768px) {
  .collection-item {
    flex: 0 0 100%; /* Mobile 1 cột */
    height: 400px;
  }
}

/* --- CÁC PHẦN CSS CŨ GIỮ NGUYÊN (Copy lại từ file cũ của em để đảm bảo không mất) --- */
.hero-slideshow-section {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background-color: #000;
  font-family: 'Inter', sans-serif;
}
.slides-overlay-gradient {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  background: radial-gradient(circle, rgba(255,255,255,0.2) 0%, rgba(255,255,255,0) 70%),
  linear-gradient(to bottom, rgba(255,255,255,0.5) 0%, rgba(255,255,255,0) 30%);
  z-index: 5; pointer-events: none;
}
.slide-item {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  opacity: 0; transition: opacity 2s ease-in-out; z-index: 1;
}
.slide-item.active { opacity: 1; z-index: 2; }
.slide-image-element {
  width: 100%; height: 100%; object-fit: cover;
  transform: scale(1.1); transition: transform 8s linear;
}
.slide-item.active .slide-image-element { transform: scale(1); }
.hero-content-container {
  position: absolute; top: 0; left: 0; right: 0; bottom: 0;
  z-index: 10; padding-top: 85px;
}
.content-box { max-width: 800px; animation: fadeInUp 1.5s ease forwards; }
.category-tag {
  display: block; text-transform: uppercase; letter-spacing: 3px;
  font-size: 13px; font-weight: 600; margin-bottom: 20px; color: #222;
}
.art-title {
  font-family: 'Playfair Display', serif;
  font-size: clamp(2.5rem, 8vw, 4.5rem);
  font-weight: 900; line-height: 1.2; margin-bottom: 25px; color: #000;
}
.art-description {
  font-size: 18px; line-height: 1.8; color: #333; margin-bottom: 40px;
  font-weight: 400; max-width: 600px;
}
.btn-explore {
  padding: 15px 45px; font-weight: 600; text-transform: uppercase;
  letter-spacing: 2px; border-radius: 0; font-size: 14px;
  transition: all 0.3s ease;
}
.btn-explore:hover { background-color: #333; transform: translateY(-3px); }
.hero-footer { position: absolute; bottom: 50px; left: 0; right: 0; z-index: 20; }
.slide-indicators { display: flex; gap: 15px; }
.slide-indicators span {
  width: 50px; height: 2px; background: rgba(0,0,0,0.15); cursor: pointer;
  transition: all 0.4s cubic-bezier(0.165, 0.84, 0.44, 1);
}
.slide-indicators span.active { background: #000; width: 80px; }
@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(40px); }
  to { opacity: 1; transform: translateY(0); }
}
.main-content-wrapper {
  position: relative; z-index: 10; background-color: #fdfdfd;
  padding-top: 100px; padding-bottom: 100px; font-family: 'Inter', sans-serif; color: #333;
}
.section-header { text-align: center; margin-bottom: 70px; }
.section-label {
  font-family: 'Inter', sans-serif; text-transform: uppercase; letter-spacing: 4px;
  font-size: 11px; color: #888; margin-bottom: 10px; display: block;
}
.section-title {
  font-family: 'Playfair Display', serif; font-size: 2.8rem; color: #1a1a1a; font-style: italic;
}
/* ARTICLES */
.article-row { margin-bottom: 100px; align-items: center; }
.article-text-col { padding: 40px; }
.curator-note {
  border-left: 1px solid rgba(0,0,0,0.15); padding-left: 30px; margin-left: 10px;
}
.article-meta {
  font-family: 'Inter', sans-serif; font-size: 12px; color: #999;
  margin-bottom: 15px; text-transform: uppercase; letter-spacing: 1px;
}
.article-title {
  font-family: 'Playfair Display', serif; font-size: 2.2rem; margin-bottom: 20px; color: #222;
}
.article-desc {
  font-family: 'Inter', sans-serif; font-size: 16px; line-height: 1.8;
  color: #555; margin-bottom: 30px; font-weight: 300;
}
.read-more-btn {
  background: none; border: none; padding: 0;
  font-family: 'Inter', sans-serif; font-size: 14px; font-weight: 600;
  color: #222; border-bottom: 1px solid #222; cursor: pointer; transition: opacity 0.3s;
}
.read-more-btn:hover { opacity: 0.6; }
.article-image-wrapper {
  position: relative; overflow: hidden; width: 100%; height: 500px;
  box-shadow: 0 15px 30px rgba(0,0,0,0.05); cursor: pointer;
}
.article-img {
  width: 100%; height: 100%; object-fit: cover; transition: transform 0.6s ease;
}
.article-image-wrapper:hover .article-img { transform: scale(1.03); }
/* POSTER */
.poster-section {
  position: relative; width: 100%; height: 600px; overflow: hidden;
  margin-bottom: 120px; display: flex; align-items: center;
}
.poster-bg {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  object-fit: cover; animation: slowZoom 20s infinite alternate; z-index: 1;
}
@keyframes slowZoom { from { transform: scale(1); } to { transform: scale(1.15); } }
.poster-overlay {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  background: linear-gradient(to right, rgba(255,255,255,0) 40%, rgba(255,255,255,0.7) 100%);
  z-index: 2;
}
.poster-container-inner { position: relative; z-index: 4; }
.poster-content {
  margin-left: auto; margin-right: 10%; max-width: 500px; text-align: right;
}
.poster-tag {
  font-family: 'Inter', sans-serif; text-transform: uppercase; letter-spacing: 2px;
  color: #555; margin-bottom: 15px; display: inline-block;
}
.poster-title {
  font-family: 'Playfair Display', serif; font-size: 3.5rem; font-style: italic;
  color: #2c3e50; line-height: 1.2; margin-bottom: 20px;
}
.poster-text { font-size: 16px; color: #444; margin-bottom: 30px; }
/* EVENTS */
.events-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 15px; }
.event-item {
  position: relative; height: 400px; overflow: hidden; cursor: pointer;
}
.event-img {
  width: 100%; height: 100%; object-fit: cover; transition: transform 0.6s ease;
}
.event-overlay {
  position: absolute; bottom: 0; left: 0; right: 0; padding: 20px;
  background: linear-gradient(to top, rgba(0,0,0,0.8), transparent);
  color: #fff; transform: translateY(100%); transition: transform 0.4s ease;
}
.event-title { font-family: 'Playfair Display', serif; font-size: 1.2rem; margin: 0; }
.event-date {
  font-size: 12px; opacity: 0.8; font-family: 'Inter', sans-serif; margin-bottom: 5px; display: block;
}
.event-item:hover .event-img { transform: scale(1.1); }
.event-item:hover .event-overlay { transform: translateY(0); }
.reveal-element { opacity: 0; transition: all 1s cubic-bezier(0.25, 0.46, 0.45, 0.94); }
.reveal-up { transform: translateY(50px); }
.reveal-element.active { opacity: 1; transform: translateY(0); }
@media (max-width: 992px) {
  .events-grid { grid-template-columns: repeat(2, 1fr); }
  .poster-title { font-size: 2.5rem; }
}
@media (max-width: 768px) {
  .art-title { font-size: 2.5rem; }
  .events-grid { grid-template-columns: 1fr; }
  .article-row { flex-direction: column !important; }
  .article-text-col, .article-image-col { width: 100%; padding: 20px 10px; }
  .article-image-col { order: -1; }
  .poster-content {
    margin-right: 5%; margin-left: 5%; text-align: center;
    background: rgba(255,255,255,0.8); padding: 30px;
  }
}
</style>