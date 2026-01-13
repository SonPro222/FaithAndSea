<template>
  <div class="art-gallery-page">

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

          <div class="collection-grid">
            <div v-for="(item, idx) in displayCollections"
                 :key="'col-'+item.id"
                 class="collection-item reveal-element reveal-up"
                 :style="{ transitionDelay: (idx % 3 * 0.1) + 's' }"
                 @click="handleCollectionClick(item.id)">
              <div class="image-zoom-wrapper">
                <img :src="item.url" class="collection-img" :alt="item.title" loading="lazy">
              </div>
              <div class="collection-overlay">
                <span class="collection-icon">✦</span>
                <span class="collection-text">{{ item.title }}</span>
                <span class="collection-sub">Xem bộ sưu tập</span>
              </div>
            </div>
          </div>

          <div class="load-more-container text-center reveal-element reveal-up" style="margin-top: -50px; margin-bottom: 100px;">
            <button v-if="visibleCollectionCount < totalCollectionsCount"
                    class="btn-control btn-load-more"
                    @click="loadMoreCollections">
              Xem thêm bộ sưu tập <span>↓</span>
            </button>

            <button v-if="visibleCollectionCount > 6"
                    class="btn-control btn-collapse ms-3"
                    @click="collapseCollections">
              Thu gọn <span>↑</span>
            </button>
          </div>

          <div class="section-header reveal-element reveal-up" style="margin-top: 50px;">
            <span class="section-label">Góc Nhìn Nghệ Thuật</span>
            <h2 class="section-title">Câu Chuyện Đằng Sau Tác Phẩm</h2>
          </div>

          <div class="articles-container">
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
                  <img :src="article.url" class="article-img" :alt="article.title" loading="lazy">
                </div>
              </div>
            </div>

            <div class="load-more-container text-center reveal-element reveal-up">
              <button v-if="visiblePostCount < totalPostsCount"
                      class="btn-control btn-load-more"
                      @click="loadMorePosts">
                Xem thêm bài viết <span>↓</span>
              </button>

              <button v-if="visiblePostCount > 5"
                      class="btn-control btn-collapse ms-3"
                      @click="collapsePosts">
                Thu gọn <span>↑</span>
              </button>
            </div>
          </div>

        </div>

        <section class="poster-section reveal-element reveal-up">
          <img :src="posterData.imageUrl" class="poster-bg" :alt="posterData.title" loading="lazy">

          <div class="poster-overlay"></div>

          <div class="container poster-container-inner">
            <div class="poster-content">

              <div class="poster-header">
                <span class="poster-tag">Triển lãm đặc biệt • {{ posterData.artistName }}</span>
                <h2 class="poster-title">{{ posterData.title }}</h2>
                <div class="gold-divider"></div>
              </div>

              <div class="poster-body">
                <p class="poster-text">{{ posterData.description }}</p>
              </div>

              <div class="poster-footer-info">
                <div class="info-item">
                  <span class="info-label">Địa điểm:</span>
                  <span class="info-value">{{ posterData.location }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">Thời gian:</span>
                  <span class="info-value">{{ posterData.startDate }} - {{ posterData.endDate }}</span>
                </div>
              </div>

            </div>
          </div>
        </section>

        <div class="container" style="padding-bottom: 50px;">
          <div class="section-header reveal-element reveal-up">
            <span class="section-label">Tác phẩm tiêu biểu</span>
            <h2 class="section-title">Thư Viện Tác Phẩm</h2>
          </div>

          <div class="events-grid">
            <div v-for="(art, idx) in displayArtworks"
                 :key="'gallery-'+art.id"
                 class="event-item reveal-element reveal-up"
                 :style="{ transitionDelay: (idx % 4 * 0.1) + 's' }"
                 @click="goToArtworkDetail(art.id)">
              <img :src="art.image_url || art.imageUrl" class="event-img" :alt="art.title" loading="lazy">
              <div class="event-overlay">
                <span class="event-date">Xem chi tiết</span>
                <h4 class="event-title">{{ art.title }}</h4>
              </div>
            </div>
          </div>

          <div class="load-more-container text-center reveal-element reveal-up" style="margin-top: 50px;">
            <button v-if="visibleArtworkCount < totalArtworksCount"
                    class="btn-control btn-load-more"
                    @click="loadMoreArtworks">
              Xem thêm tác phẩm <span>↓</span>
            </button>

            <button v-if="visibleArtworkCount > 8"
                    class="btn-control btn-collapse ms-3"
                    @click="collapseArtworks">
              Thu gọn <span>↑</span>
            </button>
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

// --- CẤU HÌNH HIỂN THỊ (PAGINATION) ---
const visibleCollectionCount = ref(6);
const visiblePostCount = ref(5);
const visibleArtworkCount = ref(8);

let observer = null;


// GIẢ LẬP DỮ LIỆU
const posterData = ref({
  title: 'TRUSTING FAITH',
  description: `Thập giá là biểu tượng cho tình yêu của Thiên Chúa dành cho nhân loại.
Nỗi đau từ hình ảnh Chúa Giêsu chịu đóng đinh vỡ òa trên đồi Thiên An – Huế.
Sự ám ảnh về hình tượng Thiên Chúa nơi bức tượng đã bị con người phá vỡ… và cũng vỡ ra trong chính tôi.

Từ những day dứt đó, tôi đã sáng tác nên chuỗi tác phẩm “Trusting Faith”.
Tình yêu của Ngài là vô hạn và bao la.
Con người luôn được tha thứ cho mọi lỗi lầm của mình.

“Lạy Cha, xin tha cho họ, vì họ không biết việc họ làm.”
(Lc 23, 34)`,
  artistName: 'Nguyễn Văn Tùng',
  location: 'Đồi Thiên An, Huế',
  startDate: '01/01/2026',
  endDate: '31/12/2026',
  // Dùng ảnh cũ hoặc ảnh mới tùy em, ở đây anh dùng lại link ảnh trong code cũ của em
  imageUrl: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1768220831/gl10_rg3dtg.jpg'
});
// --- FETCH DATA ---
const fetchAllData = async () => {
  loading.value = true;
  try {
    const [resArt, resCol, resPost] = await Promise.all([
      axios.get('/api/artworks/by-year'),
      axios.get('/api/collections'),
      axios.get('/api/posts')
    ]);

    artworks.value = resArt.data;
    collections.value = resCol.data;
    const rawPosts = resPost.data;
    // Sắp xếp bài viết mới nhất lên đầu
    posts.value = rawPosts.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));

  } catch (err) {
    console.error("Lỗi kết nối Backend:", err);
  } finally {
    loading.value = false;
    refreshObserver();
  }
};

