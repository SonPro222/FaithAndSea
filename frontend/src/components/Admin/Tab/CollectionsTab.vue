<template>
  <div class="view-container reveal-up">

    <div class="view-header-modern">
      <div class="view-info">
        <h2 class="title">
          <span v-if="viewMode === 'list'">Quản Lý Bộ Sưu Tập</span>
          <span v-else class="text-primary cursor-pointer" @click="goBack">
            BST: {{ selectedCol?.title }}
          </span>
        </h2>
        <p class="subtitle" v-if="viewMode === 'list'">
          Hiện có <b>{{ collections.length }}</b> bộ sưu tập
        </p>
        <p class="subtitle" v-else>
          Danh sách <b>{{ artworks.length }}</b> tác phẩm
        </p>
      </div>

      <div class="header-actions">
        <button v-if="viewMode === 'details'" class="btn-back" @click="goBack">
          ← Quay Lại
        </button>

        <div class="search-wrapper" v-if="viewMode === 'list'">
          <span class="search-icon">🔍</span>
          <input v-model="searchQuery" type="text" class="search-input" placeholder="Tìm bộ sưu tập...">
        </div>

        <button v-if="viewMode === 'list'" class="btn-create-new" @click="openModal('create', null)">
          + Thêm BST Mới
        </button>
        <button v-if="viewMode === 'details'" class="btn-create-new" @click="openArtworkModal('create', null)">
          + Thêm Tác Phẩm
        </button>
      </div>
    </div>

    <div v-if="viewMode === 'list'" class="collections-grid">
      <div v-if="loading" class="col-12 text-center py-5 text-muted">Đang tải dữ liệu...</div>

      <div v-else v-for="col in filteredCollections" :key="col.id" class="collection-card">
        <div class="card-thumb" @click="viewArtworks(col)">
          <img :src="col.thumbnailUrl || 'https://via.placeholder.com/300x200'" loading="lazy">
          <div class="card-overlay">
            <span>Xem Chi Tiết →</span>
          </div>
        </div>
        <div class="card-body">
          <div class="d-flex justify-content-between align-items-start">
            <div>
              <h4 class="card-title" @click="viewArtworks(col)">{{ col.title }}</h4>
              <p class="card-desc">{{ col.description || 'Chưa có mô tả' }}</p>
            </div>
            <div class="dropdown">
              <button class="btn-icon" type="button" data-bs-toggle="dropdown">•••</button>
              <ul class="dropdown-menu dropdown-menu-end shadow-sm border-0">
                <li><a class="dropdown-item" href="#" @click.prevent="openModal('edit', col)">✎ Chỉnh Sửa</a></li>
                <li><a class="dropdown-item text-danger" href="#" @click.prevent="deleteItem(col.id)">× Xóa BST</a></li>
              </ul>
            </div>
          </div>
          <div class="card-meta">
            <span class="badge-id">#{{ col.id }}</span>
            <span class="date">{{ formatDate(col.createdAt) }}</span>
          </div>
        </div>
      </div>

      <div v-if="!loading && filteredCollections.length === 0" class="col-12 text-center py-5 text-muted">
        Không tìm thấy kết quả nào.
      </div>
    </div>

    <div v-if="viewMode === 'details'" class="card-box reveal-up">
      <div class="table-responsive">
        <table class="modern-table">
          <thead>
          <tr>
            <th width="60">Ảnh</th>
            <th>Tên Tác Phẩm</th>
            <th>Thông Số</th>
            <th>Họa Sĩ</th>
            <th class="text-end">Thao Tác</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="art in artworks" :key="art.id">
            <td>
              <img :src="art.imageUrl || 'https://via.placeholder.com/40'" class="thumb-art">
            </td>
            <td class="fw-500">{{ art.title }}</td>
            <td class="text-muted small">
              {{ art.medium }} - {{ art.material }}<br>
              <span v-if="art.widthCm">{{ art.widthCm }}x{{ art.heightCm }}cm</span>
              <span v-else>{{ art.yearCreated }}</span>
            </td>
            <td>
              <span class="badge-artist">Artist #{{ art.artistId }}</span>
            </td>
            <td class="text-end">
              <button class="btn-icon edit" @click="openArtworkModal('edit', art)">✎</button>
              <button class="btn-icon delete" @click="deleteArtwork(art.id)">×</button>
            </td>
          </tr>
          <tr v-if="artworks.length === 0">
            <td colspan="5" class="text-center py-5 text-muted">Chưa có tác phẩm nào trong BST này.</td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="showModal" class="modal-backdrop" @click.self="closeModal">
      <div class="modal-panel reveal-up">
        <div class="modal-header">
          <h3>{{ modalMode === 'create' ? 'Thêm Mới' : 'Cập Nhật' }} BST</h3>
          <button class="btn-close" @click="closeModal">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveData">
            <div class="form-group">
              <label>Tên Bộ Sưu Tập <span class="text-danger">*</span></label>
              <input v-model="formData.title" class="form-control" required>
            </div>
            <div class="form-group">
              <label>Ảnh Bìa (URL)</label>
              <div class="input-with-preview">
                <input v-model="formData.thumbnailUrl" class="form-control">
                <img v-if="formData.thumbnailUrl" :src="formData.thumbnailUrl" class="preview-img">
              </div>
            </div>
            <div class="form-group">
              <label>Mô Tả</label>
              <textarea v-model="formData.description" class="form-control" rows="4"></textarea>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn-cancel" @click="closeModal">Hủy</button>
              <button type="submit" class="btn-save">Lưu Dữ Liệu</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <div v-if="showArtModal" class="modal-backdrop" @click.self="closeArtModal">
      <div class="modal-panel reveal-up">
        <div class="modal-header">
          <h3>{{ artModalMode === 'create' ? 'Thêm' : 'Sửa' }} Tác Phẩm</h3>
          <button class="btn-close" @click="closeArtModal">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveArtwork">
            <div class="form-group">
              <label>Tên Tác Phẩm <span class="text-danger">*</span></label>
              <input v-model="formArt.title" class="form-control" required>
            </div>
            <div class="form-group">
              <label>Hình Ảnh (URL) <span class="text-danger">*</span></label>
              <input v-model="formArt.imageUrl" class="form-control" required>
            </div>
            <div class="form-group">
              <label>Họa Sĩ <span class="text-danger">*</span></label>
              <select v-model="formArt.artistId" class="form-control" required>
                <option v-for="a in artists" :key="a.id" :value="a.id">{{ a.name }}</option>
              </select>
            </div>

            <div class="form-group">
              <label>Thuộc BST (Mặc định)</label>
              <input :value="selectedCol?.title" class="form-control" disabled style="background:#f1f5f9;">
            </div>

            <div class="row">
              <div class="col-6 form-group">
                <label>Chất Liệu</label>
                <input v-model="formArt.material" class="form-control" placeholder="Vd: Canvas">
              </div>
              <div class="col-6 form-group">
                <label>Loại/Màu</label>
                <input v-model="formArt.medium" class="form-control" placeholder="Vd: Oil">
              </div>
            </div>

            <div class="row">
              <div class="col-4 form-group">
                <label>Rộng (cm)</label>
                <input v-model="formArt.widthCm" type="number" step="0.1" class="form-control">
              </div>
              <div class="col-4 form-group">
                <label>Cao (cm)</label>
                <input v-model="formArt.heightCm" type="number" step="0.1" class="form-control">
              </div>
              <div class="col-4 form-group">
                <label>Dày (cm)</label>
                <input v-model="formArt.depthCm" type="number" step="0.1" class="form-control">
              </div>
            </div>
            <div class="form-group">
              <label>Năm Sáng Tác</label>
              <input v-model="formArt.yearCreated" type="number" class="form-control">
            </div>

            <div class="modal-footer">
              <button type="button" class="btn-cancel" @click="closeArtModal">Hủy</button>
              <button type="submit" class="btn-save">Lưu Tác Phẩm</button>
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
import { ref, onMounted, computed } from 'vue';

