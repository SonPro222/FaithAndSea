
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
              <button class="btn btn-explore" @click="goToArtworkDetail(slide.id)">
                Khám phá tác phẩm
              </button>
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
        <div
            v-for="item in titleList"
            :key="item.id=1"
            class="section-header reveal-element reveal-up"
        >
          <span class="section-label">{{ item.subTitle }}</span>
          <h2 class="section-title">{{ item.mainTitle }}</h2>
        </div>
        <div v-if="titleList.length === 0" class="text-center">
          <p>Đang tải dữ liệu...</p>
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

        <div v-if="homepageTitle2List.length > 0">
          <div
              v-for="(item, index) in homepageTitle2List"
              :key="'t2-'+index"
              class="section-header reveal-element reveal-up"
              style="margin-top: 50px;"
          >
            <span class="section-label">{{ item.subTitle }}</span>
            <h2 class="section-title">{{ item.mainTitle }}</h2>
          </div>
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
                <button v-if="!article.isSpecial"
                        class="read-more-btn"
                        @click="handlePostClick(article.id)">
                  Đọc chi tiết & Bình luận
                </button>
              </div>
            </div>
            <div class="col-md-7 article-image-col">
              <div class="article-image-wrapper"
                   :class="{ 'artist-image-special': article.isSpecial }"
                   @click="handlePostClick(article.id)">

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

      <section v-if="poster" class="poster-section reveal-element reveal-up">
        <div class="container poster-container">
          <div class="row g-0 poster-row">
            <div class="col-lg-6 col-md-12 poster-col-image">
              <div class="poster-image-wrapper">
                <img :src="poster.imageUrl" class="poster-img" :alt="poster.mainTitle" loading="lazy">
              </div>
            </div>

            <div class="col-lg-6 col-md-12 poster-col-content">
              <div class="poster-content-inner" :style="{ color: poster.textColor || '#1a1a1a' }">

                <div class="poster-header">
                    <span class="poster-tag">
                      {{ poster.subtitle }}
                      <span v-if="poster.artistname"> • {{ poster.artistname }}</span>
                    </span>

                  <h2 class="poster-title">
                    {{ poster.mainTitle }}
                  </h2>

                  <div class="gold-divider"></div>
                </div>

                <div class="poster-body">
                  <p class="poster-text">
                    {{ poster.content }}
                  </p>
                </div>

                <div class="poster-footer-info">
                  <div class="info-item" v-if="poster.location">
                    <span class="info-label">Địa điểm:</span>
                    <span class="info-value">{{ poster.location }}</span>
                  </div>
                  <div class="info-item" v-if="poster.eventTime">
                    <span class="info-label">Thời gian:</span>
                    <span class="info-value">{{ poster.eventTime }}</span>
                  </div>
                </div>

              </div>
            </div>
          </div>
        </div>
      </section>
      <div class="container" style="padding-bottom: 50px;">
        <div class="section-header reveal-element reveal-up">
          <span class="section-label">Tác phẩm tiêu biểu</span>
          <h2 class="section-title">Thư Viện & Tác Phẩm</h2>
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
const featuredArtworks = ref([]);
const posts = ref([]);
const loading = ref(false);
const activeIndex = ref(0);

// --- CẤU HÌNH HIỂN THỊ (PAGINATION) ---
const visibleCollectionCount = ref(6);
const visiblePostCount = ref(5);
const visibleArtworkCount = ref(8);

const titleList = ref([]);
const homepageTitle2List = ref([]);
let observer = null;

const poster = ref(null);

const fetchData = async () => {
  try {
    const response = await axios.get('/api/content/homepage-title-1');
    const resTitle2 = await axios.get('/api/content/homepage-title-2');
    const resPoster = await axios.get('/api/content/poster');
    homepageTitle2List.value = resTitle2.data;
    console.log("Title 2 data:", homepageTitle2List.value);
    // Gán dữ liệu vào biến
    titleList.value = response.data;
    if (resPoster.data && resPoster.data.length > 0) {
      poster.value = resPoster.data[0];
      console.log("Poster data:", poster.value);
    }
    console.log("Dữ liệu Title 1 đã lấy:", titleList.value);
  } catch (error) {
    console.error("Lỗi khi gọi API Title 1:", error);
  }
};

