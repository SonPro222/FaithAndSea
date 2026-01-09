<template>
  <div class="art-gallery-page">
    <!-- 1. HERO SECTION (Giữ nguyên phần em đã fit cứng) -->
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
              <button class="btn btn-dark btn-explore">Khám phá tác phẩm</button>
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

    <!-- 2. MAIN CONTENT WRAPPER -->
    <div class="main-content-wrapper">
      <div class="container">

        <!-- A. BỘ SƯU TẬP (COLLECTION - ĐƯA LÊN ĐẦU) -->
        <div class="section-header reveal-element reveal-up">
          <span class="section-label">Độc bản</span>
          <h2 class="section-title">Bộ Sưu Tập Đương Đại</h2>
        </div>

        <div class="collection-grid">
          <div v-for="(item, idx) in collectionItems"
               :key="'col-'+idx"
               class="collection-item reveal-element reveal-up"
               :style="{ transitionDelay: (idx * 0.2) + 's' }"
               @click="handleItemClick(item)">
            <img :src="item.url" class="collection-img" :alt="item.title">
            <div class="collection-overlay">
              <span class="collection-text">{{ item.title }}</span>
            </div>
          </div>
        </div>

        <!-- B. BÀI VIẾT (ARTICLES - XEN KẼ ZIGZAG) -->
        <div class="section-header reveal-element reveal-up" style="margin-top: 150px;">
          <span class="section-label">Góc Nhìn Giám Tuyển</span>
          <h2 class="section-title">Câu Chuyện Nghệ Thuật</h2>
        </div>

        <!--
          Logic ZigZag:
          - Index Chẵn (0, 2...): Text Trái - Ảnh Phải (Mặc định)
          - Index Lẻ (1, 3...): Text Phải - Ảnh Trái (Thêm class flex-row-reverse)
        -->
        <div v-for="(article, index) in displayArticles"
             :key="'art-'+article.id"
             class="row article-row reveal-element reveal-up"
             :class="{ 'flex-row-reverse': index % 2 !== 0 }">

          <div class="col-md-5 article-text-col">
            <div class="curator-note">
              <div class="article-meta">{{ article.meta }}</div>
              <h3 class="article-title">{{ article.title }}</h3>
              <p class="article-desc">{{ article.desc }}</p>
              <button class="read-more-btn" @click="handleItemClick(article)">Đọc thêm</button>
            </div>
          </div>

          <div class="col-md-7 article-image-col">
            <div class="article-image-wrapper" @click="handleItemClick(article)">
              <img :src="article.url" class="article-img" :alt="article.title">
            </div>
          </div>
        </div>

      </div> <!-- End Container -->

      <!-- C. POSTER QUẢNG CÁO (FULL WIDTH) -->
      <section class="poster-section reveal-element reveal-up">
        <!-- Hình nền chuyển động chậm -->
        <img src="https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807616/76_vtiixb.jpg" class="poster-bg" alt="Exhibition Poster">

        <!-- Lớp phủ -->
        <div class="poster-overlay"></div>

        <!-- Nội dung chữ tĩnh bên phải -->
        <div class="container d-flex h-100 align-items-center w-100 poster-container-inner">
          <div class="poster-content">
            <span class="poster-tag">Triển lãm đặc biệt</span>
            <h2 class="poster-title">Sắc Màu Của<br>Miền Ký Ức</h2>
            <p class="poster-text">
              Một sự kiện không thể bỏ lỡ vào mùa xuân này. Nơi hội tụ hơn 50 nghệ sĩ hàng đầu với những góc nhìn táo bạo về thực tại và mộng tưởng.
            </p>
            <button class="btn btn-outline-dark rounded-0 px-4 py-2">Đặt vé ngay</button>
          </div>
        </div>
      </section>

      <!-- D. SỰ KIỆN NỔI BẬT (EVENTS) -->
      <div class="container" style="padding-bottom: 50px;">
        <div class="section-header reveal-element reveal-up">
          <span class="section-label">Tin tức & Sự kiện</span>
          <h2 class="section-title">Khoảnh Khắc Ấn Tượng</h2>
        </div>

        <div class="events-grid">
          <div v-for="(art, idx) in artworks.slice(0, 8)"
               :key="'art-'+art.id"
               class="event-item reveal-element reveal-up"
               :style="{ transitionDelay: (idx * 0.15) + 's' }"
               @click="handleItemClick(art)">

            <img :src="art.imageUrl || art.image_url" class="event-img" :alt="art.title">

            <div class="event-overlay">
              <span class="event-date">Tác phẩm #{{ idx + 1 }}</span>
              <h4 class="event-title">{{ art.title }}</h4>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
