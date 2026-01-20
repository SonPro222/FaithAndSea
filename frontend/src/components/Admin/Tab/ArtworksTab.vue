<template>
  <div class="view-container reveal-up">

    <div class="view-header-modern">
      <div class="view-info">
        <h2 class="title">
          <span v-if="viewMode === 'list'">Quản Lý Tác Phẩm</span>
          <span v-else class="text-primary cursor-pointer" @click="goBack">
            Tác Phẩm: {{ selectedArt?.title }}
          </span>
        </h2>
        <p class="subtitle" v-if="viewMode === 'list'">
          Tổng số <b>{{ artworks.length }}</b> tác phẩm nghệ thuật
        </p>
        <p class="subtitle" v-else>
          Danh sách bài viết liên quan
        </p>
      </div>

      <div class="header-actions">
        <button v-if="viewMode === 'details'" class="btn-back" @click="goBack">
          ← Quay Lại
        </button>

        <div class="filters-bar" v-if="viewMode === 'list'">
          <div class="search-wrapper">
            <span class="search-icon">🔍</span>
            <input
                v-model="searchInput"
                @input="handleSearch"
                type="text"
                class="search-input"
                placeholder="Tìm tác phẩm..."
            >
          </div>

          <select v-model="filterArtist" class="filter-select">
            <option :value="null">-- Tất cả Họa Sĩ --</option>
            <option v-for="a in artists" :key="a.id" :value="a.id">{{ a.name }}</option>
          </select>

          <select v-model="filterCollection" class="filter-select">
            <option :value="null">-- Tất cả BST --</option>
            <option v-for="c in collections" :key="c.id" :value="c.id">{{ c.title }}</option>
          </select>
        </div>

        <button v-if="viewMode === 'list'" class="btn-create-new" @click="openModal('create')">
          + Thêm Tác Phẩm
        </button>
        <button v-if="viewMode === 'details'" class="btn-create-new" @click="openPostModal('create')">
          + Viết Bài Mới
        </button>
      </div>
    </div>

    <div v-if="viewMode === 'list'" class="artworks-grid-wrapper">
      <div class="artworks-grid">
        <div v-if="loading" class="col-12 text-center py-5 text-muted">
          <div class="spinner"></div> Đang tải dữ liệu...
        </div>

        <div v-else v-for="art in paginatedArtworks" :key="art.id" class="art-card">
          <div class="card-thumb" @click="viewPosts(art)">
            <img :src="art.imageUrl || 'https://via.placeholder.com/300x200'" loading="lazy">
            <div class="card-overlay">
              <span>Xem Bài Viết →</span>
            </div>
          </div>

          <div class="card-body">
            <h4 class="card-title" :title="art.title">{{ art.title }}</h4>

            <div class="art-meta">
              <span class="meta-item">{{ art.medium || 'N/A' }}</span>
              <span class="dot">•</span>
              <span class="meta-item">{{ art.widthCm }}x{{ art.heightCm }}cm</span> </div>

            <div class="tags-container">
            <span class="badge-tag artist" v-if="getArtistName(art.artistId)">
              🎨 {{ getArtistName(art.artistId) }}
            </span>
              <span class="badge-tag collection" v-if="art.collectionId">
              📂 BST #{{ art.collectionId }}
            </span>
              <span class="badge-tag hero" v-if="art.heroDisplayOrder && art.heroDisplayOrder > 0">
                  ⭐ Slide #{{ art.heroDisplayOrder }}
                   </span>

            </div>

            <div class="card-footer-actions">
              <button class="btn-icon edit" @click="openModal('edit', art)">✎</button>
              <button class="btn-icon delete" @click="deleteItem(art.id)">×</button>
            </div>
          </div>
        </div>

        <div v-if="!loading && filteredArtworks.length === 0" class="col-12 text-center py-5 text-muted" style="grid-column: 1/-1;">
          Không tìm thấy kết quả phù hợp.
        </div>
      </div>

      <div v-if="!loading && filteredArtworks.length > itemsPerPage" class="pagination-actions">

        <button v-if="hasMoreItems" class="btn-load-more" @click="loadMore">
          Xem thêm ({{ remainingItems }}) ↓
        </button>

        <button v-if="displayLimit > itemsPerPage" class="btn-collapse" @click="collapseList">
          Thu gọn ↑
        </button>

      </div>
    </div>

    <div v-if="viewMode === 'details'" class="card-box reveal-up">
      <div class="table-responsive">
        <table class="modern-table">
          <thead>
          <tr>
            <th width="60">ID</th>
            <th>Tiêu Đề Bài Viết</th>
            <th>Trạng Thái</th>
            <th>Lượt Xem</th>
            <th class="text-end">Thao Tác</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="p in posts" :key="p.id">
            <td class="text-muted">#{{ p.id }}</td>
            <td class="fw-500">{{ p.title }}</td>
            <td>
                <span class="status-badge"
                      :class="p.status === 'PUBLISHED' ? 'status-active' : 'status-draft'">
                  {{ p.status === 'PUBLISHED' ? 'Công Khai' : 'Bản Nháp' }}
                </span>
            </td>
            <td>{{ p.viewCount || 0 }}</td>
            <td class="text-end">
              <button class="btn-icon edit" @click="openPostModal('edit', p)">✎</button>
              <button class="btn-icon delete" @click="deletePost(p.id)">×</button>
            </td>
          </tr>
          <tr v-if="posts.length === 0">
            <td colspan="5" class="text-center py-5 text-muted">Chưa có bài viết nào về tác phẩm này.</td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="showModal" class="modal-backdrop" @click.self="closeModal">
      <div class="modal-panel reveal-up">
        <div class="modal-header">
          <h3>{{ modalMode === 'create' ? 'Thêm Mới' : 'Cập Nhật' }} Tác Phẩm</h3>
          <button class="btn-close" @click="closeModal">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveData">
            <div class="form-group">
              <label>Tên Tác Phẩm <span class="text-danger">*</span></label>
              <input v-model="formData.title" class="form-control" required>
            </div>

            <div class="form-group">
              <label>Hình Ảnh (URL) <span class="text-danger">*</span></label>
              <div class="input-with-preview">
                <input v-model="formData.imageUrl" class="form-control" required>
                <img v-if="formData.imageUrl" :src="formData.imageUrl" class="preview-img">
              </div>
            </div>

            <div class="form-group">
              <label>Mô Tả</label>
              <textarea v-model="formData.description" class="form-control" rows="3"></textarea>
            </div>

            <div class="row">
              <div class="col-6 form-group">
                <label>Họa Sĩ <span class="text-danger">*</span></label>
                <select v-model="formData.artistId" class="form-control" required>
                  <option v-for="a in artists" :key="a.id" :value="a.id">{{ a.name }}</option>
                </select>
              </div>
              <div class="col-6 form-group">
                <label>Bộ Sưu Tập</label>
                <select v-model="formData.collectionId" class="form-control">
                  <option :value="null">-- Không thuộc BST --</option>
                  <option v-for="c in collections" :key="c.id" :value="c.id">{{ c.title }}</option>
                </select>
              </div>
            </div>

            <div class="row">
              <div class="col-6 form-group">
                <label>Chất Liệu</label>
                <input v-model="formData.material" class="form-control" placeholder="Vd: Canvas">
              </div>
              <div class="col-6 form-group">
                <label>Loại/Màu</label>
                <input v-model="formData.medium" class="form-control" placeholder="Vd: Oil">
              </div>
            </div>

            <div class="row">
              <div class="col-4 form-group">
                <label>Rộng (cm)</label>
                <input v-model="formData.widthCm" type="number" step="0.1" class="form-control">
              </div>
              <div class="col-4 form-group">
                <label>Cao (cm)</label>
                <input v-model="formData.heightCm" type="number" step="0.1" class="form-control">
              </div>
              <div class="col-4 form-group">
                <label>Dày (cm)</label>
                <input v-model="formData.depthCm" type="number" step="0.1" class="form-control">
              </div>
            </div>
            <div class="form-group">
              <label>Năm Sáng Tác</label>
              <input v-model="formData.yearCreated" type="number" class="form-control">
            </div>
            <div class="form-group bg-light p-3 rounded mb-3 border">
              <div class="d-flex justify-content-between align-items-center mb-2">
                <label class="mb-0 fw-bold">Hiển thị trên Hero Slide?</label>

                <div class="form-check form-switch">
                  <input
                      class="form-check-input"
                      type="checkbox"
                      v-model="isHeroEnabled"
                  >
                </div>
              </div>

              <div v-if="isHeroEnabled">
                <label class="small text-muted">Thứ tự ưu tiên (Số nhỏ hiện trước):</label>
                <input
                    v-model.number="formData.heroDisplayOrder"
                    type="number"
                    class="form-control form-control-sm"
                    min="1"
                    placeholder="Nhập số thứ tự (Vd: 1, 2, 3...)"
                >
              </div>
              <div v-else class="small text-muted fst-italic">
                Tác phẩm này sẽ không xuất hiện trên slide trang chủ.
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn-cancel" @click="closeModal">Hủy</button>
              <button type="submit" class="btn-save">Lưu Dữ Liệu</button>
            </div>

          </form>
        </div>
      </div>
    </div>

    <div v-if="showPostModal" class="modal-backdrop" @click.self="closePostModal">
      <div class="modal-panel modal-lg reveal-up">
        <div class="modal-header">
          <h3>{{ postModalMode === 'create' ? 'Viết Bài Mới' : 'Sửa Bài Viết' }}</h3>
          <button class="btn-close" @click="closePostModal">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="savePost">
            <div class="form-group">
              <label>Tiêu Đề Bài Viết <span class="text-danger">*</span></label>
              <input v-model="formPost.title" class="form-control" required>
            </div>

            <div class="form-group">
              <label>Nội Dung</label>
              <textarea v-model="formPost.content" class="form-control" rows="8"></textarea>
            </div>

            <div class="form-group bg-light p-3 rounded">
              <label class="mb-1 fw-bold">Đang viết cho tác phẩm:</label>
              <div class="text-primary">{{ selectedArt?.title }}</div>
            </div>

            <div class="row">
              <div class="col-6 form-group">
                <label>Trạng Thái</label>
                <select v-model="formPost.status" class="form-control">
                  <option value="DRAFT">Bản Nháp (Draft)</option>
                  <option value="PUBLISHED">Công Khai (Published)</option>
                </select>
              </div>
              <div class="col-6 form-group">
                <label>Người Tạo (User ID)</label>
                <input v-model="formPost.createdBy" type="number" class="form-control" required>
              </div>
            </div>

            <div class="modal-footer">
              <button type="button" class="btn-cancel" @click="closePostModal">Hủy</button>
              <button type="submit" class="btn-save">Lưu Bài Viết</button>
            </div>
          </form>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