/* --- 2. Interfaces --- */
interface Collection {
  id?: number;
  title: string;
  description: string;
  thumbnailUrl: string;
  createdAt?: string;
}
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
}
interface Artist { id: number; name: string; }

/* --- 3. State & Configuration --- */
const viewMode = ref<'list' | 'details'>('list');
const loading = ref(false);
const searchQuery = ref('');

// Data Lists
const collections = ref<Collection[]>([]);
const artworks = ref<Artwork[]>([]);
const artists = ref<Artist[]>([]);
const selectedCol = ref<Collection | null>(null);

// Modals State
const showModal = ref(false);
const showArtModal = ref(false);
const modalMode = ref('create');
const artModalMode = ref('create');

// Forms Data
const formData = ref<Partial<Collection>>({});
const formArt = ref<Partial<Artwork>>({});

/* --- 4. Computed Properties --- */
const filteredCollections = computed(() => {
  if (!searchQuery.value) return collections.value;
  const q = searchQuery.value.toLowerCase();
  return collections.value.filter(c => c.title.toLowerCase().includes(q));
});

/* --- 5. API Actions (HTTP Requests) --- */

// Helper: Tải dữ liệu ban đầu (Public API)
const fetchData = async () => {
  loading.value = true;
  try {
    const [resCol, resArt] = await Promise.all([
      axios.get('/api/collections'), // Public
      axios.get('/api/artists')      // Public
    ]);
    collections.value = resCol.data;
    artists.value = resArt.data;
  } catch (e) { console.error("Lỗi tải data:", e); }
  finally { loading.value = false; }
};