// HỨNG DATA BACKEND
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue';
import axios from 'axios';

const artworks = ref([]); // Data từ bảng artworks
const collections = ref([]); // Data từ bảng collections
const posts = ref([]); // Data từ bảng posts
const loading = ref(false);

// --- API FETCHING ---
const fetchArtworks = async () => {
  try {
    const res = await axios.get('/api/artworks');
    artworks.value = res.data;
  } catch (error) {
    console.error("Lỗi fetch artworks:", error);
  }
};

const fetchCollections = async () => {
  try {
    const res = await axios.get('/api/collections');
    collections.value = res.data;
  } catch (error) {
    console.error("Lỗi fetch collections:", error);
  }
};

const fetchPosts = async () => {
  try {
    const res = await axios.get('/api/posts');
    posts.value = res.data;
  } catch (error) {
    console.error("Lỗi fetch posts:", error);
  }
};

// --- MAPPING DATA CHO GIAO DIỆN ---

// 1. HERO SECTION: Lấy 3-5 tranh mới nhất từ bảng Artworks
const slides = computed(() => {
  return artworks.value.slice(0, 5).map(art => ({
    id: art.id,
    url: art.imageUrl || art.image_url || 'https://via.placeholder.com/1920x1080?text=Loi+Link+Anh',
    title: art.title,
    description: art.description,
    category: 'Tác phẩm mới' // Nhãn mặc định cho Hero
  }));
});

// 2. BỘ SƯU TẬP: Lấy từ bảng Collections
const collectionItems = computed(() => {
  return collections.value.map(item => ({
    id: item.id,
    title: item.title,
    url: item.thumbnailUrl || item.thumbnail_url || 'https://via.placeholder.com/400x300?text=No+Thumbnail'// Bảng collection dùng thumbnail_url
  }));
});

// 3. BÀI VIẾT: Lấy từ bảng Posts (ZigZag)
const displayArticles = computed(() => {
  return posts.value.map(post => ({
    id: post.id,
    title: post.title,
    meta: `Nghệ thuật • ${new Date(post.created_at).toLocaleDateString('vi-VN')}`,
    desc: post.content ? post.content.substring(0, 160) + '...' : '',
    url: post.thumbnailUrl || post.thumbnail_url || 'https://via.placeholder.com/600x400?text=No+Image',
  }));
});

// --- LOGIC SLIDESHOW & ANIMATION ---
const activeIndex = ref(0);
let slideInterval = null;

const startRotation = () => {
  if (slideInterval) clearInterval(slideInterval);
  slideInterval = setInterval(() => {
    if (slides.value.length > 0) {
      activeIndex.value = (activeIndex.value + 1) % slides.value.length;
    }
  }, 7000);
};

const handleItemClick = (item) => {
  console.log("Điều hướng tới ID:", item.id);
  // router.push({ name: 'ArtworkDetail', params: { id: item.id } });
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
  loading.value = true;
  // Đợi tất cả API trả về dữ liệu
  await Promise.all([fetchArtworks(), fetchCollections(), fetchPosts()]);
  loading.value = false;

  startRotation();
  nextTick(() => initScrollObserver());
});

