<template>
  <div class="artist-page-wrapper" style="margin-top: 7rem;">

    <div v-if="loading" class="text-center py-5" style="margin-top: 100px;">
      <div class="spinner-border text-secondary" role="status"></div>
      <p class="mt-2 text-muted" style="letter-spacing: 1px;">Đang tải triển lãm...</p>
    </div>

    <div v-else v-for="(profile, pIndex) in profiles" :key="profile.artistInfo.id" class="single-artist-block">

      <div class="artist-hero">
        <div class="container-fluid p-0">
          <div class="row g-0" :class="{ 'flex-row-reverse': pIndex % 2 !== 0 }">

            <div class="col-lg-6 col-md-12 hero-image-col reveal-element"
                 :class="pIndex % 2 !== 0 ? 'reveal-left' : 'reveal-right'">

              <div class="portrait-wrapper">
                <img :src="profile.artistInfo.avatarUrl || 'https://via.placeholder.com/800x1000'"
                     :alt="profile.artistInfo.name" class="artist-portrait">

                <div class="signature-overlay" :class="{ 'start-0': pIndex % 2 !== 0, 'end-0': pIndex % 2 === 0 }">
                  <span class="signature-text">{{ profile.artistInfo.name }}</span>
                </div>
              </div>
            </div>

            <div class="col-lg-6 col-md-12 hero-info-col d-flex flex-column justify-content-center">
              <div class="info-content reveal-element" :class="pIndex % 2 !== 0 ? 'reveal-right' : 'reveal-left'">
                <span class="label-top">Họa Sĩ Đương Đại</span>
                <h1 class="artist-name">{{ profile.artistInfo.name }}</h1>

                <div class="quote-box" v-if="getMainStory(profile)">
                  <p>"{{ getMainStory(profile)?.title }}"</p>
                </div>

                <div class="stat-row">
                  <div class="stat-item">
                    <span class="num">{{ profile.totalArtworks || 0 }}</span>
                    <span class="lbl">Tác Phẩm</span>
                  </div>
                  <div class="stat-item">
                    <span class="num">{{ profile.stories ? profile.stories.length : 0 }}</span>
                    <span class="lbl">Bài Viết</span>
                  </div>
                  <div class="stat-item">
                    <span class="num">{{ profile.totalCollections || 0 }}</span>
                    <span class="lbl">Bộ Sưu Tập</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="container bio-section">
        <div class="row" :class="{ 'flex-row-reverse': pIndex % 2 !== 0 }">

          <div class="col-lg-8 bio-text-col reveal-element reveal-up">
            <h2 class="section-heading">Câu Chuyện Nghệ Thuật</h2>
            <div class="bio-content" v-if="getMainStory(profile)">
              <p class="drop-cap" style="white-space: pre-line;">
                {{ truncateText(getMainStory(profile)?.content, 800) }}
              </p>
            </div>
            <div v-else class="text-muted">Đang cập nhật tiểu sử...</div>
          </div>

          <div class="col-lg-4 timeline-col reveal-element reveal-up" style="transition-delay: 0.2s;">
            <h3 class="sidebar-heading">Chặng Đường Tiêu Biểu</h3>

            <div class="timeline-wrapper">
              <div class="timeline-item" v-for="(milestone, index) in milestones" :key="milestone.id">

                <div class="timeline-year">
                  <span>{{ milestone.eventYear || '...' }}</span>
                </div>

                <div class="timeline-marker">
                  <div class="dot"></div>
                  <div class="line" v-if="index !== milestones.length - 1"></div>
                </div>

                <div class="timeline-content">
                  <div class="timeline-row d-flex align-items-start">

                    <div class="t-image-box" v-if="milestone.imageUrl">
                      <img :src="milestone.imageUrl" :alt="milestone.title" loading="lazy">
                    </div>

                    <div class="t-text-content">
                      <h4 class="t-title">{{ milestone.title }}</h4>
                      <p class="t-desc">{{ milestone.description }}</p>
                    </div>

                  </div>
                </div>

              </div>

              <div v-if="milestones.length === 0" class="text-muted small fst-italic mt-3">
                Đang cập nhật chặng đường...
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="artist-gallery-section" style="padding-bottom: 50px;">
        <div class="container">
          <div class="gallery-header text-center reveal-element reveal-up">
            <span class="sub-head">Tác phẩm tiêu biểu của</span>
            <h2 class="gallery-title">{{ profile.artistInfo.name }}</h2>
            <div class="divider"></div>
          </div>

          <div class="row g-4">
            <div v-for="(art, idx) in profile.artworks"
                 :key="art.id"
                 class="col-md-4 col-sm-6 reveal-element reveal-up"
                 v-show="idx < (visibleCounts[profile.artistInfo.id] || 6)"
                 :style="{ transitionDelay: (idx % 3 * 0.1) + 's' }">

              <div class="art-card" @click="goToArtworkDetail(art.id)">
                <div class="img-box">
                  <img :src="art.imageUrl" :alt="art.title" loading="lazy">
                  <div class="hover-overlay">
                    <span>Xem chi tiết</span>
                  </div>
                </div>
                <div class="meta-box">
                  <h3>{{ art.title }}</h3>
                  <span class="cat">Lượt xem: {{ art.viewCount || 0 }}</span>
                </div>
              </div>
            </div>

            <div v-if="!profile.artworks || profile.artworks.length === 0" class="text-center text-muted">
              Chưa có tác phẩm nào được hiển thị.
            </div>
          </div>

          <div class="text-center mt-5 reveal-element reveal-up"
               v-if="profile.artworks && profile.artworks.length > 6">

            <button v-if="(visibleCounts[profile.artistInfo.id] || 6) < profile.totalArtworks"
                    class="btn-show-more"
                    @click.stop="loadMoreArtworks(profile.artistInfo.id)">
              Xem thêm 9 tác phẩm <span class="ms-2">↓</span>
            </button>

            <button v-if="(visibleCounts[profile.artistInfo.id] || 6) > 6"
                    class="btn-show-more btn-collapse ms-3"
                    @click.stop="collapseArtworks(profile.artistInfo.id)">
              Thu gọn <span class="ms-2">↑</span>
            </button>

          </div>
        </div>
      </div>

      <div class="artist-separator" v-if="pIndex < profiles.length - 1"></div>

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const router = useRouter();
const loading = ref(false);
const profiles = ref([]);
const milestones = ref([]);
const expandedArtists = ref({});