/* --- 1. Imports --- */
import axios from 'axios';
import { ref, onMounted, computed, watch } from 'vue'; // THÊM watch

/* --- 2. Interfaces --- */
interface Artist { id: number; name: string; }
interface Collection { id: number; title: string; }
interface Artwork {
  id?: number;
  title: string;
  imageUrl: string;
  artistId: number;
  collectionId: number | null;
  medium?: string;
  material?: string;
  widthCm?: number;
  heightCm?: number;
  depthCm?: number;
  yearCreated?: number;
  description?: string;
  heroDisplayOrder?: number;
}
interface Post {
  id?: number;
  title: string;
  content: string;
  status: string;
  artworkId?: number;
  createdBy: number;
  viewCount?: number;
}

/* --- 3. State & Configuration --- */
const viewMode = ref<'list' | 'details'>('list');
const loading = ref(false);

// PAGINATION CONFIG
const itemsPerPage = 9;
const displayLimit = ref(itemsPerPage);

const searchInput = ref('');
let searchTimeout: any = null;
let debounceTimer: ReturnType<typeof setTimeout>;
// Data Lists
const artworks = ref<Artwork[]>([]);
const posts = ref<Post[]>([]);
const artists = ref<Artist[]>([]);
const collections = ref<Collection[]>([]);