onUnmounted(() => clearInterval(slideInterval));
// import { ref, onMounted, onUnmounted, nextTick,computed ,watch} from 'vue';
// import axios from 'axios';
// const collections = ref([]);
// const posts = ref([]);
// const loading = ref(false);
//
// const fetchCollections = async () => {
//   loading.value = true;
//   try {
//     const res = await axios.get('/api/collections');
//     console.log('collections:', res.data);
//     collections.value = res.data;
//   } finally {
//     loading.value = false;
//   }
// };
//
//
// const fetchPosts = async () => {
//   loading.value = true;
//   try {
//     const res = await axios.get('/api/posts');
//     console.log('posts:', res.data);
//     posts.value = res.data;
//   } finally {
//     loading.value = false;
//   }
// };
//
//
//
//
// // --- DATA: HERO SECTION ---
// const activeIndex = ref(0);
// const slides = ref([
//   {
//     url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807609/52_byhnah.jpg',
//     category: 'Trừu tượng • 2024',
//     title: 'Ánh Sáng Vô Hình',
//     description: 'Một hành trình khám phá sự tương phản giữa bóng tối và những tia sáng hy vọng trong tâm hồn con người.'
//   },
//   {
//     url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807618/85_eblxeh.jpg',
//     category: 'Cổ điển • 19th Century',
//     title: 'Sắc Thái Thời Gian',
//     description: 'Tái hiện lại vẻ đẹp tĩnh lặng của những khu vườn cổ điển dưới góc nhìn đương đại.'
//   },
//   {
//     url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807617/81_n0syd0.jpg',
//     category: 'Hiện đại • Minimalist',
//     title: 'Tối Giản Hóa',
//     description: 'Vẻ đẹp nằm ở những điều đơn giản nhất. Khi mọi thứ thừa thãi được loại bỏ, bản chất thực sự hiện ra.'
//   }
// ]);
//
// // --- DATA: COLLECTION ---
// const collectionItems = ref([
//   { title: 'The Solitude', url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807599/6_kdumuh.jpg' },
//   { title: 'Golden Era', url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807599/1_gyz8pd.jpg' },
//   { title: 'Abstract Mind', url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807598/5_x1pyqp.jpg' }
// ]);
//
// // --- DATA: ARTICLES ---
// const articles = ref([
//   {
//     title: "Bản Giao Hưởng Tĩnh Lặng",
//     meta: "Admin • 09/01/2026",
//     desc: "Trong bức tranh này, nghệ sĩ không chỉ vẽ nên hình khối mà còn vẽ nên sự im lặng. Những mảng màu loang lổ như ký ức vụn vỡ.",
//     url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807609/52_byhnah.jpg"
//   },
//   {
//     title: "Những Mảnh Ghép Thời Gian",
//     meta: "Curator John • 05/01/2026",
//     desc: "Tái hiện lại vẻ đẹp tĩnh lặng của những khu vườn cổ điển dưới góc nhìn đương đại, tạo ra sự giằng co thú vị giữa quá khứ và hiện tại.",
//     url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807618/85_eblxeh.jpg"
//   },
//   {
//     title: "Vẻ Đẹp Của Hư Vô",
//     meta: "Admin • 01/01/2026",
//     desc: "Một không gian mở, một chân trời không giới hạn. Bức tranh mời gọi người xem bước vào và tự điền vào những khoảng trống.",
//     url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807617/81_n0syd0.jpg"
//   },
//   {
//     title: "Sự Tĩnh Lặng Cuối Cùng",
//     meta: "Guest Artist • 28/12/2025",
//     desc: "Tác phẩm cuối cùng trong bộ sưu tập mùa đông, mang đến cảm giác bình yên lạ thường qua những nét vẽ tối giản nhưng đầy ám ảnh.",
//     url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807599/4_fse7xe.jpg"
//   }
// ]);
//
// // --- DATA: EVENTS ---
// const events = ref([
//   { title: "Khai mạc: Dòng chảy", date: "15 Jan", url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807606/45_mpgcie.jpg" },
//   { title: "Workshop: Màu nước", date: "18 Jan", url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807605/36_jyszta.jpg" },
//   { title: "Tọa đàm nghệ thuật", date: "22 Jan", url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807602/20_iaajux.jpg" },
//   { title: "Đấu giá từ thiện", date: "30 Jan", url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807600/10_tpobed.jpg" }
// ]);
//
// // --- LOGIC ---
// let slideInterval = null;
//
// const startRotation = () => {
//   slideInterval = setInterval(() => {
//     activeIndex.value = (activeIndex.value + 1) % slides.value.length;
//   }, 7000);
// };
//
// // Hàm xử lý khi click vào item (để em gắn router sau này)
// const handleItemClick = (item) => {
//   console.log("Navigating to:", item.title);
//   // Ví dụ: router.push({ name: 'Detail', params: { id: item.id } })
// };
//
// // Setup Intersection Observer cho hiệu ứng scroll
// const initScrollObserver = () => {
//   const observerOptions = {
//     root: null,
//     threshold: 0.15 // 15% phần tử hiện ra là kích hoạt
//   };
//
//   const observer = new IntersectionObserver((entries) => {
//     entries.forEach(entry => {
//       if (entry.isIntersecting) {
//         entry.target.classList.add('active');
//         // observer.unobserve(entry.target); // Bỏ comment nếu muốn chỉ animation 1 lần
//       }
//     });
//   }, observerOptions);
//
//   document.querySelectorAll('.reveal-element').forEach(el => observer.observe(el));
// };
//
// onMounted(() => {
//   startRotation();
//   fetchPosts();
//   fetchCollections();
//   // Dùng nextTick để đảm bảo DOM đã render xong mới gắn observer
//   nextTick(() => {
//     initScrollObserver();
//   });
// });
//
// onUnmounted(() => {
//   if (slideInterval) clearInterval(slideInterval);
// });
</script>