// 1. Gọi API lấy Cột mốc (MilestoneController)
const fetchMilestones = async () => {
  try {
    const res = await axios.get('/api/milestones');
    milestones.value = res.data;
  } catch (error) {
    console.error("Lỗi tải milestones:", error);
  }
};

// 2. Gọi API lấy Profile Họa sĩ (ArtistController)
const fetchAllArtistsData = async () => {
  loading.value = true;
  try {
    // B1: Lấy danh sách ID các họa sĩ
    const resList = await axios.get('/api/artists');
    const artistList = resList.data;

    // B2: Gọi API Profile chi tiết cho từng người
    // Endpoint: /api/artists/{id}/profile
    const profilePromises = artistList.map(artist =>
        axios.get(`/api/artists/${artist.id}/profile`)
    );

    const responses = await Promise.all(profilePromises);
    profiles.value = responses.map(r => r.data);

  } catch (error) {
    console.error("Lỗi tải dữ liệu họa sĩ:", error);
  } finally {
    loading.value = false;
    nextTick(() => initScrollObserver());
  }
};

const toggleExpand = (artistId) => {
  if (expandedArtists.value[artistId]) {
    expandedArtists.value[artistId] = false;
  } else {
    expandedArtists.value[artistId] = true;
  }
};

const goToArtworkDetail = (id) => {
  router.push(`/details/${id}`);
};

// Lấy Story đầu tiên để làm Bio
const getMainStory = (profile) => {
  if (!profile.stories || profile.stories.length === 0) return null;
  return profile.stories[0];
};

const truncateText = (text, length) => {
  if (!text) return '';
  if (text.length <= length) return text;
  return text.substring(0, length) + '...';
};

// Hiệu ứng cuộn trang
const initScrollObserver = () => {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('active');
      }
    });
  }, { threshold: 0.1 });

  document.querySelectorAll('.reveal-element').forEach(el => observer.observe(el));
};
// --- STATE ---
// Thay thế biến expandedArtists cũ bằng visibleCounts
const visibleCounts = ref({}); // Object lưu số lượng hiển thị cho từng Artist (Key: ID, Value: Number)

// --- LOGIC MỚI: LOAD MORE & COLLAPSE ---

const loadMoreArtworks = (artistId) => {
  // Nếu chưa có trong object thì gán mặc định là 6
  if (!visibleCounts.value[artistId]) {
    visibleCounts.value[artistId] = 6;
  }
  // Cộng thêm 9
  visibleCounts.value[artistId] += 9;
};

