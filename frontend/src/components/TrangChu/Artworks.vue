<template>
  <div class="artworks-page" style="margin-top: 5rem;">
    <div class="page-header text-center">
      <span class="sub-title">
        {{ currentCollectionName ? 'Bộ Sưu Tập: ' + currentCollectionName : 'Thư Viện Nghệ Thuật' }}
      </span>
      <h1 class="main-title">Tác Phẩm Đương Đại</h1>
      <div class="header-line"></div>
    </div>

    <div class="container">

      <div v-if="loading" class="text-center py-5">
        <div class="spinner-border text-secondary" role="status">
          <span class="visually-hidden">Loading...</span>
        </div>
        <p class="mt-3 text-muted" style="font-style: italic;">Đang tải dữ liệu từ máy chủ...</p>
      </div>

      <div v-else-if="visibleArtworks.length === 0" class="text-center py-5">
        <p style="color: #666; font-style: italic;">Chưa có tác phẩm nào trong bộ sưu tập này.</p>
        <button @click="clearFilter" class="btn-detail" style="margin-top: 10px;">Xem tất cả tác phẩm</button>
      </div>

      <div v-else class="artwork-list">
        <div v-for="(art, index) in visibleArtworks"
             :key="art.id"
             class="row artwork-item reveal-element reveal-up"
             :class="{ 'flex-row-reverse': index % 2 !== 0 }">

          <div class="col-lg-7 col-md-12 artwork-image-col">
            <div class="image-wrapper shadow-elegant" @click="goToDetail(art.id)">
              <img :src="art.image_url || art.imageUrl" class="artwork-img" :alt="art.title" loading="lazy">

              <div class="interaction-overlay">
                <div class="view-discovery" style="color: #fff; text-transform: uppercase; letter-spacing: 2px; font-size: 14px;">Khám phá tác phẩm</div>

                <div class="stats-group">
                  <div class="stat-item">
                    <i class="fas fa-heart"></i>
                    <span>{{ likeCounts[art.id] || 0 }}</span>
                  </div>

                  <div class="stat-item">
                    <i class="fas fa-eye"></i>
                    <span>{{ art.view_count || art.viewCount || 0 }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="col-lg-5 col-md-12 artwork-content-col d-flex align-items-center">
            <div class="content-inner" :class="index % 2 !== 0 ? 'text-end' : 'text-start'">
              <span class="art-category">{{ art.collection_title || art.collectionTitle || 'Faith & Seas' }}</span>
              <h2 class="art-title">{{ art.title }}</h2>
              <div class="artist-name">Họa sĩ: {{ art.artist_name || art.artistName || 'Nguyễn Văn Tùng' }}</div>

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

      <div v-if="!loading && visibleCount < artworksData.length" class="load-more-container text-center mt-5">
        <button class="btn-load-more" @click="loadMore">
          Tải thêm tác phẩm <span class="ms-2">↓</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue';
import axios from 'axios';
import { useRouter, useRoute } from 'vue-router';

const router = useRouter();
const route = useRoute();

// --- STATE ---
const artworksData = ref([]);
const visibleCount = ref(5);
const expandedIds = ref([]);
const currentCollectionName = ref('');
const loading = ref(false);

// 👇 2. THÊM BIẾN NÀY ĐỂ LƯU SỐ LIKE
const likeCounts = ref({});

// --- FETCH DATA LOGIC ---
const fetchArtworks = async () => {
  const collectionId = route.query.collection;
  loading.value = true;
  artworksData.value = [];

  try {
    let response;
    if (collectionId) {
      console.log(`Đang tải dữ liệu cho Collection ID: ${collectionId}`);
      response = await axios.get(`/api/artworks/collection/${collectionId}`);
      if (response.data && response.data.length > 0) {
        const firstItem = response.data[0];
        currentCollectionName.value = firstItem.collection_title || firstItem.collectionTitle;
      } else {
        currentCollectionName.value = 'Bộ sưu tập (Trống)';
      }
    } else {
      console.log("Đang tải tất cả tác phẩm");
      response = await axios.get('/api/artworks');
      currentCollectionName.value = '';
    }

    artworksData.value = response.data;
    visibleCount.value = 5;

    // 👇 3. QUAN TRỌNG: Gọi hàm lấy Like ngay sau khi có danh sách
    nextTick(() => {
      initScrollObserver();
      fetchLikesForVisibleItems();
    });

  } catch (error) {
    console.error("Lỗi khi tải dữ liệu:", error);
    artworksData.value = [];
  } finally {
    loading.value = false;
  }
};

// 👇 4. HÀM MỚI: Gọi API đếm Like chính xác cho từng bức tranh
const fetchLikesForVisibleItems = async () => {
  // Chỉ lấy like cho những bức tranh ĐANG HIỂN THỊ để đỡ lag
  const itemsToFetch = visibleArtworks.value;

  // Dùng Promise.all để gọi song song cho nhanh
  await Promise.all(itemsToFetch.map(async (art) => {
    // Nếu đã lấy rồi thì thôi, chưa lấy thì gọi API
    if (likeCounts.value[art.id] !== undefined) return;

    try {
      // Gọi đúng API em bảo là chạy đúng
      const res = await axios.get(`/api/likes/artwork/${art.id}/count`);
      likeCounts.value[art.id] = res.data;
    } catch (e) {
      console.error(`Lỗi lấy like artwork ${art.id}`, e);
      likeCounts.value[art.id] = 0;
    }
  }));
};

// --- COMPUTED & WATCHERS ---
watch(() => route.query.collection, () => {
  fetchArtworks();
});

const visibleArtworks = computed(() => {
  return artworksData.value.slice(0, visibleCount.value);
});

// --- HELPER FUNCTIONS ---
const goToDetail = (id) => {
  router.push({ name: 'Detail', params: { id: id } });
};

const clearFilter = () => {
  router.push({ name: 'Artwork' });
};

const loadMore = () => {
  visibleCount.value += 5;
  nextTick(() => {
    initScrollObserver();
    // 👇 5. Khi bấm xem thêm, nhớ gọi tiếp hàm lấy Like
    fetchLikesForVisibleItems();
  });
};

const toggleReadMore = (id) => {
  if (expandedIds.value.includes(id)) {
    expandedIds.value = expandedIds.value.filter(i => i !== id);
  } else {
    expandedIds.value.push(id);
  }
};

// --- ANIMATION ---
const initScrollObserver = () => {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) entry.target.classList.add('active');
    });
  }, { threshold: 0.1 });

  setTimeout(() => {
    document.querySelectorAll('.reveal-element').forEach(el => observer.observe(el));
  }, 100);
};