<style scoped>
/* Import Fonts */
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Inter:wght@300;400;500;600&display=swap');

/* --- HERO SECTION STYLES (Locked) --- */
.hero-slideshow-section {
  position: relative;
  width: 100%;
  height: 100vh;
  /* margin-top: -85px; Căn chỉnh tùy navbar của em */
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

/* --- MAIN CONTENT STYLES --- */
.main-content-wrapper {
  position: relative;
  z-index: 10;
  background-color: #fdfdfd;
  padding-top: 100px;
  padding-bottom: 100px;
  font-family: 'Inter', sans-serif;
  color: #333;
}

.section-header { text-align: center; margin-bottom: 70px; }
.section-label {
  font-family: 'Inter', sans-serif; text-transform: uppercase; letter-spacing: 4px;
  font-size: 11px; color: #888; margin-bottom: 10px; display: block;
}
.section-title {
  font-family: 'Playfair Display', serif; font-size: 2.8rem; color: #1a1a1a; font-style: italic;
}

/* COLLECTION */
.collection-grid {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; margin-bottom: 120px;
}
.collection-item {
  position: relative; overflow: hidden; height: 550px; cursor: pointer;
}
.collection-img {
  width: 100%; height: 100%; object-fit: cover;
  transition: transform 0.8s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}
.collection-overlay {
  position: absolute; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.2); opacity: 0; transition: opacity 0.4s ease;
  display: flex; align-items: center; justify-content: center;
}
.collection-text {
  color: #fff; font-family: 'Playfair Display', serif; font-size: 1.8rem;
  transform: translateY(20px); transition: transform 0.4s ease;
}
.collection-item:hover .collection-img { transform: scale(1.1); }
.collection-item:hover .collection-overlay { opacity: 1; }
.collection-item:hover .collection-text { transform: translateY(0); }

/* ARTICLES (ZigZag) */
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
  color: #222; border-bottom: 1px solid #222; cursor: pointer;
  transition: opacity 0.3s;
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
  font-size: 12px; opacity: 0.8; font-family: 'Inter', sans-serif;
  margin-bottom: 5px; display: block;
}
.event-item:hover .event-img { transform: scale(1.1); }
.event-item:hover .event-overlay { transform: translateY(0); }

/* ANIMATIONS */
.reveal-element { opacity: 0; transition: all 1s cubic-bezier(0.25, 0.46, 0.45, 0.94); }
.reveal-up { transform: translateY(50px); }
.reveal-element.active { opacity: 1; transform: translateY(0); }

/* RESPONSIVE */
@media (max-width: 992px) {
  .collection-grid, .events-grid { grid-template-columns: repeat(2, 1fr); }
  .poster-title { font-size: 2.5rem; }
}
@media (max-width: 768px) {
  .art-title { font-size: 2.5rem; }
  .collection-grid, .events-grid { grid-template-columns: 1fr; }
  /* Mobile: Luôn flex-column, ảnh lên trên */
  .article-row { flex-direction: column !important; }
  .article-text-col, .article-image-col { width: 100%; padding: 20px 10px; }
  .article-image-col { order: -1; }

  .poster-content {
    margin-right: 5%; margin-left: 5%; text-align: center;
    background: rgba(255,255,255,0.8); padding: 30px;
  }
}
</style>