const collapseArtworks = (artistId) => {
  // Reset về 6
  visibleCounts.value[artistId] = 6;

  // (Tùy chọn) Cuộn nhẹ lên đầu danh sách tranh để user biết đã thu gọn
  // const el = document.getElementById(`gallery-${artistId}`);
  // if(el) el.scrollIntoView({ behavior: 'smooth' });
};
onMounted(() => {
  fetchMilestones();
  fetchAllArtistsData();
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Inter:wght@300;400;500;600&family=Dancing+Script:wght@500&display=swap');

.artist-page-wrapper {
  background-color: #fff;
  font-family: 'Inter', sans-serif;
  overflow-x: hidden;
  padding-top: 0;
}

.artist-separator {
  height: 1px;
  background: linear-gradient(to right, transparent, #ddd, transparent);
  margin: 0 auto;
  width: 80%;
  margin-top: 50px;
}

.single-artist-block { margin-bottom: 0; }

/* --- HERO SECTION (Đã chỉnh ảnh cao hơn) --- */
.artist-hero {
  /* Tăng min-height lên để ảnh có không gian trải dài */
  min-height: 95vh;
  background: #fdfdfd;
  display: flex;
  align-items: center;
}

.portrait-wrapper {
  position: relative;
  /* Chỉnh chiều cao wrapper cao hơn */
  height: 95vh;
  min-height: 850px; /* Đảm bảo trên màn to cũng cao */
  overflow: hidden;
}

.artist-portrait {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: grayscale(20%);
  transition: transform 1.5s ease;
}
.portrait-wrapper:hover .artist-portrait { transform: scale(1.03); filter: grayscale(0%); }

.signature-overlay { position: absolute; bottom: 40px; z-index: 2; background: #fff; padding: 10px 30px; box-shadow: 0 5px 15px rgba(0,0,0,0.05); }
.signature-overlay.start-0 { left: -20px; right: auto; }
.signature-overlay.end-0 { right: -20px; left: auto; }
.signature-text { font-family: 'Dancing Script', cursive; font-size: 2rem; color: #111; }

.hero-info-col { padding: 60px 80px; }
.label-top { display: block; font-size: 13px; text-transform: uppercase; letter-spacing: 4px; color: #999; margin-bottom: 10px; }
.artist-name { font-family: 'Playfair Display', serif; font-size: 5rem; font-weight: 700; color: #111; line-height: 1; margin-bottom: 40px; }

.quote-box { border-left: 3px solid #111; padding-left: 30px; margin-bottom: 50px; }
.quote-box p { font-family: 'Playfair Display', serif; font-size: 1.5rem; font-style: italic; color: #444; margin: 0; }

.stat-row { display: flex; gap: 50px; }
.stat-item { display: flex; flex-direction: column; }
.stat-item .num { font-size: 2.5rem; font-weight: 700; font-family: 'Playfair Display', serif; color: #111; }
.stat-item .lbl { font-size: 12px; text-transform: uppercase; letter-spacing: 1px; color: #888; }

/* BIO SECTION */
.bio-section { padding: 100px 0; }
.section-heading { font-family: 'Playfair Display', serif; font-size: 2.5rem; margin-bottom: 30px; }
.bio-content { font-size: 18px; line-height: 1.8; color: #333; text-align: justify; }
.drop-cap::first-letter { font-family: 'Playfair Display', serif; font-size: 4rem; float: left; line-height: 0.8; padding-right: 15px; padding-top: 5px; font-weight: 700; color: #111; }

/* TIMELINE STYLES */
.timeline-col { padding-left: 30px; }
.timeline-row {
  gap: 15px; /* Khoảng cách giữa ảnh và chữ */
}
.sidebar-heading { font-size: 14px; text-transform: uppercase; letter-spacing: 2px; color: #111; border-bottom: 1px solid #eee; padding-bottom: 15px; margin-bottom: 25px; margin-top: 10px; }
.timeline-list { list-style: none; padding: 0; }
.timeline-item { display: flex; margin-bottom: 25px; }

.time-col { min-width: 50px; text-align: right; padding-right: 15px; }
.time-col .year { font-weight: 700; font-size: 16px; color: #111; font-family: 'Playfair Display', serif; }

.dot-col { display: flex; flex-direction: column; align-items: center; margin-right: 15px; }
.timeline-dot { width: 30px; height: 30px; border-radius: 50%; overflow: hidden; border: 1px solid #ddd; background: #fff; z-index: 2; }
.timeline-dot img { width: 100%; height: 100%; object-fit: cover; }
.dot-col .line { width: 1px; background: #eee; flex-grow: 1; margin-top: 5px; min-height: 30px; }
.timeline-item:last-child .dot-col .line { display: none; }

.content-col { padding-top: 2px; }
.event-title { display: block; font-weight: 600; font-size: 15px; color: #111; margin-bottom: 4px; }
.event-desc { font-size: 13px; color: #666; line-height: 1.4; margin: 0; }

/* GALLERY SECTION */
.artist-gallery-section { background: #f8f8f8; padding: 100px 0; }
.gallery-header { margin-bottom: 60px; }
.sub-head { font-size: 12px; text-transform: uppercase; letter-spacing: 3px; color: #888; }
.gallery-title { font-family: 'Playfair Display', serif; font-size: 3rem; margin: 10px 0 20px; }
.divider { width: 50px; height: 2px; background: #111; margin: 0 auto; }

.art-card { cursor: pointer; }
.img-box {
  position: relative;
  height: 350px;
  overflow: hidden;
  margin-bottom: 20px;
  background: #eee;

  border-radius: 12px; /* Bo tròn mềm mại */
  box-shadow: 0 10px 25px rgba(0,0,0,0.3); /* Bóng nhẹ nhàng */
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94); /* Hiệu ứng mượt */
}
.img-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.8s ease;
}
.hover-overlay {
  position: absolute; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.2); /* Mờ nhẹ thôi để thấy tranh */
  display: flex; align-items: center; justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}
.hover-overlay span {
  color: #fff;
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(5px);
  border: 1px solid rgba(255,255,255,0.6);
  padding: 10px 25px;
  text-transform: uppercase;
  font-size: 11px;
  letter-spacing: 2px;
  border-radius: 30px; /* Nút xem chi tiết bo tròn luôn */
}
.art-card:hover .img-box {
  transform: translateY(-8px); /* Bay lên nhẹ */
  box-shadow: 0 20px 40px rgba(0,0,0,0.5); /* Bóng đậm hơn */
}
.art-card:hover .img-box img {
  transform: scale(1.08); /* Zoom ảnh nhẹ */
}
.art-card:hover .hover-overlay { opacity: 1; }

.meta-box h3 {
  font-family: 'Playfair Display', serif;
  font-size: 1.3rem;
  margin: 0 0 5px 0;
  color: #222;
  font-weight: 600;
}
.meta-box .cat {
  font-size: 12px;
  color: #888;
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* ANIMATION */
.reveal-element { opacity: 0; transition: all 1s cubic-bezier(0.25, 0.46, 0.45, 0.94); }
.reveal-up { transform: translateY(50px); }
.reveal-left { transform: translateX(50px); }
.reveal-right { transform: translateX(-50px); }
.reveal-element.active { opacity: 1; transform: translateY(0) translateX(0); }

/* RESPONSIVE */
@media (max-width: 991px) {
  .hero-info-col { padding: 40px 20px; }
  .artist-name { font-size: 3.5rem; }
  .portrait-wrapper { height: 60vh; min-height: auto; } /* Mobile thì reset lại chiều cao */
  .stat-row { gap: 20px; }
  .bio-text-col { margin-bottom: 40px; }
  .col-lg-6 { width: 100% !important; }
}

/* BUTTON SHOW MORE */
.btn-show-more {
                        background: transparent;
                        color: #111;
                        border: 1px solid #111;
                        padding: 12px 40px;
                        text-transform: uppercase;
                        font-size: 12px;
                        letter-spacing: 2px;
                        font-weight: 600;
                        cursor: pointer;
                        transition: all 0.4s ease;
                        position: relative;
                        overflow: hidden;

                        /* 👇 CẬP NHẬT: Bo tròn dạng viên thuốc */
                        border-radius: 50px;
                      }
.btn-show-more:hover {
  background: #111;
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
}

.btn-show-more span {
  transition: transform 0.3s ease;
  display: inline-block;
}
.btn-show-more:hover span {
  transform: translateY(3px);
}
.btn-collapse {
  border-color: #888;
  color: #666;
}
.btn-collapse:hover {
  background: #888;
  color: #fff;
  border-color: #888;
}
.btn-collapse:hover span {
  transform: translateY(-3px); /* Mũi tên đi lên */
}

/* --- TIMELINE STYLES (NEW - LUXURY STYLE) --- */
.timeline-col {
  padding-left: 40px; /* Tạo khoảng cách thoáng với cột bên trái */
}

.sidebar-heading {
  font-family: 'Inter', sans-serif;
  font-size: 13px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 3px;
  color: #111;
  border-bottom: 2px solid #111; /* Đường gạch chân đậm hơn chút */
  padding-bottom: 15px;
  margin-bottom: 35px;
  margin-top: 10px;
}

.timeline-wrapper {
  position: relative;
  padding-left: 10px;
}

.timeline-item {
  display: flex;
  margin-bottom: 0; /* Reset margin */
  position: relative;
  padding-bottom: 35px; /* Khoảng cách giữa các mốc */
}

/* 1. CSS CHO NĂM (YEAR) */
.timeline-year {
  min-width: 60px;
  text-align: right;
  padding-right: 20px;
}
.timeline-year span {
  font-family: 'Playfair Display', serif; /* Font có chân nghệ thuật */
  font-weight: 700;
  font-style: italic;
  font-size: 18px;
  color: #111;
  position: relative;
  top: -4px; /* Căn chỉnh nhẹ để ngang hàng với Dot */
}

/* 2. CSS CHO TRỤC KẺ (MARKER) */
.timeline-marker {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 20px;
  position: relative;
}

.timeline-marker .dot {
  width: 12px;
  height: 12px;
  background-color: #fff;
  border: 2px solid #111; /* Viền đen rỗng */
  border-radius: 50%;
  z-index: 2;
  transition: all 0.3s ease;
}

/* Hiệu ứng khi hover vào cả dòng timeline thì cái chấm sáng lên */
.timeline-item:hover .timeline-marker .dot {
  background-color: #111; /* Đổi thành chấm đen đặc */
  transform: scale(1.3); /* Phóng to nhẹ */
  box-shadow: 0 0 0 4px rgba(0,0,0,0.1);
}

.timeline-marker .line {
  width: 1px;
  background-color: #e0e0e0; /* Màu xám nhạt tinh tế */
  flex-grow: 1;
  margin-top: 5px;
  margin-bottom: -5px; /* Nối liền xuống dưới */
}

/* 3. CSS CHO NỘI DUNG (TITLE & CONTENT) */
.timeline-content {
  padding-top: 0;
  flex: 1;
}

/* --- CSS BỔ SUNG CHO ẢNH TIMELINE (Vị trí mới: Đầu content) --- */
.t-image-box {
  margin-top: 5px; /* Căn chỉnh nhẹ để khớp với dòng chữ đầu tiên */
  flex-shrink: 0;  /* Không bị co lại */
  width: 70px;     /* Kích thước vừa phải cho layout ngang */
  height: 70px;    /* Vuông vức hoặc chữ nhật tùy ảnh */
  border-radius: 8px; /* Bo góc mềm mại */
  overflow: hidden;
  box-shadow: 0 4px 10px rgba(0,0,0,0.1);
  transition: transform 0.3s ease;
  border: 1px solid #f0f0f0;
}

.t-image-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.timeline-item:hover .t-image-box {
  transform: scale(1.05);
  box-shadow: 0 6px 15px rgba(0,0,0,0.15);
}
.t-text-content {
  flex: 1; /* Chiếm hết phần còn lại */
}

.t-title {
  font-family: 'Playfair Display', serif; /* Đổi sang font có chân nghệ thuật */
  font-weight: 700;      /* In đậm */
  font-size: 17px;       /* Tăng kích thước */
  color: #1a1a1a;        /* Màu đen đậm */
  margin: 0 0 6px 0;     /* Khoảng cách dưới */
  line-height: 1.3;
  letter-spacing: 0.5px;
  transition: color 0.3s;
}

.timeline-item:hover .t-title {
  color: #0056b3; /* Màu xanh nghệ thuật hoặc màu chủ đạo của web */
}

.t-desc {
  font-family: 'Inter', sans-serif;
  font-size: 14px;
  color: #555;
  line-height: 1.6;
  margin: 0;
  font-weight: 400;
  text-align: justify; /* Căn đều 2 bên nhìn cho gọn */
}
/* Responsive cho mobile */
@media (max-width: 768px) {
  .timeline-col {
    padding-left: 15px;
    margin-top: 50px;
  }
  .timeline-year span {
    font-size: 16px;
  }
  .t-image-box {
    width: 60px; /* Nhỏ lại chút trên mobile */
    height: 60px;
  }
}
</style>