// --- COMPUTED PROPERTIES ---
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
const displayCollections = computed(() => {
  return collectionItems.value.slice(0, visibleCollectionCount.value);
});
const totalCollectionsCount = computed(() => collectionItems.value.length);

const displayArticles = computed(() => {
  const mapped = posts.value.map(post => ({
    id: post.id,
    title: post.title,
    meta: `Nghệ thuật • ${new Date(post.createdAt).toLocaleDateString('vi-VN')}`,
    desc: post.content ? post.content.substring(0, 160) + '...' : '',
    url: post.imageUrl || 'https://via.placeholder.com/600x400'
  }));
  return mapped.slice(0, visiblePostCount.value);
});
const totalPostsCount = computed(() => posts.value.length);

const displayArtworks = computed(() => {
  return artworks.value.slice(0, visibleArtworkCount.value);
});
const totalArtworksCount = computed(() => artworks.value.length);


// --- EVENT HANDLERS ---

const refreshObserver = async () => {
  await nextTick();
  if (!observer) {
    observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          entry.target.classList.add('active');
          observer.unobserve(entry.target);
        }
      });
    }, { threshold: 0.1 });
  }
  document.querySelectorAll('.reveal-element:not(.active)').forEach(el => observer.observe(el));
};

// LOAD MORE Logic
const loadMoreCollections = async () => { visibleCollectionCount.value += 6; await refreshObserver(); };
const collapseCollections = () => { visibleCollectionCount.value = 6; };
const loadMorePosts = async () => { visiblePostCount.value += 5; await refreshObserver(); };
const collapsePosts = () => { visiblePostCount.value = 5; };
const loadMoreArtworks = async () => { visibleArtworkCount.value += 8; await refreshObserver(); };
const collapseArtworks = () => { visibleArtworkCount.value = 8; };