onMounted(() => {
  fetchArtworks();
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,500;0,600;0,700;1,400&family=Inter:wght@300;400;500&display=swap');

/* --- GIỮ NGUYÊN CSS CŨ --- */
.detail-link-wrapper { margin-top: 30px; }
.btn-minimal-arrow { background: none; border: none; padding: 0; display: inline-flex; align-items: center; cursor: pointer; position: relative; transition: all 0.4s ease; }
.btn-minimal-arrow .text { font-family: 'Inter', sans-serif; font-size: 13px; text-transform: uppercase; letter-spacing: 2px; font-weight: 500; color: #111; margin-right: 15px; transition: all 0.4s ease; }
.btn-minimal-arrow .arrow-line { position: relative; width: 20px; height: 1px; background-color: #111; transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94); }
.btn-minimal-arrow .arrow-line::after { content: ''; position: absolute; right: 0; top: -3px; width: 7px; height: 7px; border-right: 1px solid #111; border-top: 1px solid #111; transform: rotate(45deg); transition: all 0.4s ease; }
.btn-minimal-arrow:hover .text { color: #888; letter-spacing: 3px; }
.btn-minimal-arrow:hover .arrow-line { width: 60px; background-color: #888; }
.btn-minimal-arrow:hover .arrow-line::after { border-color: #888; }
.text-end .btn-minimal-arrow { flex-direction: row-reverse; }
.text-end .btn-minimal-arrow .text { margin-right: 0; margin-left: 15px; }
.text-end .btn-minimal-arrow .arrow-line { transform: rotate(180deg); }
.text-end .btn-minimal-arrow:hover .arrow-line { width: 60px; }
.art-desc { display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; transition: all 0.5s ease; }
.art-desc.expanded { -webkit-line-clamp: unset; }
.btn-read-more { background: none; border: none; color: #888; font-size: 0.8rem; cursor: pointer; text-decoration: underline; }
.image-wrapper { position: relative; overflow: hidden; }
.interaction-overlay { position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.4); display: flex; justify-content: center; align-items: center; opacity: 0; transition: 0.3s; }
.image-wrapper:hover .interaction-overlay { opacity: 1; }
.stats-group { color: #fff; font-size: 1.5rem; display: flex; gap: 20px; }
.artworks-page { padding-top: 120px; padding-bottom: 80px; background-color: #fcfcfc; font-family: 'Inter', sans-serif; overflow-x: hidden; }
.page-header { margin-bottom: 80px; padding: 0 20px; }
.sub-title { display: block; font-size: 13px; text-transform: uppercase; letter-spacing: 4px; color: #888; margin-bottom: 15px; }
.main-title { font-family: 'Playfair Display', serif; font-size: 3.5rem; color: #111; font-style: italic; margin-bottom: 20px; }
.header-line { width: 60px; height: 2px; background-color: #111; margin: 0 auto; }
.artwork-item { margin-bottom: 120px; }
.image-wrapper {
  position: relative;
  width: 100%;
  height: 500px;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0,0,0,0.4);
  border-radius: 2px; cursor: pointer; }
.artwork-img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.8s cubic-bezier(0.25, 0.46, 0.45, 0.94); }
.image-wrapper:hover .artwork-img { transform: scale(1.05); }
.interaction-overlay { position: absolute; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.1); opacity: 0; transition: opacity 0.3s ease; display: flex; flex-direction: column; justify-content: space-between; padding: 20px; }
.image-wrapper:hover .interaction-overlay { opacity: 1; }
.stats-group { display: flex; justify-content: flex-end; }
.stat-item { background: rgba(255,255,255,0.9); padding: 5px 12px; border-radius: 20px; display: flex; align-items: center; gap: 6px; font-size: 12px; font-weight: 600; color: #333; }
.content-inner { padding: 40px; width: 100%; }
.text-end { text-align: right; }
.text-start { text-align: left; }
.art-category { display: inline-block; font-family: 'Inter', sans-serif; font-size: 12px; text-transform: uppercase; letter-spacing: 2px; color: #999; margin-bottom: 15px; border-bottom: 1px solid #ddd; padding-bottom: 5px; }
.art-title { font-family: 'Playfair Display', serif; font-size: 2.5rem; color: #222; margin-bottom: 10px; }
.artist-name { font-size: 14px; font-style: italic; color: #666; margin-bottom: 25px; }
.btn-detail { background: none; border: none; border-bottom: 1px solid #111; padding: 0 0 5px 0; font-family: 'Inter', sans-serif; font-size: 14px; text-transform: uppercase; letter-spacing: 1px; cursor: pointer; transition: all 0.3s; }
.btn-detail:hover { color: #666; border-bottom-color: #666; letter-spacing: 2px; }
.load-more-container { margin-top: 50px; padding-bottom: 50px; }
.btn-load-more { background: transparent; border: 1px solid #ddd; padding: 15px 40px; font-family: 'Inter', sans-serif; font-size: 14px; text-transform: uppercase; letter-spacing: 2px; color: #555; cursor: pointer; transition: all 0.4s ease; border-radius: 50px; display: inline-flex; align-items: center; gap: 10px; }
.btn-load-more .icon { font-size: 16px; transition: transform 0.3s; }
.btn-load-more:hover { border-color: #000; color: #000; background-color: #fff; box-shadow: 0 5px 15px rgba(0,0,0,0.05); }
.btn-load-more:hover .icon { transform: translateY(3px); }
.reveal-element { opacity: 0; transition: all 1s cubic-bezier(0.25, 0.46, 0.45, 0.94); }
.reveal-up { transform: translateY(60px); }
.reveal-element.active { opacity: 1; transform: translateY(0); }
@media (max-width: 991px) {
  .main-title { font-size: 2.5rem; }
  .image-wrapper { height: 400px; }
  .flex-row-reverse { flex-direction: row !important; }
  .artwork-item { flex-direction: column !important; margin-bottom: 80px; }
  .artwork-image-col { order: -1; margin-bottom: 20px; }
  .text-end, .text-start { text-align: left !important; }
  .content-inner { padding: 0 10px; }
  .interaction-overlay { opacity: 1; background: transparent; padding: 10px; }
  .icon-btn { width: 35px; height: 35px; background: rgba(255,255,255,0.9); }
}
</style>