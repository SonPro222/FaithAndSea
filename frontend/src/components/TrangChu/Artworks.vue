<template>
  <div class="artworks-page">
    <!-- Header Section -->
    <div class="page-header text-center">
      <span class="sub-title">Bộ Sưu Tập Chính</span>
      <h1 class="main-title">Tác Phẩm Đương Đại</h1>
      <div class="header-line"></div>
    </div>

    <div class="container">
      <!-- ARTWORK LIST -->
      <div class="artwork-list">
        <!-- Loop qua mảng visibleArtworks (mảng đã cắt) -->
        <!-- Logic ZigZag: index chẵn thì row thường, lẻ thì row-reverse -->
        <div v-for="(art, index) in visibleArtworks"
             :key="art.id"
             class="row artwork-item reveal-element"
             :class="[
               index % 2 !== 0 ? 'flex-row-reverse' : '',
               'reveal-up'
             ]">

          <!-- Cột Hình Ảnh -->
          <div class="col-lg-7 col-md-12 artwork-image-col">
            <div class="image-wrapper">
              <img :src="art.url" class="artwork-img" :alt="art.title">

              <!-- Overlay Icons (Like, Comment, View) -->
              <div class="interaction-overlay">
                <div class="stats-group">
                  <div class="stat-item">
                    <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="feather feather-eye"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path><circle cx="12" cy="12" r="3"></circle></svg>
                    <span>{{ art.views }}</span>
                  </div>
                </div>

                <div class="action-group">
                  <button class="icon-btn like-btn">
                    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="feather feather-heart"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path></svg>
                  </button>
                  <button class="icon-btn comment-btn">
                    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="feather feather-message-circle"><path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"></path></svg>
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- Cột Nội Dung -->
          <div class="col-lg-5 col-md-12 artwork-content-col d-flex align-items-center">
            <div class="content-inner" :class="{ 'text-end': index % 2 !== 0, 'text-start': index % 2 === 0 }">
              <span class="art-category">{{ art.category }}</span>
              <h2 class="art-title">{{ art.title }}</h2>
              <div class="artist-name">Artist: {{ art.artist }}</div>
              <p class="art-desc">{{ art.description }}</p>
              <button class="btn-detail">Xem chi tiết</button>
            </div>
          </div>
        </div>
      </div>

      <!-- LOAD MORE BUTTON -->
      <div v-if="visibleCount < allArtworks.length" class="load-more-container text-center reveal-element reveal-up">
        <button class="btn-load-more" @click="loadMore">
          <span class="text">Xem thêm bộ sưu tập</span>
          <span class="icon">↓</span>
        </button>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue';

