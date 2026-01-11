<template>

  <div class="artist-page-wrapper" style="margin-top: 7rem;">


  <div v-if="loading" class="text-center py-5" style="margin-top: 100px;">
      <div class="spinner-border" role="status"></div>
      <p class="mt-2">Đang tải triển lãm...</p>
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
                    <span class="num">{{ profile.totalArtworks }}</span>
                    <span class="lbl">Tác Phẩm</span>
                  </div>
                  <div class="stat-item">
                    <span class="num">{{ profile.stories.length }}</span>
                    <span class="lbl">Bài Viết</span>
                  </div>
                  <div class="stat-item">
                    <span class="num">{{ profile.totalCollections }}</span>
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
                {{ truncateText(getMainStory(profile)?.content, 600) }}
              </p>
            </div>
            <div class="mt-4">
              <button class="btn-follow">
                <span class="icon">+</span> Theo dõi Họa Sĩ
              </button>
            </div>
          </div>

          <div class="col-lg-4 timeline-col reveal-element reveal-up" style="transition-delay: 0.2s;">
            <h3 class="sidebar-heading">Chặng Đường Tiêu Biểu</h3>
            <ul class="timeline-list">
              <li class="timeline-item" v-for="post in profile.stories.slice(0, 3)" :key="post.id">
                <span class="year">{{ getYear(post.createdAt) }}</span>
                <span class="event">{{ post.title }}</span>
              </li>
            </ul>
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
                 v-show="idx < 3 || expandedArtists[profile.artistInfo.id]"
                 :style="{ transitionDelay: (idx % 3 * 0.1) + 's' }">

              <div class="art-card" @click="goToArtworkDetail(art.id)">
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
               v-if="profile.artworks && profile.artworks.length > 3">

            <button class="btn-show-more" @click.stop="toggleExpand(profile.artistInfo.id)">
               <span v-if="!expandedArtists[profile.artistInfo.id]">
                 Xem toàn bộ {{ profile.totalArtworks }} tác phẩm <span class="ms-2">↓</span>
               </span>
              <span v-else>
                 Thu gọn danh sách <span class="ms-2">↑</span>
               </span>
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

// State lưu trạng thái mở rộng (Object: { id: boolean })
const expandedArtists = ref({});

const fetchAllArtistsData = async () => {
  loading.value = true;
  try {
    const resList = await axios.get('/api/artists');
    const artistList = resList.data;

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

// HÀM TOGGLE (BẬT/TẮT)
const toggleExpand = (artistId) => {
  // Gán trực tiếp vào value để Vue nhận biết thay đổi
  if (expandedArtists.value[artistId]) {
    expandedArtists.value[artistId] = false;
  } else {
    expandedArtists.value[artistId] = true;
  }
};

const goToArtworkDetail = (id) => {
  router.push(`/details/${id}`);
};

const getMainStory = (profile) => {
  if (!profile.stories || profile.stories.length === 0) return null;
  return profile.stories[0];
};

const getYear = (dateStr) => {
  if (!dateStr) return '';
  return new Date(dateStr).getFullYear();
};

const truncateText = (text, length) => {
  if (!text) return '';
  if (text.length <= length) return text;
  return text.substring(0, length) + '...';
};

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

onMounted(() => {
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

/* 1. HERO SECTION */
.artist-hero {
  min-height: 90vh;
  background: #fdfdfd;
  display: flex;
  align-items: center;
}

.portrait-wrapper { position: relative; height: 90vh; overflow: hidden; }
.artist-portrait { width: 100%; height: 100%; object-fit: cover; filter: grayscale(20%); transition: transform 1.5s ease; }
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

/* 2. BIO SECTION */
.bio-section { padding: 100px 0; }
.section-heading { font-family: 'Playfair Display', serif; font-size: 2.5rem; margin-bottom: 30px; }
.bio-content { font-size: 18px; line-height: 1.8; color: #333; text-align: justify; }
.drop-cap::first-letter { font-family: 'Playfair Display', serif; font-size: 4rem; float: left; line-height: 0.8; padding-right: 15px; padding-top: 5px; font-weight: 700; color: #111; }

.btn-follow { background: #111; color: #fff; border: none; padding: 12px 30px; text-transform: uppercase; font-size: 12px; letter-spacing: 2px; cursor: pointer; transition: all 0.3s; }
.btn-follow:hover { background: #333; transform: translateY(-2px); }

.sidebar-heading { font-size: 14px; text-transform: uppercase; letter-spacing: 2px; color: #111; border-bottom: 1px solid #eee; padding-bottom: 15px; margin-bottom: 25px; margin-top: 10px; }
.timeline-list { list-style: none; padding: 0; }
.timeline-item { display: flex; margin-bottom: 20px; align-items: baseline; }
.timeline-item .year { font-weight: 700; width: 60px; color: #111; }
.timeline-item .event { color: #666; font-size: 15px; }

/* 3. GALLERY SECTION */
.artist-gallery-section { background: #f8f8f8; padding: 100px 0; }
.gallery-header { margin-bottom: 60px; }
.sub-head { font-size: 12px; text-transform: uppercase; letter-spacing: 3px; color: #888; }
.gallery-title { font-family: 'Playfair Display', serif; font-size: 3rem; margin: 10px 0 20px; }
.divider { width: 50px; height: 2px; background: #111; margin: 0 auto; }

.art-card { cursor: pointer; }
.img-box { position: relative; height: 350px; overflow: hidden; margin-bottom: 15px; }
.img-box img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.6s ease; }
.hover-overlay { position: absolute; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.3); display: flex; align-items: center; justify-content: center; opacity: 0; transition: opacity 0.3s; }
.hover-overlay span { color: #fff; border: 1px solid #fff; padding: 10px 20px; text-transform: uppercase; font-size: 12px; letter-spacing: 2px; }
.art-card:hover .img-box img { transform: scale(1.05); }
.art-card:hover .hover-overlay { opacity: 1; }

.meta-box h3 { font-family: 'Playfair Display', serif; font-size: 1.4rem; margin: 0; color: #222; }
.meta-box .cat { font-size: 12px; color: #777; text-transform: uppercase; }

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
  .portrait-wrapper { height: 60vh; }
  .stat-row { gap: 20px; }
  .bio-text-col { margin-bottom: 40px; }
  .col-lg-6 { width: 100% !important; } /* Trên mobile ảnh full màn */
}

/* BUTTON SHOW MORE */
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
.btn-show-more:hover { background: #111; color: #fff; padding-right: 50px; }
.btn-show-more span { transition: transform 0.3s ease; }
.btn-show-more:hover span { display: inline-block; transform: translateY(3px); }
</style>