const fetchAllData = async () => {
  loading.value = true;
  try {
    const [resArt, resCol, resPost,resFeatured] = await Promise.all([
      axios.get('/api/artworks/by-year'),
      axios.get('/api/collections'),
      axios.get('/api/posts'),
      axios.get('/api/artworks/featured')
    ]);

    artworks.value = resArt.data;
    collections.value = resCol.data;
    const rawPosts = resPost.data;
    // Sắp xếp bài viết mới nhất lên đầu
    posts.value = rawPosts;
    featuredArtworks.value = resFeatured.data;

  } catch (err) {
    console.error("Lỗi kết nối Backend:", err);
  } finally {
    loading.value = false;
    refreshObserver();
  }
};

// --- COMPUTED PROPERTIES ---
// --- COMPUTED PROPERTIES ---
const slides = computed(() => {
  // ƯU TIÊN: Nếu có tác phẩm được set heroDisplayOrder > 0 thì hiển thị chúng
  if (featuredArtworks.value && featuredArtworks.value.length > 0) {
    return featuredArtworks.value.map(art => ({
      id: art.id,
      url: art.image_url || art.imageUrl, // Map đúng trường ảnh từ DTO
      title: art.title,
      description: art.description,
      category: 'Tác phẩm tiêu biểu'
    }));
  }

  // DỰ PHÒNG: Nếu chưa set tác phẩm nào (list rỗng), lấy 5 tác phẩm mới nhất mặc định
  return artworks.value.slice(0, 5).map(art => ({
    id: art.id,
    url: art.image_url || art.imageUrl,
    title: art.title,
    description: art.description,
    category: 'Mới cập nhật'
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
// --- SỬA ĐOẠN NÀY ---
const displayArticles = computed(() => {
  const mapped = posts.value.map(post => {
    // 1. Kiểm tra xem có phải bài viết đặc biệt (ID = 1) không
    const isSpecialPost = post.id === 1;

    // 2. Xử lý nội dung: Xóa thẻ HTML để lấy văn bản thuần (tránh vỡ giao diện)
    const rawContent = post.content ? post.content.replace(/<[^>]*>?/gm, '') : '';

    return {
      id: post.id,
      title: post.title,
      meta: `Nghệ thuật • ${new Date(post.createdAt).toLocaleDateString('vi-VN')}`,

      // LOGIC MỚI TẠI ĐÂY:
      // Nếu là ID=1 -> Lấy hết nội dung (rawContent)
      // Nếu là bài khác -> Cắt 160 ký tự và thêm dấu ...
      desc: isSpecialPost ? rawContent : (rawContent.substring(0, 160) + (rawContent.length > 160 ? '...' : '')),

      url: post.imageUrl || 'https://via.placeholder.com/600x400',

      // Thêm cờ này để lát nữa dùng ẩn nút bên HTML
      isSpecial: isSpecialPost
    };
  });

  return mapped.slice(0, visiblePostCount.value);
});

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
const totalPostsCount = computed(() => posts.value.length);
onMounted(async () => {
  fetchData();
  await fetchAllData();
  startRotation();
});

onUnmounted(() => {

  clearInterval(slideInterval);
  if (observer) observer.disconnect();
});
</script>

<style scoped>
/* CÁC STYLE CŨ GIỮ NGUYÊN */
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,500;0,600;0,700;1,400;1,500&family=Inter:wght@300;400;500;600;700;800&display=swap');

/* --- BUTTON STYLES --- */
.load-more-container {
  margin-top: 20px;
  margin-bottom: 50px;
}

/* Style chung cho các nút điều khiển (Xem thêm / Thu gọn) */
.btn-control {
  background-color: transparent;

  /* Chữ đen, Viền đen mảnh */
  color: #1a1a1a;
  border: 1px solid #1a1a1a;

  padding: 12px 40px;
  font-family: 'Inter', sans-serif;
  text-transform: uppercase;
  font-size: 13px;

  /* Giãn chữ rộng tạo cảm giác thanh thoát */
  letter-spacing: 3px;

  cursor: pointer;
  transition: all 0.4s ease;

  /* Bo tròn 30px giống nút Hero */
  border-radius: 30px;
  font-weight: 500;

  /* Căn chỉnh icon mũi tên */
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

/* Hiệu ứng Hover: Đảo màu (Nền đen - Chữ trắng) & Bay lên nhẹ */
.btn-control:hover {
  background-color: #1a1a1a;
  color: #fff;
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(0,0,0,0.15);
  letter-spacing: 4px; /* Hiệu ứng giãn chữ khi hover */
}

/* Nút Thu gọn: Làm màu nhạt hơn một chút để phân cấp ưu tiên */
.btn-collapse {
  border-color: #666;
  color: #666;
}

.btn-collapse:hover {
  background-color: #666;
  color: #fff;
  border-color: #666;
}


/* --- COLLECTION GRID --- */
.collection-grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 30px;
  margin-bottom: 60px;
}

.collection-item {
  position: relative;
  overflow: hidden;
  height: 550px;
  cursor: pointer;
  flex: 0 0 calc(33.333% - 20px);
  max-width: 500px;

  /* --- CẬP NHẬT GIAO DIỆN MỚI --- */
  background-color: #f5f5f5; /* 1. Nền xám nhẹ phía sau */
  border-radius: 8px;        /* 2. Bo góc nhẹ 8px */

  /* 3. Đổ bóng 30px (giống bài viết và tác phẩm) */
  box-shadow: 0 30px 60px rgba(0,0,0,0.4);
  /* ------------------------------ */

  transition: transform 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94), box-shadow 0.6s ease;
}
.collection-item:hover {
  transform: translateY(-10px); /* Bay lên khi hover */
  z-index: 2;

  /* Bóng đậm hơn khi hover */
  box-shadow: 0 40px 80px rgba(0,0,0,0.2);
}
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

.art-title {
  font-family: 'Playfair Display', serif;
  font-size: clamp(3rem, 8vw, 5rem); /* Tăng kích thước một chút cho ấn tượng */
  font-weight: 700; /* Giảm độ dày để thanh thoát hơn */
  font-style: italic; /* Chữ nghiêng nghệ thuật */
  line-height: 1.2;
  margin-bottom: 20px;
  color: #dcdcdc;

  text-shadow: 0 4px 15px rgba(0,0,0,0.8); /* Đổ bóng giúp chữ nổi bật trên nền ảnh */
  letter-spacing: -1px;
}

/* 2. Mô tả: Giới hạn dòng (Line Clamp) */
.art-description {
  font-size: 18px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 4); /* Màu trắng mờ nhẹ */
  margin-bottom: 40px;
  font-weight: 300;
  max-width: 700px;

  /* Logic giới hạn dòng */
  display: -webkit-box;
  -webkit-line-clamp: 3; /* Chỉ hiển thị tối đa 3 dòng */
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  text-shadow: 0 2px 5px rgba(0,0,0,0.5);
}

/* 3. Nút bấm: Thanh mảnh, trong suốt */
.btn-explore {
  background-color: transparent; /* Nền trong suốt */
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.6); /* Viền mỏng, mờ */
  padding: 12px 40px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 3px; /* Khoảng cách chữ rộng tạo cảm giác thanh mảnh */
  border-radius: 30px; /* Bo tròn nhẹ nhàng (hoặc để 0 nếu thích vuông vức) */
  font-size: 13px;
  transition: all 0.4s ease;
  position: relative;
  overflow: hidden;
}

.btn-explore:hover {
  background-color: #fff; /* Hover chuyển nền trắng */
  color: #555; /* Chữ chuyển đen */
  border-color: #fff;
  transform: translateY(-3px);
  box-shadow: 0 5px 20px rgba(255, 255, 255, 0.4); /* Hiệu ứng phát sáng nhẹ */
  letter-spacing: 4px; /* Giãn chữ ra một chút khi hover */
}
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
.article-desc { font-family: 'Inter', sans-serif;
  font-size: 16px; line-height: 1.8;
  color: #555; margin-bottom: 30px;
  font-weight: 300;
  white-space: pre-line; /* Giữ các dấu xuống dòng nếu có */
  text-align: justify;   /* Căn đều 2 bên cho đẹp văn bản dài */
}
.read-more-btn { background: none; border: none; padding: 0; font-family: 'Inter', sans-serif; font-size: 14px; font-weight: 600; color: #222; border-bottom: 1px solid #222; cursor: pointer; transition: opacity 0.3s; }
.read-more-btn:hover { opacity: 0.6; }
.article-image-wrapper { position: relative;
  overflow: hidden;
  width: 100%;
  height: 500px;
  background-color: #f5f5f5; /* 1. Nền xám nhẹ phía sau */
  box-shadow: 0 30px 60px rgba(0,0,0,0.2); /* 2. Đổ bóng 30px nhẹ nhàng */
  border-radius: 8px; /* Bo góc nhẹ cho mềm mại (tùy chọn) */
  /* -------------------- */

  cursor: pointer;
  transition: all 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}
.article-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}
.article-image-wrapper:hover {
  transform: translateY(-10px); /* Bay lên nhẹ khi hover */
  box-shadow: 0 40px 80px rgba(0,0,0,0.6); /* Bóng đậm hơn khi hover */
}
.article-image-wrapper:hover .article-img {
  transform: scale(1.05); /* Zoom ảnh nhẹ khi hover */
}


.events-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 15px; }
.event-item {
  position: relative;
  height: 400px;
  overflow: hidden;
  cursor: pointer;
  border-radius: 6px; /* Bo góc nhẹ */

  /* --- [NOTE] CHỈNH SỬA ĐỘ PHỦ BÓNG TÁC PHẨM TẠI ĐÂY --- */
  /* Cú pháp: box-shadow: [offset-x] [offset-y] [blur-radius] [spread-radius] [color]; */
  /* Hiện tại: Đổ bóng xuống dưới 30px, độ nhòe 50px, màu đen mờ 10% */
  box-shadow: 0 50px 80px rgba(0,0,0,0.6);
  /* ---------------------------------------------------- */

  transition: all 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94); /* Thêm transition cho item */
}