// --- DATA ---
// Anh đã lấy link ảnh em gửi và tạo data giả lập
const allArtworks = ref([
  {
    id: 1,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807632/108_egeqhu.jpg',
    title: 'Giấc Mơ Màu Lam',
    category: 'Sơn Dầu',
    artist: 'Lê Thiết Cương',
    description: 'Bức tranh là sự pha trộn giữa thực tại và mộng tưởng, nơi màu xanh lam chiếm hữu không gian.',
    views: '1.2k'
  },
  {
    id: 2,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807630/116_vr2wsq.jpg',
    title: 'Chiều Thu Hà Nội',
    category: 'Màu Nước',
    artist: 'Phạm Luận',
    description: 'Góc phố nhỏ với những tán cây chuyển màu, gợi nhớ về những ký ức không tên.',
    views: '850'
  },
  {
    id: 3,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807630/115_dqu6hs.jpg',
    title: 'Sự Tĩnh Lặng',
    category: 'Trừu Tượng',
    artist: 'Nguyễn Trung',
    description: 'Không gian tĩnh mịch được thể hiện qua những nét cọ mạnh mẽ nhưng đầy cảm xúc.',
    views: '2.1k'
  },
  {
    id: 4,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807630/114_m9acs6.jpg',
    title: 'Dáng Hình Em',
    category: 'Chân Dung',
    artist: 'Bùi Xuân Phái',
    description: 'Vẻ đẹp của người phụ nữ Á Đông được khắc họa qua ánh mắt và bờ vai.',
    views: '3.4k'
  },
  {
    id: 5,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807630/113_fdbyi4.jpg',
    title: 'Hoàng Hôn Trên Biển',
    category: 'Phong Cảnh',
    artist: 'Trần Lưu Hậu',
    description: 'Sự giao thoa giữa ánh sáng mặt trời cuối ngày và mặt biển bao la.',
    views: '920'
  },
  // --- Các item sẽ hiện khi bấm Xem Thêm ---
  {
    id: 6,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807630/112_nkm9pw.jpg',
    title: 'Ký Ức Tuổi Thơ',
    category: 'Sơn Mài',
    artist: 'Thành Chương',
    description: 'Những mảng màu rực rỡ tái hiện lại những trò chơi dân gian thuở nhỏ.',
    views: '1.5k'
  },
  {
    id: 7,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807630/111_pgtpwq.jpg',
    title: 'Hoa Sen Mùa Hạ',
    category: 'Lụa',
    artist: 'Nguyễn Phan Chánh',
    description: 'Vẻ đẹp thanh tao, thuần khiết của loài hoa sen trong bùn lầy.',
    views: '4.1k'
  },
  {
    id: 8,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807629/110_ypdfni.jpg',
    title: 'Phố Cổ',
    category: 'Ký Họa',
    artist: 'Bùi Xuân Phái',
    description: 'Những mái ngói rêu phong, những bức tường vàng cũ kỹ đặc trưng của Hà Nội.',
    views: '2.8k'
  },
  {
    id: 9,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807629/109_akya6t.jpg',
    title: 'Mùa Xuân Về',
    category: 'Acrylic',
    artist: 'Đặng Xuân Hòa',
    description: 'Sự sinh sôi nảy nở của vạn vật khi mùa xuân chạm ngõ.',
    views: '1.1k'
  },
  {
    id: 10,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807629/107_li4pxw.jpg',
    title: 'Vũ Điệu Ánh Sáng',
    category: 'Nghệ Thuật Số',
    artist: 'Trẻ',
    description: 'Sự kết hợp giữa công nghệ và hội họa tạo nên hiệu ứng thị giác độc đáo.',
    views: '5.6k'
  },
  {
    id: 11,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807625/106_nbbrif.jpg',
    title: 'Đêm Đầy Sao',
    category: 'Sơn Dầu',
    artist: 'Hồng Việt Dũng',
    description: 'Một bầu trời đêm tĩnh lặng, nơi những ngôi sao dẫn lối cho tâm hồn.',
    views: '3.3k'
  },
  {
    id: 12,
    url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807625/93_rcjmzf.jpg',
    title: 'Bến Vắng',
    category: 'Màu Nước',
    artist: 'Đỗ Quang Em',
    description: 'Con thuyền neo đậu bến sông, gợi cảm giác cô đơn nhưng bình yên.',
    views: '1.9k'
  }
]);

// --- LOGIC HIỂN THỊ & LOAD MORE ---
const visibleCount = ref(5); // Khống chế 5 tác phẩm ban đầu

const visibleArtworks = computed(() => {
  return allArtworks.value.slice(0, visibleCount.value);
});

const loadMore = () => {
  // Khi bấm xem thêm, tăng số lượng lên tối đa (hoặc +5 tùy ý em)
  // Ở đây anh cho hiện hết luôn như em yêu cầu
  visibleCount.value = allArtworks.value.length;

  // Đợi DOM cập nhật xong thì chạy lại observer cho các phần tử mới
  nextTick(() => {
    initScrollObserver();
  });
};

// --- LOGIC SCROLL ANIMATION ---
const initScrollObserver = () => {
  const observerOptions = {
    root: null,
    threshold: 0.15,
    rootMargin: "0px 0px -50px 0px"
  };

  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('active');
        // observer.unobserve(entry.target); // Có thể bỏ comment nếu muốn chỉ animation 1 lần
      }
    });
  }, observerOptions);

  // Chỉ observe những phần tử chưa có class active
  document.querySelectorAll('.reveal-element:not(.active)').forEach(el => observer.observe(el));
};

onMounted(() => {
  initScrollObserver();
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,500;0,600;0,700;1,400&family=Inter:wght@300;400;500&display=swap');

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