// Selection
const selectedArt = ref<Artwork | null>(null);

// Filters
const searchQuery = ref('');
const filterArtist = ref<number | null>(null);
const filterCollection = ref<number | null>(null);

// Modals State
const showModal = ref(false);
const showPostModal = ref(false);
const modalMode = ref('create');
const postModalMode = ref('create');

// Forms Data
const formData = ref<Partial<Artwork>>({});
const formPost = ref<Partial<Post>>({});
const handleSearch = () => {
  if (searchTimeout) clearTimeout(searchTimeout);
  clearTimeout(debounceTimer);
  debounceTimer = setTimeout(() => {
    searchQuery.value = searchInput.value;
  }, 300);
};

/* --- 4. Computed Properties --- */
const filteredArtworks = computed(() => {
  let result = artworks.value;

  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase();
    result = result.filter(a => a.title.toLowerCase().includes(q));
  }
  if (filterArtist.value) {
    result = result.filter(a => a.artistId === filterArtist.value);
  }
  if (filterCollection.value) {
    result = result.filter(a => a.collectionId === filterCollection.value);
  }
  return result;
});

// NEW: Cắt danh sách để chỉ hiển thị số lượng cho phép
const paginatedArtworks = computed(() => {
  return filteredArtworks.value.slice(0, displayLimit.value);
});