const viewArtworks = async (col: Collection) => {
  selectedCol.value = col;
  loading.value = true;
  try {
    // API Public để xem tranh trong BST
    const res = await axios.get(`/api/artworks/collection/${col.id}`);
    artworks.value = res.data;
    viewMode.value = 'details';
  } catch(e) { alert("Lỗi tải tác phẩm"); }
  finally { loading.value = false; }
};

// --- CRUD: Collection (Admin API) ---
const saveData = async () => {
  try {
    if (modalMode.value === 'create') {
      // POST /api/admin/collections
      await axios.post('/api/admin/collections', formData.value);
    } else {
      // PUT /api/admin/collections/{id}
      await axios.put(`/api/admin/collections/${formData.value.id}`, formData.value);
    }
    alert("Lưu BST thành công!");
    closeModal();
    fetchData();
  } catch(e) {
    console.error(e);
    alert("Lỗi khi lưu dữ liệu.");
  }
};

const deleteItem = async (id: number) => {
  if(confirm("Bạn có chắc chắn muốn xóa BST này? (Các tác phẩm bên trong sẽ không bị xóa mà chỉ bị gỡ khỏi BST)")) {
    try {
      // DELETE /api/admin/collections/{id}
      await axios.delete(`/api/admin/collections/${id}`);
      fetchData();
    }
    catch(e) { alert("Lỗi xóa BST."); }
  }
};

// --- CRUD: Artwork inside Collection (Admin API) ---
const saveArtwork = async () => {
  try {
    // Gắn ID BST đang chọn vào tác phẩm
    const payload = { ...formArt.value, collectionId: selectedCol.value?.id };

    if (artModalMode.value === 'create') {
      // POST /api/admin/artworks
      await axios.post('/api/admin/artworks', payload);
    } else {
      // PUT /api/admin/artworks/{id}
      await axios.put(`/api/admin/artworks/${payload.id}`, payload);
    }
    alert("Lưu tác phẩm thành công!");
    closeArtModal();
    if (selectedCol.value) viewArtworks(selectedCol.value); // Reload list
  } catch(e) { alert("Lỗi lưu tác phẩm."); }
};

const deleteArtwork = async (id: number) => {
  if(confirm("Xóa tác phẩm này khỏi hệ thống?")) {
    try {
      // DELETE /api/admin/artworks/{id}
      await axios.delete(`/api/admin/artworks/${id}`);
      if (selectedCol.value) viewArtworks(selectedCol.value);
    }
    catch(e) { alert("Lỗi xóa tác phẩm."); }
  }
};

/* --- 6. UI & Helper Methods --- */
const goBack = () => {
  viewMode.value = 'list';
  selectedCol.value = null;
  fetchData();
};

const openModal = (mode: string, item: any) => {
  modalMode.value = mode;
  formData.value = mode === 'edit' ? { ...item } : { title: '', description: '', thumbnailUrl: '' };
  showModal.value = true;
};
const closeModal = () => showModal.value = false;

const openArtworkModal = (mode: string, item: any) => {
  artModalMode.value = mode;
  if (mode === 'edit') {
    formArt.value = { ...item };
  } else {
    formArt.value = {
      title: '', imageUrl: '', artistId: null as any, yearCreated: 2024,
      widthCm: undefined, heightCm: undefined, depthCm: undefined, material: '', medium: ''
    };
  }
  showArtModal.value = true;
};
const closeArtModal = () => showArtModal.value = false;

const formatDate = (str: string | undefined) => str ? new Date(str).toLocaleDateString('vi-VN') : '';

/* --- 7. Lifecycle Hooks --- */
onMounted(() => {
  fetchData();
});
</script>

