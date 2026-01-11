<template>
  <div class="artworks-page " style="margin-top: 5rem";>
    <div class="page-header text-center">
      <span class="sub-title">Bộ Sưu Tập Chính</span>
      <h1 class="main-title">Tác Phẩm Đương Đại</h1>
      <div class="header-line"></div>
    </div>

    <div class="container">
      <div class="artwork-list">
        <div v-for="(art, index) in visibleArtworks"
             :key="art.id"
             class="row artwork-item reveal-element reveal-up"
             :class="{ 'flex-row-reverse': index % 2 !== 0 }">

          <div class="col-lg-7 col-md-12 artwork-image-col">
            <div class="image-wrapper shadow-elegant" @click="goToDetail(art.id)">
              <img :src="art.imageUrl" class="artwork-img" :alt="art.title">

              <div class="interaction-overlay">
                <div class="view-discovery">Khám phá tác phẩm</div>

                <div class="stats-group">
                  <div class="stat-item">
                    <i class="fas fa-heart"></i>
                    <span>{{ art.likeCount || 0 }}</span>
                  </div>
                  <div class="stat-item">
                    <i class="fas fa-eye"></i>
                    <span>{{ art.viewCount || 0 }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="col-lg-5 col-md-12 artwork-content-col d-flex align-items-center">
            <div class="content-inner" :class="index % 2 !== 0 ? 'text-end' : 'text-start'">
              <span class="art-category">{{ art.collectionTitle || 'Faith & Seas' }}</span>
              <h2 class="art-title">{{ art.title }}</h2>
              <div class="artist-name">Artist: {{ art.artistName || 'Nguyễn Văn Tùng' }}</div>

              <div class="description-box">
                <p class="art-desc" :class="{ 'expanded': expandedIds.includes(art.id) }">
                  {{ art.description }}
                </p>
                <button v-if="art.description?.length > 150"
                        @click="toggleReadMore(art.id)"
                        class="btn-read-more">
                  {{ expandedIds.includes(art.id) ? 'Thu gọn nội dung' : 'Đọc thêm cảm nhận...' }}
                </button>
              </div>

              <div class="mt-4">
                <div class="detail-link-wrapper">
                  <button class="btn-minimal-arrow" @click="goToDetail(art.id)">
                    <span class="text">Khám phá tác phẩm</span>
                    <span class="arrow-line"></span>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="visibleCount < allArtworks.length" class="load-more-container text-center mt-5">
        <button class="btn-load-more" @click="loadMore">
          Tải thêm tác phẩm <span class="ms-2">↓</span>
        </button>
      </div>
    </div>
  </div>
</template>
<script setup>
import { useRouter } from 'vue-router';
const router = useRouter();

const goToDetail = (id) => {
  // Điều hướng sang /details/1, /details/2...
  router.push({ name: 'Detail', params: { id: id } });
};
import { ref, computed, onMounted, nextTick } from 'vue';
import axios from 'axios';

const allArtworks = ref([]);
const visibleCount = ref(5);
const expandedIds = ref([]); // Mảng lưu các ID đang mở rộng bài viết

const fetchArtworks = async () => {
  try {
    const res = await axios.get('/api/artworks');
    allArtworks.value = res.data;
    nextTick(() => initScrollObserver());
  } catch (error) {
    console.error("Lỗi:", error);
  }
};

const visibleArtworks = computed(() => allArtworks.value.slice(0, visibleCount.value));

const loadMore = () => {
  visibleCount.value += 5;
  nextTick(() => initScrollObserver());
};

const toggleReadMore = (id) => {
  if (expandedIds.value.includes(id)) {
    expandedIds.value = expandedIds.value.filter(i => i !== id);
  } else {
    expandedIds.value.push(id);
  }
};

const initScrollObserver = () => {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) entry.target.classList.add('active');
    });
  }, { threshold: 0.1 });
  document.querySelectorAll('.reveal-element').forEach(el => observer.observe(el));
};

onMounted(fetchArtworks);
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,500;0,600;0,700;1,400&family=Inter:wght@300;400;500&display=swap');
/* WRAPPER CHO NÚT */
.detail-link-wrapper {
  margin-top: 30px;
}

