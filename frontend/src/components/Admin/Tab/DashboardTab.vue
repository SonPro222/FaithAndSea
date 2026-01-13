<template>
  <div class="dashboard-view reveal-up">
    <div class="stats-cards">
      <div class="card highlight">
        <h3>Tổng Lượt Xem (Artworks)</h3>
        <div class="num">{{ formatNumber(stats.totalViews) }}</div>
        <div class="sub">View Logs</div>
      </div>
      <div class="card">
        <h3>Tổng Tác Phẩm</h3>
        <div class="num">{{ stats.totalArtworks }}</div>
        <div class="sub">Hệ thống</div>
      </div>
      <div class="card">
        <h3>Tổng Người Dùng</h3>
        <div class="num">{{ usersCount }}</div>
        <div class="sub">Hệ thống</div>
      </div>
    </div>

    <div class="row mt-4">
      <div class="col-md-6">
        <div class="card p-0 h-100">
          <div class="card-header d-flex justify-content-between align-items-center p-3 border-bottom-0">
            <div class="d-flex align-items-center gap-2">
              <h5 class="m-0 fw-bold text-dark">🔥 Top Lan Tỏa</h5>
              <span class="badge-dev">Đang phát triển</span>
            </div>
          </div>
          <div class="table-responsive">
            <table class="modern-table">
              <thead>
              <tr>
                <th>Tên Tác Phẩm</th>
                <th class="text-end">Lượt Share</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="(item, idx) in shareReport" :key="idx">
                <td class="fw-500 text-truncate" style="max-width: 200px;">
                  {{ item.artworkTitle || 'Artwork #' + item.artworkId }}
                </td>
                <td class="text-end">
                  <span class="share-badge">{{ item.shareCount }}</span>
                </td>
              </tr>
              <tr v-if="shareReport.length === 0">
                <td colspan="2" class="text-center text-muted py-4">Chưa có dữ liệu share.</td>
              </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div class="col-md-6">
        <div class="card p-0 h-100">
          <div class="card-header d-flex justify-content-between align-items-center p-3 border-bottom-0">
            <h5 class="m-0 fw-bold text-dark">👁 Lượt Xem Chi Tiết</h5>

            <div class="search-wrapper">
              <span class="search-icon">🔍</span>
              <input
                  v-model="searchQuery"
                  type="text"
                  class="search-input"
                  placeholder="Tìm tác phẩm..."
                  @input="handleSearch"
              >
            </div>
          </div>

          <div class="custom-scrollbar" style="max-height: 400px; overflow-y: auto;">
            <table class="modern-table">
              <thead>
              <tr>
                <th width="60">ID</th>
                <th>Tên Tác Phẩm</th>
                <th class="text-end">Lượt Xem</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="art in filteredArtworks" :key="art.id">
                <td class="text-muted">#{{ art.id }}</td>
                <td class="fw-500">{{ art.title }}</td>
                <td class="text-end">
                  <span class="view-count">{{ formatNumber(art.viewCount || 0) }}</span>
                </td>
              </tr>
              <tr v-if="filteredArtworks.length === 0">
                <td colspan="3" class="text-center text-muted py-4">Không tìm thấy kết quả.</td>
              </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import axios from 'axios';
import { ref, onMounted, computed } from 'vue';

// State
const stats = ref({ totalViews: 0, totalArtworks: 0 });
const usersCount = ref(0);
const shareReport = ref([]);
const artworks = ref([]);
const searchQuery = ref('');

// Helper
const formatNumber = (n: number) => new Intl.NumberFormat('vi-VN').format(n);

// Search Logic (Tạm thời lọc Client, sau này em gắn API vào đây)
const handleSearch = () => {
  // Chỗ này để em gọi API tìm kiếm nếu muốn:
  // axios.get(`/api/artworks/search?q=${searchQuery.value}`)
  console.log("Searching for:", searchQuery.value);
};