// --- NAVIGATION (QUAN TRỌNG) ---

// Chuyển hướng đến chi tiết tác phẩm (Dùng cho Slider & Gallery)
const goToArtworkDetail = (artworkId) => {
  router.push({ name: 'Detail', params: { id: artworkId } });
};

// Chuyển hướng khi click vào bài viết (Tìm artwork liên quan)
const handlePostClick = (postId) => {
  // Tìm bài viết gốc trong mảng posts
  const post = posts.value.find(p => p.id === postId);

  if (post) {
    // Ưu tiên lấy ID tác phẩm từ các trường có thể trả về từ API
    const artworkId = post.artwork_id || post.artworkId || (post.artwork ? post.artwork.id : null);

    if (artworkId) {
      // Chuyển hướng sang trang Detail theo ID tác phẩm
      router.push({ name: 'Detail', params: { id: artworkId } });
    } else {
      console.warn("Bài viết này không liên kết với tác phẩm nào.");
      // Tùy chọn: Có thể alert hoặc không làm gì
    }
  }
};

// Chuyển hướng đến trang danh sách tác phẩm theo bộ sưu tập
const handleCollectionClick = (collectionId) => {
  router.push({ name: 'Artwork', query: { collection: collectionId } });
};

// --- SLIDESHOW ---
let slideInterval = null;
const startRotation = () => {
  slideInterval = setInterval(() => {
    if (slides.value.length) {
      activeIndex.value = (activeIndex.value + 1) % slides.value.length;
    }
  }, 6000);
};

onMounted(async () => {
  await fetchAllData();
  startRotation();
});