.btn-minimal-arrow {
  background: none;
  border: none;
  padding: 0;
  display: inline-flex;
  align-items: center;
  cursor: pointer;
  position: relative;
  transition: all 0.4s ease;
}

/* PHẦN CHỮ */
.btn-minimal-arrow .text {
  font-family: 'Inter', sans-serif;
  font-size: 13px;
  text-transform: uppercase;
  letter-spacing: 2px;
  font-weight: 500;
  color: #111;
  margin-right: 15px;
  transition: all 0.4s ease;
}

/* ĐƯỜNG MŨI TÊN THANH MẢNH */
.btn-minimal-arrow .arrow-line {
  position: relative;
  width: 20px;
  height: 1px;
  background-color: #111;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

/* TẠO ĐẦU MŨI TÊN BẰNG PSEUDO-ELEMENT */
.btn-minimal-arrow .arrow-line::after {
  content: '';
  position: absolute;
  right: 0;
  top: -3px;
  width: 7px;
  height: 7px;
  border-right: 1px solid #111;
  border-top: 1px solid #111;
  transform: rotate(45deg);
  transition: all 0.4s ease;
}

/* HIỆU ỨNG HOVER MƯỢT MÀ */
.btn-minimal-arrow:hover .text {
  color: #888;
  letter-spacing: 3px; /* Giãn chữ nhẹ nhàng */
}

.btn-minimal-arrow:hover .arrow-line {
  width: 60px; /* Kéo dài đường line khi hover */
  background-color: #888;
}

.btn-minimal-arrow:hover .arrow-line::after {
  border-color: #888;
}

/* Đảm bảo căn lề phù hợp với layout zigzag */
.text-end .btn-minimal-arrow {
  flex-direction: row-reverse;
}
.text-end .btn-minimal-arrow .text {
  margin-right: 0;
  margin-left: 15px;
}
.text-end .btn-minimal-arrow .arrow-line {
  transform: rotate(180deg); /* Đảo chiều mũi tên cho bên phải */
}
.text-end .btn-minimal-arrow:hover .arrow-line {
  width: 60px;
}

/* Khống chế nội dung bài viết */
.art-desc {
  display: -webkit-box;
  -webkit-line-clamp: 3; /* Giới hạn 3 dòng */
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: all 0.5s ease;
}
.art-desc.expanded {
  -webkit-line-clamp: unset;
}
.btn-read-more {
  background: none; border: none; color: #888;
  font-size: 0.8rem; cursor: pointer; text-decoration: underline;
}

/* Hover Overlay */
.image-wrapper { position: relative; overflow: hidden; }
.interaction-overlay {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.4);
  display: flex; justify-content: center; align-items: center;
  opacity: 0; transition: 0.3s;
}
.image-wrapper:hover .interaction-overlay { opacity: 1; }
.stats-group { color: #fff; font-size: 1.5rem; display: flex; gap: 20px; }
.artworks-page {
  padding-top: 120px; /* Cách Navbar fixed */
  padding-bottom: 80px;
  background-color: #fcfcfc;
  font-family: 'Inter', sans-serif;
  overflow-x: hidden;
}

/* HEADER */
.page-header {
  margin-bottom: 80px;
  padding: 0 20px;
}
.sub-title {
  display: block;
  font-size: 13px;
  text-transform: uppercase;
  letter-spacing: 4px;
  color: #888;
  margin-bottom: 15px;
}
.main-title {
  font-family: 'Playfair Display', serif;
  font-size: 3.5rem;
  color: #111;
  font-style: italic;
  margin-bottom: 20px;
}
.header-line {
  width: 60px;
  height: 2px;
  background-color: #111;
  margin: 0 auto;
}

/* ARTWORK LIST */
.artwork-item {
  margin-bottom: 120px; /* Khoảng cách giữa các bài */
}

/* Cột Ảnh */
.image-wrapper {
  position: relative;
  width: 100%;
  height: 500px; /* Chiều cao cố định cho đẹp */
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0,0,0,0.08);
  border-radius: 2px;
  cursor: pointer;
}

