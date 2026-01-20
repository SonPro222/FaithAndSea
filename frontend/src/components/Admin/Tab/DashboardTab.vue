<template>
  <div class="dashboard-view reveal-up">
    <div class="stats-cards">
      <div class="card highlight">
        <h3>Tổng Lượt Xem</h3>
        <div class="num">{{ formatNumber(stats.totalViews || 0) }}</div>
        <div class="sub">Toàn hệ thống</div>
      </div>

      <div class="card">
        <h3>Tổng Tác Phẩm</h3>
        <div class="num">{{ stats.totalArtworks }}</div>
        <div class="sub">Đang hiển thị</div>
      </div>

      <div class="card">
        <h3>Tổng Người Dùng</h3>
        <div class="num">{{ usersCount }}</div>
        <div class="sub">Thành viên</div>
      </div>
    </div>

    <div class="row mt-4">
      <div class="col-md-6">
        <div class="card p-0 h-100">
          <div class="card-header d-flex justify-content-between align-items-center p-3 border-bottom-0">
            <div class="d-flex align-items-center gap-2">
              <h5 class="m-0 fw-bold text-dark">🔥 Top Lan Tỏa</h5>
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
            <h5 class="m-0 fw-bold text-dark">🎨 Danh Sách Tác Phẩm</h5>

            <div class="search-wrapper">
              <span class="search-icon">🔍</span>
              <input
                  v-model="searchQuery"
                  type="text"
                  class="search-input"
                  placeholder="Tìm tác phẩm..."
              >
            </div>
          </div>

          <div class="custom-scrollbar" style="max-height: 400px; overflow-y: auto;">
            <table class="modern-table">
              <thead>
              <tr>
                <th width="60">ID</th>
                <th>Tên Tác Phẩm</th>
                <th class="text-end">Giá trị</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="art in filteredArtworks" :key="art.id">
                <td class="text-muted">#{{ art.id }}</td>
                <td class="fw-500">{{ art.title }}</td>
                <td class="text-end">
                  <span class="view-count">{{ art.categoryName || 'General' }}</span>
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

// --- State Definitions ---
const stats = ref({ totalViews: 0, totalArtworks: 0 });
const usersCount = ref(0);
const shareReport = ref([]);
const artworks = ref([]);
const searchQuery = ref('');

// --- Helper Functions ---
const formatNumber = (n: number) => new Intl.NumberFormat('vi-VN').format(n);

// --- Computed Property ---
const filteredArtworks = computed(() => {
  if (!searchQuery.value) return artworks.value;
  const lowerQuery = searchQuery.value.toLowerCase();
  return artworks.value.filter((art: any) =>
      art.title?.toLowerCase().includes(lowerQuery)
  );
});

// --- Lifecycle Hook ---
onMounted(async () => {
  try {
    // Gọi song song các API để tối ưu tốc độ
    const [resTotalViews, resUsers, resShares, resArts] = await Promise.all([

      // 1. [QUAN TRỌNG] Gọi vào API Admin Stats mới
      axios.get('/api/admin/stats/views/total'),

      // 2. Lấy danh sách User (Admin)
      axios.get('/api/admin/users'),

      // 3. Lấy báo cáo Share (Admin)
      axios.get('/api/admin/shares/report'),

      // 4. Lấy danh sách Artworks (API Public)
      axios.get('/api/artworks')
    ]);

    // --- Gán dữ liệu ---

    // Stats View (Nếu null thì về 0)
    stats.value.totalViews = resTotalViews.data || 0;

    // Stats Users
    usersCount.value = resUsers.data.length;

    // Report Shares
    shareReport.value = resShares.data;

    // List Artworks & Count
    artworks.value = resArts.data;
    stats.value.totalArtworks = resArts.data.length;

  } catch (e) {
    console.error("Dashboard Loading Error:", e);
    // Nếu lỗi 403 tức là chưa có quyền Admin
    if (axios.isAxiosError(e) && e.response?.status === 403) {
      alert("Bạn không có quyền truy cập thống kê này (Yêu cầu quyền ADMIN)!");
    }
  }
});
</script>

<style scoped>
/* --- Layout & General --- */
.dashboard-view { padding-bottom: 30px; animation: fadeUp 0.5s ease; }
@keyframes fadeUp { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

.row { display: flex; gap: 20px; flex-wrap: wrap; }
.col-md-6 { flex: 1; min-width: 300px; }
.mt-4 { margin-top: 1.5rem; }
.h-100 { height: 100%; }

/* --- Stats Cards --- */
.stats-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; }
.card { background: #fff; padding: 20px; border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.02); border: 1px solid #f1f3f5; transition: all 0.3s ease; }
.card:hover { transform: translateY(-3px); box-shadow: 0 8px 25px rgba(0,0,0,0.05); }

.card h3 { margin: 0 0 10px; font-size: 11px; font-weight: 700; text-transform: uppercase; color: #95a5a6; letter-spacing: 0.5px; }
.card .num { font-size: 28px; font-weight: 800; color: #2c3e50; line-height: 1.2; }
.card .sub { font-size: 12px; color: #bdc3c7; margin-top: 5px; font-weight: 500; }

/* Highlight Card Style */
.card.highlight { background: linear-gradient(135deg, #3498db, #2980b9); border: none; }
.card.highlight h3 { color: rgba(255,255,255,0.7); }
.card.highlight .num { color: #fff; text-shadow: 0 2px 4px rgba(0,0,0,0.1); }
.card.highlight .sub { color: rgba(255,255,255,0.8); }

/* --- Headers & Typography --- */
.card-header { background: transparent; padding: 20px 24px; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #f8f9fa; }
.text-dark { color: #2c3e50; font-size: 16px; letter-spacing: -0.3px; }
.fw-bold { font-weight: 700; }
.fw-500 { font-weight: 600; color: #34495e; }
.text-muted { color: #95a5a6; font-size: 13px; }

/* --- Badges --- */
.share-badge {
  background: #ebf5fb; color: #2980b9;
  padding: 5px 12px; border-radius: 30px;
  font-weight: 700; font-size: 12px;
  display: inline-block; min-width: 30px; text-align: center;
}

.view-count { font-weight: 600; color: #7f8c8d; font-size: 12px; background: #ecf0f1; padding: 4px 10px; border-radius: 6px; }

/* --- Search Box --- */
.search-wrapper { position: relative; width: 180px; }
.search-icon { position: absolute; left: 12px; top: 50%; transform: translateY(-50%); font-size: 12px; color: #bdc3c7; }
.search-input {
  width: 100%; padding: 8px 12px 8px 34px;
  border: 1px solid #ecf0f1; border-radius: 8px;
  font-size: 13px; outline: none; background: #fdfdfd;
  transition: all 0.2s;
}
.search-input:focus { border-color: #3498db; background: #fff; box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1); }

/* --- Modern Table --- */
.table-responsive { width: 100%; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table th {
  background: #fafafa; color: #7f8c8d;
  font-size: 11px; font-weight: 700; text-transform: uppercase;
  padding: 14px 24px; border-bottom: 1px solid #ecf0f1;
  letter-spacing: 0.5px; position: sticky; top: 0; z-index: 10;
}
.modern-table td {
  padding: 16px 24px; border-bottom: 1px solid #f5f6fa;
  font-size: 13px; vertical-align: middle; transition: background 0.2s;
}
.modern-table tr:hover td { background-color: #fcfeff; }
.text-truncate { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

/* --- Scrollbar --- */
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #dcdde1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #bdc3c7; }
</style>