onUnmounted(() => {
  clearInterval(slideInterval);
  if (observer) observer.disconnect();
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Inter:wght@300;400;500;600&display=swap');

/* --- BUTTON STYLES --- */
.load-more-container { margin-top: 20px; margin-bottom: 50px; }
.btn-control { background-color: transparent; border: 1px solid #333; color: #333; padding: 12px 35px; font-family: 'Inter', sans-serif; text-transform: uppercase; font-size: 13px; letter-spacing: 2px; cursor: pointer; transition: all 0.3s ease; }
.btn-control:hover { background-color: #333; color: #fff; transform: translateY(-2px); }
.btn-collapse { border-color: #999; color: #666; }
.btn-collapse:hover { background-color: #999; color: #fff; }

/* --- COLLECTION GRID --- */
.collection-grid { display: flex; flex-wrap: wrap; justify-content: center; gap: 30px; margin-bottom: 60px; }
.collection-item { position: relative; overflow: hidden; height: 550px; cursor: pointer; flex: 0 0 calc(33.333% - 20px); max-width: 500px; border-radius: 4px; box-shadow: 0 10px 30px rgba(0,0,0,0.05); transition: transform 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94), box-shadow 0.6s ease; }
.collection-item:hover { transform: translateY(-10px); box-shadow: 0 20px 40px rgba(0,0,0,0.15); z-index: 2; }
.image-zoom-wrapper { width: 100%; height: 100%; overflow: hidden; }
.collection-img { width: 100%; height: 100%; object-fit: cover; transition: transform 1.2s cubic-bezier(0.19, 1, 0.22, 1); }
.collection-item:hover .collection-img { transform: scale(1.1); }
.collection-overlay { position: absolute; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0, 0, 0, 0.4); opacity: 0; transition: opacity 0.5s ease; display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; }
.collection-icon { font-size: 2rem; color: #fff; transform: translateY(20px); transition: transform 0.5s ease 0.1s, opacity 0.5s ease 0.1s; opacity: 0; margin-bottom: 10px; }
.collection-text { color: #fff; font-family: 'Playfair Display', serif; font-size: 2rem; transform: translateY(20px); transition: transform 0.5s ease 0.2s, opacity 0.5s ease 0.2s; opacity: 0; }
.collection-sub { margin-top: 10px; font-family: 'Inter', sans-serif; font-size: 12px; text-transform: uppercase; letter-spacing: 2px; color: #ddd; border-bottom: 1px solid #ddd; padding-bottom: 3px; transform: translateY(20px); transition: transform 0.5s ease 0.3s, opacity 0.5s ease 0.3s; opacity: 0; }
.collection-item:hover .collection-overlay { opacity: 1; }
.collection-item:hover .collection-icon, .collection-item:hover .collection-text, .collection-item:hover .collection-sub { transform: translateY(0); opacity: 1; }
@media (max-width: 992px) { .collection-item { flex: 0 0 calc(50% - 15px); } }
@media (max-width: 768px) { .collection-item { flex: 0 0 100%; height: 400px; } }

/* --- HERO & GENERAL --- */
.hero-slideshow-section { position: relative; width: 100%; height: 100vh; overflow: hidden; background-color: #000; font-family: 'Inter', sans-serif; }
.slides-overlay-gradient { position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: radial-gradient(circle, rgba(255,255,255,0.2) 0%, rgba(255,255,255,0) 70%), linear-gradient(to bottom, rgba(255,255,255,0.5) 0%, rgba(255,255,255,0) 30%); z-index: 5; pointer-events: none; }
.slide-item { position: absolute; top: 0; left: 0; width: 100%; height: 100%; opacity: 0; transition: opacity 2s ease-in-out; z-index: 1; }
.slide-item.active { opacity: 1; z-index: 2; }
.slide-image-element { width: 100%; height: 100%; object-fit: cover; transform: scale(1.1); transition: transform 8s linear; }
.slide-item.active .slide-image-element { transform: scale(1); }
.hero-content-container { position: absolute; top: 0; left: 0; right: 0; bottom: 0; z-index: 10; padding-top: 85px; }
.content-box { max-width: 800px; animation: fadeInUp 1.5s ease forwards; }
.category-tag { display: block; text-transform: uppercase; letter-spacing: 3px; font-size: 13px; font-weight: 600; margin-bottom: 20px; color: #222; }
.art-title { font-family: 'Playfair Display', serif; font-size: clamp(2.5rem, 8vw, 4.5rem); font-weight: 900; line-height: 1.2; margin-bottom: 25px; color: #000; }
.art-description { font-size: 18px; line-height: 1.8; color: #333; margin-bottom: 40px; font-weight: 400; max-width: 600px; }
.btn-explore { padding: 15px 45px; font-weight: 600; text-transform: uppercase; letter-spacing: 2px; border-radius: 0; font-size: 14px; transition: all 0.3s ease; }
.btn-explore:hover { background-color: #333; transform: translateY(-3px); }
.hero-footer { position: absolute; bottom: 50px; left: 0; right: 0; z-index: 20; }
.slide-indicators { display: flex; gap: 15px; }
.slide-indicators span { width: 50px; height: 2px; background: rgba(0,0,0,0.15); cursor: pointer; transition: all 0.4s cubic-bezier(0.165, 0.84, 0.44, 1); }
.slide-indicators span.active { background: #000; width: 80px; }
@keyframes fadeInUp { from { opacity: 0; transform: translateY(40px); } to { opacity: 1; transform: translateY(0); } }
.main-content-wrapper { position: relative; z-index: 10; background-color: #fdfdfd; padding-top: 100px; padding-bottom: 100px; font-family: 'Inter', sans-serif; color: #333; }
.section-header { text-align: center; margin-bottom: 70px; }
.section-label { font-family: 'Inter', sans-serif; text-transform: uppercase; letter-spacing: 4px; font-size: 11px; color: #888; margin-bottom: 10px; display: block; }
.section-title { font-family: 'Playfair Display', serif; font-size: 2.8rem; color: #1a1a1a; font-style: italic; }
.article-row { margin-bottom: 100px; align-items: center; }
.article-text-col { padding: 40px; }
.curator-note { border-left: 1px solid rgba(0,0,0,0.15); padding-left: 30px; margin-left: 10px; }
.article-meta { font-family: 'Inter', sans-serif; font-size: 12px; color: #999; margin-bottom: 15px; text-transform: uppercase; letter-spacing: 1px; }
.article-title { font-family: 'Playfair Display', serif; font-size: 2.2rem; margin-bottom: 20px; color: #222; }
.article-desc { font-family: 'Inter', sans-serif; font-size: 16px; line-height: 1.8; color: #555; margin-bottom: 30px; font-weight: 300; }
.read-more-btn { background: none; border: none; padding: 0; font-family: 'Inter', sans-serif; font-size: 14px; font-weight: 600; color: #222; border-bottom: 1px solid #222; cursor: pointer; transition: opacity 0.3s; }
.read-more-btn:hover { opacity: 0.6; }
.article-image-wrapper { position: relative; overflow: hidden; width: 100%; height: 500px; box-shadow: 0 15px 30px rgba(0,0,0,0.05); cursor: pointer; }
.article-img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.6s ease; }
.article-image-wrapper:hover .article-img { transform: scale(1.03); }
/* --- POSTER SECTION --- */
.poster-section {
  position: relative;
  width: 100%;       /* Chiếm hết chiều ngang */
  height: auto;      /* <--- QUAN TRỌNG: Chiều cao bằng 70% màn hình */
  overflow: hidden;
  margin-bottom: 120px;
  display: block;
  font-family: 'Playfair Display', serif;
}

.poster-bg {
  position: relative;
  width: 100%;
  height: auto;
  display: block;
  object-fit: contain;
  z-index: 1;
}

/* SỬA 1: GRADIENT MẠNH HƠN VỀ BÊN PHẢI
   Để chữ đen nổi bật, anh cho bên phải trắng đục (0.95),
   bên trái trong suốt hoàn toàn để thấy tranh.
*/
.poster-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(to right,
  rgba(255,255,255,0) 0%,
  rgba(255,255,255,0) 40%,
  rgba(255,255,255,0.1) 70%,
  rgba(255,255,255,0.1) 100%);
  z-index: 2;
  pointer-events: none;
}

.poster-container-inner {
  position: absolute;
  top: 0; left: 0;
  width: 100%; height: 100%;
  z-index: 4;

  /* CẤU HÌNH FLEXBOX QUAN TRỌNG */
  display: flex;
  align-items: center;       /* Căn giữa theo chiều dọc */
  justify-content: flex-end; /* Đẩy toàn bộ nội dung sang PHẢI */

  /* Nếu thẻ này có class 'container' của Bootstrap thì cần reset padding để tính toán chính xác */
  padding-right: 0 !important;
  padding-left: 0 !important;
  max-width: 100%; /* Đảm bảo nó rộng full màn hình để tính lề cho chuẩn */
}

/* SỬA 2: ĐẨY KHỐI CHỮ SANG PHẢI & THU GỌN LẠI
   - width: 45% -> Chỉ chiếm chưa đến một nửa màn hình bên phải.
   - margin-left: auto -> Đẩy sát lề phải.
   - padding-right: 5% -> Cách lề phải một chút cho thoáng.
*/
.poster-content {
  margin-left: auto;
  margin-right: 2%; /* Cách mép phải màn hình 2% */
  width: 45%;      /* Thu gọn lại để lộ tranh bên trái */
  max-width: 650px;
  text-align: right; /* Canh lề phải cho văn bản */
  padding: 20px;
}

/* Typography */
.poster-tag {
  font-family: 'Inter', sans-serif;
  text-transform: uppercase;
  letter-spacing: 3px;
  font-size: 13px;
  color: #444; /* Đậm hơn chút */
  margin-bottom: 10px;
  display: block;
  font-weight: 700; /* Tag đậm hơn */
}

/* SỬA 3: TIÊU ĐỀ TO & ĐẬM */
.poster-title {
  font-family: 'Playfair Display', serif;
  font-size: 4rem; /* Tăng từ 3.5 lên 4rem */
  font-weight: 800; /* Rất đậm */
  font-style: italic;
  color: #0d1b2a; /* Màu xanh đen đậm thay vì đen tuyền cho sang */
  line-height: 1.1;
  margin-bottom: 20px;
  text-shadow: 2px 2px 0px rgba(255,255,255,0.5); /* Viền sáng nhẹ để tách nền */
}

.gold-divider {
  width: 100px; /* Dài hơn chút */
  height: 4px;
  background-color: #d4af37;
  margin-bottom: 30px;
  margin-left: auto; /* Đẩy thanh gạch chân sang phải theo text */
}

/* SỬA 4: NỘI DUNG TO, ĐẬM, NGHIÊNG */
.poster-text {
  font-family: 'Playfair Display', serif; /* Đổi font sang có chân cho nghệ thuật */
  font-size: 20px;  /* To lên (cũ là 16px) */
  font-weight: 600; /* Đậm (semi-bold) */
  font-style: italic; /* Nghiêng nhẹ đúng ý em */
  color: #1a1a1a;   /* Đen đậm rõ ràng */
  line-height: 1.6;
  white-space: pre-line;
  margin-bottom: 40px;
  text-shadow: 1px 1px 0px rgba(255,255,255,0.1); /* Bóng trắng giúp đọc rõ trên mọi nền */
}

/* Footer Info */
.poster-footer-info {
  border-top: 2px solid rgba(0,0,0,0.1); /* Viền đậm hơn */
  padding-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-end; /* Canh phải */
}

.info-item {
  font-family: 'Inter', sans-serif;
  font-size: 15px; /* To hơn chút */
  color: #333;
}

.info-label {
  font-weight: 800; /* Label đậm */
  text-transform: uppercase;
  margin-right: 10px;
  color: #000;
}

/* RESPONSIVE */
@media (max-width: 992px) {
  .poster-content {
    width: 60%;
  }
  .poster-title { font-size: 3rem; }
  .poster-text { font-size: 18px; }
}

@media (max-width: 768px) {
  .poster-overlay {
    /* Trên điện thoại thì phủ trắng mờ toàn bộ để đọc được chữ */
    background: rgba(255,255,255,0.85);
  }
  .poster-content {
    width: 100%;
    margin-right: 0;
    text-align: center; /* Mobile thì về giữa cho dễ đọc */
  }
  .gold-divider { margin: 20px auto; }
  .poster-footer-info { align-items: center; }
}
.events-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 15px; }
.event-item { position: relative; height: 400px; overflow: hidden; cursor: pointer; }
.event-img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.6s ease; }
.event-overlay { position: absolute; bottom: 0; left: 0; right: 0; padding: 20px; background: linear-gradient(to top, rgba(0,0,0,0.8), transparent); color: #fff; transform: translateY(100%); transition: transform 0.4s ease; }
.event-title { font-family: 'Playfair Display', serif; font-size: 1.2rem; margin: 0; }
.event-date { font-size: 12px; opacity: 0.8; font-family: 'Inter', sans-serif; margin-bottom: 5px; display: block; }
.event-item:hover .event-img { transform: scale(1.1); }
.event-item:hover .event-overlay { transform: translateY(0); }
.reveal-element { opacity: 0; transition: all 1s cubic-bezier(0.25, 0.46, 0.45, 0.94); }
.reveal-up { transform: translateY(50px); }
.reveal-element.active { opacity: 1; transform: translateY(0); }
@media (max-width: 992px) { .events-grid { grid-template-columns: repeat(2, 1fr); } .poster-title { font-size: 2.5rem; } }
@media (max-width: 768px) { .art-title { font-size: 2.5rem; } .events-grid { grid-template-columns: 1fr; } .article-row { flex-direction: column !important; } .article-text-col, .article-image-col { width: 100%; padding: 20px 10px; } .article-image-col { order: -1; } .poster-content { margin-right: 5%; margin-left: 5%; text-align: center; background: rgba(255,255,255,0.8); padding: 30px; } }
</style>