/* Hiệu ứng khi hover vào tác phẩm */
.event-item:hover {
  transform: translateY(-10px); /* Bay lên nhẹ */

  /* --- [NOTE] CHỈNH SỬA BÓNG KHI HOVER TẠI ĐÂY --- */
  /* Bóng đậm hơn và lan rộng hơn khi di chuột vào */
  box-shadow: 0 40px 70px rgba(0,0,0,0.2);
  /* --------------------------------------------- */
}

.event-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.event-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20px;
  background: linear-gradient(to top, rgba(0,0,0,0.8), transparent);
  color: #fff;
  transform: translateY(100%);
  transition: transform 0.4s ease;
}

.event-title {
  font-family: 'Playfair Display', serif;
  font-size: 1.2rem;
  margin: 0;
}

.event-date {
  font-size: 12px;
  opacity: 0.8;
  font-family: 'Inter', sans-serif;
  margin-bottom: 5px;
  display: block;
}

.event-item:hover .event-img {
  transform: scale(1.1);
}

.event-item:hover .event-overlay {
  transform: translateY(0);
}
.reveal-element { opacity: 0; transition: all 1s cubic-bezier(0.25, 0.46, 0.45, 0.94); }
.reveal-up { transform: translateY(50px); }
.reveal-element.active { opacity: 1; transform: translateY(0); }
@media (max-width: 992px) { .events-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 768px) { .events-grid { grid-template-columns: 1fr; } .article-row { flex-direction: column !important; } .article-text-col, .article-image-col { width: 100%; padding: 20px 10px; } .article-image-col { order: -1; } }