.artwork-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.8s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.image-wrapper:hover .artwork-img {
  transform: scale(1.05); /* Zoom nhẹ khi hover */
}

/* Overlay Interaction (Icons) */
.interaction-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.1); /* Lớp phủ cực mờ */
  opacity: 0;
  transition: opacity 0.3s ease;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 20px;
}

.image-wrapper:hover .interaction-overlay {
  opacity: 1;
}

.stats-group {
  display: flex;
  justify-content: flex-end;
}

.stat-item {
  background: rgba(255,255,255,0.9);
  padding: 5px 12px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 600;
  color: #333;
}

.action-group {
  display: flex;
  justify-content: flex-end; /* Nằm bên phải */
  gap: 10px;
}

.icon-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: none;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #333;
  box-shadow: 0 4px 10px rgba(0,0,0,0.1);
}

.icon-btn:hover {
  transform: translateY(-3px);
  background: #111;
  color: #fff;
}
.like-btn:hover { background: #e74c3c; border-color: #e74c3c; color: white; }
.comment-btn:hover { background: #3498db; border-color: #3498db; color: white; }

/* Cột Content */
.content-inner {
  padding: 40px;
  width: 100%;
}
/* Căn lề text dựa trên zigzag */
.text-end { text-align: right; }
.text-start { text-align: left; }

.art-category {
  display: inline-block;
  font-family: 'Inter', sans-serif;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 2px;
  color: #999;
  margin-bottom: 15px;
  border-bottom: 1px solid #ddd;
  padding-bottom: 5px;
}

.art-title {
  font-family: 'Playfair Display', serif;
  font-size: 2.5rem;
  color: #222;
  margin-bottom: 10px;
}

.artist-name {
  font-size: 14px;
  font-style: italic;
  color: #666;
  margin-bottom: 25px;
}

.art-desc {
  font-size: 16px;
  line-height: 1.8;
  color: #555;
  margin-bottom: 30px;
  font-weight: 300;
}

.btn-detail {
  background: none;
  border: none;
  border-bottom: 1px solid #111;
  padding: 0 0 5px 0;
  font-family: 'Inter', sans-serif;
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 1px;
  cursor: pointer;
  transition: all 0.3s;
}
.btn-detail:hover {
  color: #666;
  border-bottom-color: #666;
  letter-spacing: 2px;
}

/* LOAD MORE BUTTON */
.load-more-container {
  margin-top: 50px;
  padding-bottom: 50px;
}

.btn-load-more {
  background: transparent;
  border: 1px solid #ddd;
  padding: 15px 40px;
  font-family: 'Inter', sans-serif;
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 2px;
  color: #555;
  cursor: pointer;
  transition: all 0.4s ease;
  border-radius: 50px; /* Bo tròn nhẹ */
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.btn-load-more .icon {
  font-size: 16px;
  transition: transform 0.3s;
}

.btn-load-more:hover {
  border-color: #000;
  color: #000;
  background-color: #fff;
  box-shadow: 0 5px 15px rgba(0,0,0,0.05);
}

.btn-load-more:hover .icon {
  transform: translateY(3px);
}

/* ANIMATION CLASSES */
.reveal-element {
  opacity: 0;
  transition: all 1s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}
.reveal-up {
  transform: translateY(60px);
}
.reveal-element.active {
  opacity: 1;
  transform: translateY(0);
}

/* RESPONSIVE */
@media (max-width: 991px) {
  .main-title { font-size: 2.5rem; }
  .image-wrapper { height: 400px; }

  /* Mobile: Reset text align về left hết và bỏ flex-reverse */
  .flex-row-reverse { flex-direction: row !important; } /* Reset zigzag */
  .artwork-item { flex-direction: column !important; margin-bottom: 80px; }

  .artwork-image-col { order: -1; margin-bottom: 20px; }
  .text-end, .text-start { text-align: left !important; } /* Căn trái hết trên mobile */
  .content-inner { padding: 0 10px; }
  .interaction-overlay { opacity: 1; background: transparent; padding: 10px; } /* Luôn hiện icon trên mobile */
  .icon-btn { width: 35px; height: 35px; background: rgba(255,255,255,0.9); }
}
</style>