<style scoped>
/* --- Layout --- */
.view-header-modern { display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px; flex-wrap: wrap; gap: 15px; }
.title { font-size: 24px; font-weight: 700; color: #1e293b; margin: 0; }
.text-primary { color: #0052cc; }
.cursor-pointer { cursor: pointer; }
.subtitle { font-size: 14px; color: #64748b; margin: 5px 0 0; }
.header-actions { display: flex; gap: 10px; align-items: center; }

/* Search & Buttons */
.search-wrapper { position: relative; width: 220px; }
.search-icon { position: absolute; left: 10px; top: 50%; transform: translateY(-50%); color: #94a3b8; font-size: 14px; }
.search-input { width: 100%; padding: 8px 10px 8px 32px; border: 1px solid #e2e8f0; border-radius: 8px; outline: none; transition: 0.2s; font-size: 14px; }
.search-input:focus { border-color: #3b82f6; box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1); }

.btn-create-new { background: #0052cc; color: #fff; border: none; padding: 8px 16px; border-radius: 8px; font-weight: 600; font-size: 14px; cursor: pointer; transition: 0.2s; }
.btn-create-new:hover { background: #0747a6; }
.btn-back { background: #fff; border: 1px solid #e2e8f0; color: #64748b; padding: 8px 16px; border-radius: 8px; cursor: pointer; font-weight: 500; font-size: 14px; }
.btn-back:hover { background: #f1f5f9; }

/* --- Collections Grid (Card Design) --- */
.collections-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 20px; }
.collection-card { background: #fff; border-radius: 12px; border: 1px solid #f1f5f9; overflow: hidden; transition: transform 0.2s, box-shadow 0.2s; display: flex; flex-direction: column; }
.collection-card:hover { transform: translateY(-3px); box-shadow: 0 10px 20px rgba(0,0,0,0.05); }

.card-thumb { height: 160px; overflow: hidden; position: relative; cursor: pointer; background: #f8fafc; }
.card-thumb img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
.card-thumb:hover img { transform: scale(1.05); }
.card-overlay { position: absolute; inset: 0; background: rgba(0,0,0,0.3); display: flex; justify-content: center; align-items: center; opacity: 0; transition: 0.2s; }
.card-thumb:hover .card-overlay { opacity: 1; }
.card-overlay span { color: #fff; font-weight: 600; border: 1px solid #fff; padding: 6px 12px; border-radius: 20px; font-size: 13px; }

.card-body { padding: 16px; flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.card-title { margin: 0 0 6px; font-size: 16px; font-weight: 700; color: #1e293b; cursor: pointer; }
.card-title:hover { color: #0052cc; }
.card-desc { font-size: 13px; color: #64748b; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; margin-bottom: 12px; }
.card-meta { display: flex; justify-content: space-between; align-items: center; border-top: 1px solid #f1f5f9; padding-top: 10px; margin-top: auto; font-size: 12px; color: #94a3b8; }
.badge-id { background: #f1f5f9; padding: 2px 6px; border-radius: 4px; font-family: monospace; }

/* --- Table (Details View) --- */
.card-box { background: #fff; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f1f5f9; overflow: hidden; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table th { background: #f8fafc; color: #64748b; font-weight: 600; font-size: 12px; text-transform: uppercase; padding: 14px 24px; border-bottom: 1px solid #e2e8f0; }
.modern-table td { padding: 14px 24px; border-bottom: 1px solid #f1f5f9; vertical-align: middle; }
.modern-table tr:hover { background-color: #f8fafc; }
.thumb-art { width: 40px; height: 40px; border-radius: 4px; object-fit: cover; border: 1px solid #e2e8f0; }
.badge-artist { background: #e0e7ff; color: #4f46e5; padding: 2px 8px; border-radius: 4px; font-size: 11px; font-weight: 600; }

/* --- Buttons --- */
.btn-icon { width: 32px; height: 32px; border: none; background: transparent; cursor: pointer; color: #94a3b8; border-radius: 6px; transition: 0.2s; display: inline-flex; align-items: center; justify-content: center; font-size: 16px; }
.btn-icon:hover { background: #f1f5f9; color: #334155; }
.btn-icon.edit:hover { background: #dbeafe; color: #2563eb; }
.btn-icon.delete:hover { background: #fee2e2; color: #dc2626; }

/* Modal Styles */
.modal-backdrop { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(15, 23, 42, 0.6); z-index: 1000; display: flex; justify-content: center; align-items: center; backdrop-filter: blur(4px); }
.modal-panel { background: #fff; width: 500px; max-width: 90%; border-radius: 12px; box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1); overflow: hidden; display: flex; flex-direction: column; }
.modal-header { padding: 16px 24px; border-bottom: 1px solid #e2e8f0; display: flex; justify-content: space-between; align-items: center; }
.modal-header h3 { margin: 0; font-size: 18px; font-weight: 700; color: #1e293b; }
.btn-close { background: none; border: none; font-size: 20px; color: #94a3b8; cursor: pointer; }
.modal-body { padding: 24px; }
.form-group { margin-bottom: 16px; }
.form-group label { display: block; margin-bottom: 6px; font-weight: 600; font-size: 13px; color: #475569; }
.form-control { width: 100%; padding: 10px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 14px; transition: 0.2s; }
.form-control:focus { border-color: #0052cc; outline: none; }
.input-with-preview { display: flex; gap: 10px; align-items: center; }
.preview-img { width: 40px; height: 40px; border-radius: 4px; object-fit: cover; border: 1px solid #e2e8f0; }
.modal-footer { padding: 16px 24px; border-top: 1px solid #e2e8f0; background: #f8fafc; display: flex; justify-content: flex-end; gap: 10px; }
.btn-cancel { padding: 8px 16px; border: 1px solid #cbd5e1; background: #fff; border-radius: 6px; cursor: pointer; font-weight: 500; }
.btn-save { padding: 8px 16px; background: #0052cc; color: #fff; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; }
</style>