/* --- CSS RIÊNG CHO HÌNH HỌA SĨ (ID=1) --- */
.artist-image-special {
  /* Tăng chiều cao lên (Mặc định là 500px) */
  height: 800px !important;
}

/* Trên điện thoại thì cho nó ngắn lại chút kẻo dài quá */
@media (max-width: 768px) {
  .artist-image-special {
    height: 500px !important;
  }
}

/* ------------------------------------------------------------------ */
/* 👇👇👇 CSS MỚI CHO PHẦN POSTER "TUYÊN NGÔN" (Bố cục 2 cột) 👇👇👇 */
/* ------------------------------------------------------------------ */

.poster-section {
  margin-bottom: 120px;
  display: block;
  font-family: 'Playfair Display', serif; /* Sử dụng font có chân sang trọng */
}

/* Container chính của poster, tạo bóng đổ và bo góc nhẹ */
.poster-container {
  background-color: #fff;
  box-shadow: 0 20px 40px rgba(0,0,0,0.08); /* Bóng đổ nhẹ nhàng */
  overflow: hidden; /* Đảm bảo nội dung không tràn ra ngoài */
  border-radius: 4px; /* Bo góc thật nhẹ */
}

/* Sử dụng Flexbox và g-0 (no gutters) của Bootstrap */
.poster-row {
  display: flex;
  align-items: stretch; /* Kéo giãn 2 cột bằng chiều cao nhau */
}

/* --- CỘT HÌNH ẢNH (BÊN TRÁI) --- */
.poster-col-image {
  /* Trên màn hình lớn chiếm 50%, màn hình nhỏ chiếm 100% */
  flex: 0 0 auto;
  width: 50%;
  min-height: 300px; /* Chiều cao tối thiểu để đảm bảo độ lớn */
}