// NEW: Kiểm tra còn item để load không
const hasMoreItems = computed(() => {
  return displayLimit.value < filteredArtworks.value.length;
});

// NEW: Đếm số lượng còn lại
const remainingItems = computed(() => {
  return filteredArtworks.value.length - displayLimit.value;
});

/* --- 5. Pagination Actions --- */
const loadMore = () => {
  displayLimit.value += itemsPerPage;
};

const collapseList = () => {
  displayLimit.value = itemsPerPage;
  // Scroll nhẹ về đầu danh sách nếu muốn
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

// Reset phân trang khi filter thay đổi
watch([searchQuery, filterArtist, filterCollection], () => {
  displayLimit.value = itemsPerPage;
});

/* --- 6. API Actions (HTTP Requests) --- */
const fetchData = async () => {
  loading.value = true;
  try {
    const [resArt, resArtist, resColl] = await Promise.all([
      axios.get('/api/artworks'),
      axios.get('/api/artists'),
      axios.get('/api/collections')
    ]);
    artworks.value = resArt.data;
    artists.value = resArtist.data;
    collections.value = resColl.data;
  } catch(e) { console.error("Lỗi tải data:", e); }
  finally { loading.value = false; }
};

// ... Các hàm CRUD giữ nguyên ...
const saveData = async () => {
  try {
    const payload = {
      ...formData.value,
      collectionId: formData.value.collectionId || null,
      heroDisplayOrder: formData.value.heroDisplayOrder || 0
    };

    if (modalMode.value === 'create') {
      await axios.post('/api/admin/artworks', payload);
    } else {
      await axios.put(`/api/admin/artworks/${formData.value.id}`, payload);
    }
    alert("Lưu tác phẩm thành công!");
    closeModal();
    fetchData();
  } catch(e) { console.error(e); alert("Lỗi lưu dữ liệu tác phẩm."); }
};

const deleteItem = async (id: number) => {
  if(confirm("Xóa tác phẩm này? (Hành động này không thể hoàn tác)")) {
    try {
      await axios.delete(`/api/admin/artworks/${id}`);
      fetchData();
    }
    catch(e) { alert("Không thể xóa (Có thể do ràng buộc dữ liệu)."); }
  }
};

const viewPosts = async (art: Artwork) => {
  selectedArt.value = art;
  loading.value = true;
  try {
    const res = await axios.get('/api/posts');
    posts.value = res.data.filter((p: any) => p.artworkId === art.id);
    viewMode.value = 'details';
  } catch(e) { alert("Lỗi tải bài viết"); }
  finally { loading.value = false; }
};

const savePost = async () => {
  try {
    const payload = { ...formPost.value, artwork: { id: selectedArt.value?.id } };
    if (postModalMode.value === 'create') {
      await axios.post('/api/admin/posts', payload);
    } else {
      await axios.put(`/api/admin/posts/${payload.id}`, payload);
    }
    alert("Lưu bài viết thành công!");
    closePostModal();
    if (selectedArt.value) viewPosts(selectedArt.value);
  } catch(e) { console.error(e); alert("Lỗi lưu bài viết."); }
};

const deletePost = async (id: number) => {
  if(confirm("Xóa bài viết này?")) {
    try {
      await axios.delete(`/api/admin/posts/${id}`);
      if (selectedArt.value) viewPosts(selectedArt.value);
    }
    catch(e) { alert("Lỗi xóa bài viết."); }
  }
};

/* --- 7. UI & Helper Methods --- */
const getArtistName = (id: number) => {
  const artist = artists.value.find(a => a.id === id);
  return artist ? artist.name : '';
};
const goBack = () => { viewMode.value = 'list'; fetchData(); };
const isHeroEnabled = computed({
  get: () => (formData.value.heroDisplayOrder || 0) > 0,
  set: (val: boolean) => {
    if (val) {
      const currentOrder = formData.value.heroDisplayOrder;
      formData.value.heroDisplayOrder = (currentOrder && currentOrder > 0) ? currentOrder : 1;
    } else {
      formData.value.heroDisplayOrder = 0;
    }
  }
});
const openModal = (mode: string, item: any = null) => {
  modalMode.value = mode;
  if (mode === 'edit') {
    formData.value = { ...item, heroDisplayOrder: item.heroDisplayOrder ?? 0 };
  } else {
    formData.value = {
      title: '', imageUrl: '', yearCreated: 2024, artistId: null as any, collectionId: null,
      widthCm: undefined, heightCm: undefined, depthCm: undefined, material: '', medium: '', description: '',
      heroDisplayOrder: 0
    };
  }
  showModal.value = true;
};
const closeModal = () => showModal.value = false;
const openPostModal = (mode: string, item: any = null) => {
  postModalMode.value = mode;
  if (mode === 'edit') formPost.value = { ...item };
  else formPost.value = { title: '', content: '', status: 'DRAFT', createdBy: 1 };
  showPostModal.value = true;
};
const closePostModal = () => showPostModal.value = false;

onMounted(() => { fetchData(); });
</script>

<style scoped>
/* --- Layout --- */
.view-header-modern { display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px; flex-wrap: wrap; gap: 15px; }
.title { font-size: 24px; font-weight: 700; color: #1e293b; margin: 0; }
.text-primary { color: #0052cc; }
.cursor-pointer { cursor: pointer; }
.subtitle { font-size: 14px; color: #64748b; margin: 5px 0 0; }
.header-actions { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }

/* Filter Bar */
.filters-bar { display: flex; gap: 10px; align-items: center; background: #f8fafc; padding: 5px; border-radius: 8px; border: 1px solid #e2e8f0; }
.search-wrapper { position: relative; width: 200px; }
.search-icon { position: absolute; left: 10px; top: 50%; transform: translateY(-50%); color: #94a3b8; font-size: 13px; }
.search-input { width: 100%; padding: 6px 10px 6px 30px; border: 1px solid #cbd5e1; border-radius: 6px; outline: none; font-size: 13px; }
.filter-select { padding: 6px 10px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 13px; outline: none; background: #fff; max-width: 150px; }

/* Buttons */
.btn-create-new { background: #0052cc; color: #fff; border: none; padding: 8px 16px; border-radius: 8px; font-weight: 600; font-size: 13px; cursor: pointer; transition: 0.2s; white-space: nowrap; }
.btn-create-new:hover { background: #0747a6; }
.btn-back { background: #fff; border: 1px solid #e2e8f0; color: #64748b; padding: 8px 16px; border-radius: 8px; cursor: pointer; font-weight: 500; font-size: 13px; }

/* --- Grid Layout & Pagination --- */
.artworks-grid-wrapper {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.artworks-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
  min-height: 300px;
}

/* Pagination Buttons Styling */
.pagination-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-bottom: 20px;
}

.btn-load-more, .btn-collapse {
  padding: 8px 24px;
  border-radius: 30px; /* Bo tròn thanh mảnh */
  border: 1px solid #cbd5e1;
  background: white;
  color: #475569;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
  display: flex;
  align-items: center;
  gap: 6px;
}

.btn-load-more:hover, .btn-collapse:hover {
  border-color: #0052cc;
  color: #0052cc;
  background: #f0f7ff;
  transform: translateY(-1px);
}

.art-card { background: #fff;
  border-radius: 12px;
  border: 1px solid #f1f5f9;
  overflow: hidden;
  transition: transform 0.2s;
  display: flex; flex-direction: column;
  will-change: transform;
  contain: layout paint;}
.art-card:hover { transform: translateY(-3px); box-shadow: 0 10px 20px rgba(0,0,0,0.05); }

.card-thumb {
  width: 100%;
  aspect-ratio: 3 / 2;
  background: #f1f5f9;
  overflow: hidden;
  position: relative;
  cursor: pointer;
  contain: content;
}

.card-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
  display: block;
}
.card-thumb:hover img { transform: scale(1.05); }
.card-overlay { position: absolute; inset: 0; background: rgba(0,0,0,0.4); display: flex; justify-content: center; align-items: center; opacity: 0; transition: 0.2s; }
.card-thumb:hover .card-overlay { opacity: 1; }
.card-overlay span { color: #fff; font-weight: 600; border: 1px solid #fff; padding: 6px 12px; border-radius: 20px; font-size: 12px; }

.card-body { padding: 12px; flex: 1; display: flex; flex-direction: column; }
.card-title { font-size: 15px; font-weight: 600; color: #1e293b; margin: 0 0 5px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.art-meta { font-size: 12px; color: #64748b; margin-bottom: 10px; display: flex; align-items: center; gap: 5px; }
.dot { font-size: 8px; color: #cbd5e1; }

.tags-container { display: flex; gap: 5px; flex-wrap: wrap; margin-bottom: 10px; }
.badge-tag { font-size: 10px; padding: 2px 6px; border-radius: 4px; font-weight: 500; }
.badge-tag.artist { background: #e0f2fe; color: #0284c7; }
.badge-tag.collection { background: #dcfce7; color: #166534; }

.card-footer-actions { margin-top: auto; border-top: 1px solid #f1f5f9; padding-top: 10px; display: flex; justify-content: flex-end; gap: 8px; }
.btn-icon { width: 28px; height: 28px; border: none; background: transparent; cursor: pointer; border-radius: 4px; display: flex; align-items: center; justify-content: center; transition: 0.2s; }
.btn-icon.edit:hover { background: #eff6ff; color: #2563eb; }
.btn-icon.delete:hover { background: #fef2f2; color: #dc2626; }

/* --- Table (Details) --- */
.card-box { background: #fff; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f1f5f9; overflow: hidden; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table th { background: #f8fafc; color: #64748b; font-weight: 600; font-size: 12px; padding: 12px 20px; border-bottom: 1px solid #e2e8f0; text-transform: uppercase; }
.modern-table td { padding: 14px 20px; border-bottom: 1px solid #f1f5f9; vertical-align: middle; }
.status-badge { padding: 4px 8px; border-radius: 12px; font-size: 11px; font-weight: 600; }
.status-active { background: #dcfce7; color: #166534; }
.status-draft { background: #f1f5f9; color: #64748b; }

/* Modal */
.modal-backdrop { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(15, 23, 42, 0.6); z-index: 1000; display: flex; justify-content: center; align-items: center; backdrop-filter: blur(4px); }
.modal-panel { background: #fff; width: 500px; max-width: 90%; border-radius: 12px; overflow: hidden; display: flex; flex-direction: column; max-height: 90vh; }
.modal-lg { width: 700px; }
.modal-header { padding: 16px 20px; border-bottom: 1px solid #e2e8f0; display: flex; justify-content: space-between; align-items: center; }
.modal-body { padding: 20px; overflow-y: auto; }
.form-group { margin-bottom: 15px; }
.form-group label { display: block; margin-bottom: 5px; font-weight: 600; font-size: 13px; color: #475569; }
.form-control { width: 100%; padding: 8px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 14px; outline: none; }
.form-control:focus { border-color: #0052cc; }
.input-with-preview { display: flex; gap: 10px; align-items: center; }
.preview-img { width: 40px; height: 40px; border-radius: 4px; object-fit: cover; border: 1px solid #e2e8f0; }
.modal-footer { padding: 16px 20px; border-top: 1px solid #e2e8f0; background: #f8fafc; display: flex; justify-content: flex-end; gap: 10px; }
.btn-cancel { padding: 8px 16px; border: 1px solid #cbd5e1; background: #fff; border-radius: 6px; cursor: pointer; }
.btn-save { padding: 8px 16px; background: #0052cc; color: #fff; border: none; border-radius: 6px; cursor: pointer; }

/* Loading Spinner */
.spinner { width: 20px; height: 20px; border: 2px solid #e2e8f0; border-top-color: #3b82f6; border-radius: 50%; display: inline-block; animation: spin 1s linear infinite; vertical-align: middle; }
@keyframes spin { to { transform: rotate(360deg); } }
</style>