// Computed để lọc tạm thời trên giao diện (Optional)
const filteredArtworks = computed(() => {
  if (!searchQuery.value) return artworks.value;
  return artworks.value.filter(art =>
      art.title.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

onMounted(async () => {
  try {
    // Gọi API song song cho nhanh
    const [resArts, resUsers, resShares] = await Promise.all([
      axios.get('/api/artworks'),
      axios.get('/api/admin/users'),
      axios.get('/api/shares/admin/report')
    ]);

    artworks.value = resArts.data;
    usersCount.value = resUsers.data.length;
    shareReport.value = resShares.data;

    // Tính toán lại stats
    stats.value.totalViews = artworks.value.reduce((sum, a) => sum + (a.viewCount || 0), 0);
    stats.value.totalArtworks = artworks.value.length;

  } catch (e) {
    console.error("Dashboard Error:", e);
  }
});
</script>

<style scoped>
/* --- Layout --- */
.dashboard-view { padding-bottom: 30px; }
.row { display: flex; gap: 20px; flex-wrap: wrap; }
.col-md-6 { flex: 1; min-width: 300px; }
.mt-4 { margin-top: 1.5rem; }
.h-100 { height: 100%; }

/* --- Stats Cards (Giữ nguyên style cũ của em) --- */
.stats-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; }
.card { background: #fff; padding: 20px; border-radius: 12px; box-shadow: 0 2px 10px rgba(0,0,0,0.03); border: 1px solid #f0f0f0; transition: transform 0.2s; }
.card:hover { transform: translateY(-2px); box-shadow: 0 5px 15px rgba(0,0,0,0.05); }
.card h3 { margin: 0 0 10px; font-size: 11px; font-weight: 700; text-transform: uppercase; color: #8898aa; letter-spacing: 0.5px; }
.card .num { font-size: 24px; font-weight: 700; color: #32325d; }
.card.highlight { background: linear-gradient(45deg, #0052cc, #2684ff); border: none; }
.card.highlight h3, .card.highlight .num, .card.highlight .sub { color: #fff; }

/* --- Headers & Typography --- */
.card-header { background: transparent; padding: 20px; display: flex; align-items: center; justify-content: space-between; }
.text-dark { color: #32325d; font-size: 16px; }
.text-muted { color: #8898aa; }
.fw-bold { font-weight: 700; }
.fw-500 { font-weight: 500; color: #32325d; }

/* --- Badges --- */
.badge-dev {
  background: #fff3cd; color: #856404;
  font-size: 10px; font-weight: 700; text-transform: uppercase;
  padding: 4px 8px; border-radius: 6px;
  border: 1px solid #ffeeba;
}

.share-badge {
  background: #e0f2fe; color: #0284c7;
  padding: 4px 10px; border-radius: 20px;
  font-weight: 600; font-size: 12px;
}

.view-count {
  font-weight: 700; color: #0052cc;
}

/* --- Search Box (Đẹp nhẹ nhàng) --- */
.search-wrapper { position: relative; width: 200px; }
.search-icon { position: absolute; left: 10px; top: 50%; transform: translateY(-50%); font-size: 12px; color: #aaa; }
.search-input {
  width: 100%;
  padding: 8px 10px 8px 30px;
  border: 1px solid #e9ecef;
  border-radius: 20px;
  font-size: 13px;
  outline: none;
  background: #f8f9fa;
  transition: all 0.3s ease;
}
.search-input:focus {
  background: #fff;
  border-color: #0052cc;
  box-shadow: 0 0 0 3px rgba(0, 82, 204, 0.1);
}

/* --- Modern Table Style --- */
.table-responsive { width: 100%; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table th {
  background: #f6f9fc;
  color: #8898aa;
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  padding: 12px 20px;
  border-bottom: 1px solid #e9ecef;
  letter-spacing: 0.5px;
}
.modern-table td {
  padding: 14px 20px;
  border-bottom: 1px solid #f0f0f0;
  font-size: 13px;
  vertical-align: middle;
}
.modern-table tr:last-child td { border-bottom: none; }
.modern-table tr:hover td { background-color: #fcfcfc; }

/* --- Scrollbar Custom --- */
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: #f1f1f1; border-radius: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #ccc; border-radius: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #aaa; }
</style>