.poster-image-wrapper {
  width: 100%;
  height: 100%;
}

.poster-img {
  width: 100%;
  height: 100%;
  object-fit: cover; /* Quan trọng: Lấp đầy khung hình mà không bị méo */
  display: block;
}

/* --- CỘT NỘI DUNG (BÊN PHẢI) --- */
.poster-col-content {
  /* Trên màn hình lớn chiếm 50%, màn hình nhỏ chiếm 100% */
  flex: 0 0 auto;
  width: 50%;
  display: flex;
  align-items: center; /* Căn giữa nội dung theo chiều dọc */
  background-color: #fff; /* Nền trắng cho phần nội dung */
}

.poster-content-inner {
  padding: 60px; /* Khoảng cách đệm bên trong */
  width: 100%;
}

/* --- TYPOGRAPHY (KIỂU CHỮ "TUYÊN NGÔN") --- */

.poster-header {
  margin-bottom: 40px;
}

/* Tag nhỏ phía trên tiêu đề */
.poster-tag {
  font-family: 'Inter', sans-serif;
  text-transform: uppercase;
  letter-spacing: 2px;
  font-size: 13px;
  color: #555; /* Màu xám đậm */
  margin-bottom: 15px;
  display: block;
  font-weight: 600;
}

/* Tiêu đề chính: Rất lớn, đậm, in nghiêng */
.poster-title {
  font-family: 'Playfair Display', serif;
  /* Dùng clamp để chữ co giãn linh hoạt theo màn hình */
  font-size: clamp(2.5rem, 4vw, 3.5rem);
  font-weight: 800; /* Siêu đậm */
  font-style: italic; /* In nghiêng */
  color: #1a1a1a; /* Đen gần như tuyền */
  line-height: 1.1;
  margin-bottom: 25px;
}

/* Đường gạch chân vàng sang trọng */
.gold-divider {
  width: 80px;
  height: 4px;
  background-color: #d4af37; /* Màu vàng nghệ thuật */
  margin-top: 20px;
}

/* Nội dung chi tiết: Căn đều 2 bên, in nghiêng nhẹ */
.poster-body {
  margin-bottom: 50px;
}

.poster-text {
  font-family: 'Playfair Display', serif;
  font-size: 18px;
  font-weight: 500;
  font-style: italic; /* In nghiêng nhẹ nhàng */
  color: #333; /* Màu đen dịu hơn tiêu đề chút */
  line-height: 1.8; /* Giãn dòng rộng cho dễ đọc */

  /* Xử lý dàn trang văn bản */
  white-space: pre-line; /* Tôn trọng các dấu xuống dòng từ dữ liệu */
  text-align: justify; /* Căn đều 2 bên lề */
  word-break: normal;
}

/* Footer thông tin */
.poster-footer-info {
  border-top: 1px solid #eee; /* Viền mỏng ngăn cách */
  padding-top: 25px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.info-item {
  font-family: 'Inter', sans-serif;
  font-size: 14px;
  color: #555;
  display: flex;
  align-items: center;
}

.info-label {
  font-weight: 700; /* Label đậm */
  text-transform: uppercase;
  margin-right: 10px;
  color: #1a1a1a;
  letter-spacing: 1px;
  min-width: 80px; /* Đảm bảo các nhãn thẳng hàng */
}

/* --- RESPONSIVE CHO POSTER --- */
@media (max-width: 992px) {
  /* Trên màn hình trung bình và nhỏ */
  .poster-col-image,
  .poster-col-content {
    width: 100%; /* Chiếm hết chiều ngang, xếp chồng lên nhau */
  }

  .poster-col-image {
    min-height: 300px; /* Giảm chiều cao tối thiểu của ảnh */
  }

  .poster-content-inner {
    padding: 40px; /* Giảm padding cho gọn */
  }

  .poster-title {
    font-size: 2.5rem; /* Giảm kích thước tiêu đề */
  }
}

@media (max-width: 768px) {
  /* Trên điện thoại */
  .poster-content-inner {
    padding: 30px 20px; /* Padding nhỏ hơn nữa */
  }

  .poster-text {
    text-align: left; /* Trên mobile căn trái cho dễ đọc hơn căn đều */
    font-size: 16px;
  }

  .poster-footer-info {
    align-items: flex-start; /* Căn trái thông tin footer */
  }
}
/* 👆👆👆 HẾT PHẦN CSS MỚI CHO POSTER 👆👆👆 */

</style>