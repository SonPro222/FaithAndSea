<template>
  <div class="view-container reveal-up">

    <div class="view-header-modern">
      <div class="view-info">
        <h2 class="title">Quản Lý Bài Viết</h2>
        <p class="subtitle">Tổng số <b>{{ posts.length }}</b> bài viết trong hệ thống</p>
      </div>

      <div class="header-actions">
        <select v-model="filterType" class="custom-select">
          <option value="ALL">-- Tất cả bài viết --</option>
          <option value="ARTIST">Liên kết Họa Sĩ</option>
          <option value="ARTWORK">Liên kết Tác Phẩm</option>
          <option value="COLLECTION">Liên kết BST</option>
          <option value="NONE">Bài viết tự do</option>
        </select>

        <div class="search-wrapper">
          <span class="search-icon">🔍</span>
          <input
              v-model="searchQuery"
              type="text"
              class="search-input"
              placeholder="Tìm tiêu đề, tên tác phẩm, BST..."
          >
        </div>

        <button class="btn-create-new" @click="openModal('create')">
          + Viết Bài Mới
        </button>
      </div>
    </div>

    <div class="card-box">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div> Đang tải dữ liệu...
      </div>

      <div v-else>
        <div class="table-responsive">
          <table class="modern-table">
            <thead>
            <tr>
              <th width="60">ID</th>
              <th width="40%">Tiêu Đề & Nội Dung</th>
              <th>Đối Tượng Liên Kết</th>
              <th>Trạng Thái</th>
              <th class="text-end">Thao Tác</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="p in paginatedPosts" :key="p.id">
              <td class="text-muted fw-bold">#{{ p.id }}</td>
              <td>
                <div class="post-info">
                  <div class="post-title" :title="p.title">{{ p.title }}</div>
                  <div class="post-excerpt">{{ getExcerpt(p.content) }}</div>
                </div>
              </td>
              <td>
                <div v-if="p.artistId" class="link-badge artist">
                  <span class="icon">🎨</span> {{ getNameById(artists, p.artistId, 'name') }}
                </div>
                <div v-else-if="p.artworkId" class="link-badge artwork">
                  <span class="icon">🖼</span> {{ getNameById(artworks, p.artworkId, 'title') }}
                </div>
                <div v-else-if="p.collectionId" class="link-badge collection">
                  <span class="icon">📂</span> {{ getNameById(collections, p.collectionId, 'title') }}
                </div>
                <span v-else class="text-muted small">-- Không liên kết --</span>
              </td>
              <td>
                  <span class="status-badge"
                        :class="p.status === 'PUBLISHED' ? 'status-published' : 'status-draft'">
                    {{ p.status === 'PUBLISHED' ? 'Công Khai' : 'Bản Nháp' }}
                  </span>
              </td>
              <td class="text-end">
                <div class="action-buttons">
                  <button class="btn-icon edit" @click="openModal('edit', p)">✎</button>
                  <button class="btn-icon delete" @click="deleteItem(p.id)">×</button>
                </div>
              </td>
            </tr>
            <tr v-if="filteredPosts.length === 0">
              <td colspan="5" class="text-center py-5 text-muted">
                Không tìm thấy bài viết nào phù hợp.
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-if="!loading && filteredPosts.length > itemsPerPage" class="pagination-actions">

          <button v-if="hasMoreItems" class="btn-load-more" @click="loadMore">
            Xem thêm ({{ remainingItems }}) ↓
          </button>

          <button v-if="displayLimit > itemsPerPage" class="btn-collapse" @click="collapseList">
            Thu gọn ↑
          </button>

        </div>
      </div>
    </div>

    <div v-if="showModal" class="modal-backdrop" @click.self="closeModal">
      <div class="modal-panel modal-lg reveal-up">
        <div class="modal-header">
          <h3>{{ modalMode === 'create' ? 'Viết Bài Mới' : 'Chỉnh Sửa Bài Viết' }}</h3>
          <button class="btn-close" @click="closeModal">✕</button>
        </div>

        <div class="modal-body">
          <form @submit.prevent="saveData">
            <div class="form-group">
              <label>Tiêu Đề Bài Viết <span class="text-danger">*</span></label>
              <input v-model="formData.title" class="form-control" required placeholder="Nhập tiêu đề hấp dẫn...">
            </div>

            <div class="form-group section-bg">
              <label class="mb-2 fw-bold">Bài viết này nói về đối tượng nào?</label>
              <div class="radio-group">
                <label class="radio-item" :class="{ active: linkType === 'none' }">
                  <input type="radio" v-model="linkType" value="none" hidden> 📝 Tự do
                </label>
                <label class="radio-item" :class="{ active: linkType === 'artist' }">
                  <input type="radio" v-model="linkType" value="artist" hidden> 🎨 Họa Sĩ
                </label>
                <label class="radio-item" :class="{ active: linkType === 'artwork' }">
                  <input type="radio" v-model="linkType" value="artwork" hidden> 🖼 Tác Phẩm
                </label>
                <label class="radio-item" :class="{ active: linkType === 'collection' }">
                  <input type="radio" v-model="linkType" value="collection" hidden> 📂 Bộ Sưu Tập
                </label>
              </div>

              <div class="mt-3 select-wrapper">
                <div v-if="linkType === 'artist'">
                  <select v-model="formData.artistId" class="form-control" required>
                    <option :value="null" disabled>-- Chọn Họa Sĩ --</option>
                    <option v-for="a in artists" :key="a.id" :value="a.id">{{ a.name }}</option>
                  </select>
                </div>
                <div v-if="linkType === 'artwork'">
                  <select v-model="formData.artworkId" class="form-control" required>
                    <option :value="null" disabled>-- Chọn Tác Phẩm --</option>
                    <option v-for="a in artworks" :key="a.id" :value="a.id">
                      {{ a.title }} (ID: {{ a.id }})
                    </option>
                  </select>
                </div>
                <div v-if="linkType === 'collection'">
                  <select v-model="formData.collectionId" class="form-control" required>
                    <option :value="null" disabled>-- Chọn Bộ Sưu Tập --</option>
                    <option v-for="c in collections" :key="c.id" :value="c.id">{{ c.title }}</option>
                  </select>
                </div>
              </div>
            </div>

            <div class="form-group">
              <label>Nội Dung Chi Tiết</label>
              <textarea v-model="formData.content" class="form-control" rows="8" placeholder="Viết nội dung tại đây..."></textarea>
            </div>

            <div class="row">
              <div class="col-6 form-group">
                <label>Trạng Thái</label>
                <select v-model="formData.status" class="form-control">
                  <option value="DRAFT">Bản Nháp (Draft)</option>
                  <option value="PUBLISHED">Công Khai (Published)</option>
                </select>
              </div>
              <div class="col-6 form-group">
                <label>ID Người Tạo (Admin ID)</label>
                <input v-model="formData.createdBy" type="number" class="form-control" required>
              </div>
            </div>

            <div class="modal-footer">
              <button type="button" class="btn-cancel" @click="closeModal">Hủy</button>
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
interface Post {
  id?: number;
  title: string;
  content: string;
  status: 'DRAFT' | 'PUBLISHED';
  createdBy: number;
  artistId?: number | null;
  artworkId?: number | null;
  collectionId?: number | null;
  artist?: any;
  artwork?: any;
  collection?: any;
}
interface BaseItem { id: number; name?: string; title?: string; }

/* --- 3. State & Configuration --- */
const posts = ref<Post[]>([]);
const artists = ref<BaseItem[]>([]);
const artworks = ref<BaseItem[]>([]);
const collections = ref<BaseItem[]>([]);
const loading = ref(false);

const searchQuery = ref('');
const filterType = ref('ALL');

// PAGINATION CONFIG
const itemsPerPage = 9;
const displayLimit = ref(itemsPerPage);

// Modal State
const showModal = ref(false);
const modalMode = ref<'create' | 'edit'>('create');
const formData = ref<Partial<Post>>({});
const linkType = ref('none');

/* --- 4. Computed Properties --- */
const filteredPosts = computed(() => {
  let result = posts.value;

  // Lọc theo Loại
  if (filterType.value !== 'ALL') {
    if (filterType.value === 'ARTIST') result = result.filter(p => p.artistId);
    else if (filterType.value === 'ARTWORK') result = result.filter(p => p.artworkId);
    else if (filterType.value === 'COLLECTION') result = result.filter(p => p.collectionId);
    else if (filterType.value === 'NONE') result = result.filter(p => !p.artistId && !p.artworkId && !p.collectionId);
  }

  // Tìm kiếm
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase();
    result = result.filter(p => {
      if (p.title.toLowerCase().includes(q)) return true;
      if (p.artistId) {
        const name = getNameById(artists.value, p.artistId, 'name').toLowerCase();
        if (name.includes(q)) return true;
      }
      if (p.artworkId) {
        const title = getNameById(artworks.value, p.artworkId, 'title').toLowerCase();
        if (title.includes(q)) return true;
      }
      if (p.collectionId) {
        const title = getNameById(collections.value, p.collectionId, 'title').toLowerCase();
        if (title.includes(q)) return true;
      }
      return false;
    });
  }

  return result;
});

// NEW: Danh sách đã phân trang
const paginatedPosts = computed(() => {
  return filteredPosts.value.slice(0, displayLimit.value);
});

const hasMoreItems = computed(() => {
  return displayLimit.value < filteredPosts.value.length;
});

const remainingItems = computed(() => {
  return filteredPosts.value.length - displayLimit.value;
});

/* --- 5. Pagination Actions --- */
const loadMore = () => {
  displayLimit.value += itemsPerPage;
};

const collapseList = () => {
  displayLimit.value = itemsPerPage;
  // Scroll về đầu bảng
  const table = document.querySelector('.card-box');
  if (table) table.scrollIntoView({ behavior: 'smooth' });
};

// Reset phân trang khi filter thay đổi
watch([searchQuery, filterType], () => {
  displayLimit.value = itemsPerPage;
});

/* --- 6. API Actions --- */
const fetchData = async () => {
  loading.value = true;
  try {
    const [resP, resA, resArt, resC] = await Promise.all([
      axios.get('/api/posts'),
      axios.get('/api/artists'),
      axios.get('/api/artworks'),
      axios.get('/api/collections')
    ]);
    posts.value = resP.data;
    artists.value = resA.data;
    artworks.value = resArt.data;
    collections.value = resC.data;
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

const saveData = async () => {
  try {
    let d = formData.value;
    if(linkType.value === 'artist') {
      d.artworkId=null; d.collectionId=null; d.artist = { id: d.artistId };
    }
    else if(linkType.value === 'artwork') {
      d.artistId=null; d.collectionId=null; d.artwork = { id: d.artworkId };
    }
    else if(linkType.value === 'collection') {
      d.artistId=null; d.artworkId=null; d.collection = { id: d.collectionId };
    }
    else {
      d.artistId=null; d.artworkId=null; d.collectionId=null;
    }

    const payload = { ...d, createdBy: Number(d.createdBy) };
    if (modalMode.value === 'create') await axios.post('/api/admin/posts', payload);
    else await axios.put(`/api/admin/posts/${payload.id}`, payload);

    alert("Lưu bài viết thành công!");
    closeModal();
    fetchData();
  } catch(e) { console.error(e); alert("Có lỗi xảy ra khi lưu bài viết."); }
};

const deleteItem = async (id: number) => {
  if(confirm("Bạn có chắc chắn muốn xóa bài viết này?")) {
    try {
      await axios.delete(`/api/admin/posts/${id}`);
      fetchData();
    }
    catch(e) { alert("Không thể xóa bài viết."); }
  }
};

/* --- 7. Helper Methods --- */
const openModal = (mode: 'create' | 'edit', item: any) => {
  modalMode.value = mode;
  if(mode === 'edit') {
    formData.value = { ...item };
    if(item.artistId) linkType.value = 'artist';
    else if(item.artworkId) linkType.value = 'artwork';
    else if(item.collectionId) linkType.value = 'collection';
    else linkType.value = 'none';
  } else {
    formData.value = { title:'', content:'', status:'DRAFT', createdBy: 1 };
    linkType.value = 'none';
  }
  showModal.value = true;
};
const closeModal = () => showModal.value = false;

const getNameById = (list: any[], id: number, field: string) => {
  const item = list.find(x => x.id === id);
  return item ? item[field] : `ID: ${id}`;
};

const getExcerpt = (text: string) => {
  if (!text) return '';
  return text.length > 80 ? text.substring(0, 80) + '...' : text;
};

onMounted(() => { fetchData(); });
</script>

<style scoped>
/* --- Layout --- */
.view-header-modern { display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px; flex-wrap: wrap; gap: 15px; }
.title { font-size: 24px; font-weight: 700; color: #1e293b; margin: 0; }
.subtitle { font-size: 14px; color: #64748b; margin: 5px 0 0; }
.header-actions { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }

/* Filter & Search */
.custom-select { padding: 8px 12px; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 13px; background: #fff; outline: none; }
.search-wrapper { position: relative; width: 250px; }
.search-icon { position: absolute; left: 10px; top: 50%; transform: translateY(-50%); color: #94a3b8; font-size: 14px; }
.search-input { width: 100%; padding: 8px 10px 8px 32px; border: 1px solid #e2e8f0; border-radius: 8px; outline: none; font-size: 14px; }
.search-input:focus { border-color: #3b82f6; box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1); }

.btn-create-new { background: #0052cc; color: #fff; border: none; padding: 8px 16px; border-radius: 8px; font-weight: 600; font-size: 14px; cursor: pointer; transition: 0.2s; white-space: nowrap; }
.btn-create-new:hover { background: #0747a6; }

/* --- Table --- */
.card-box { background: #fff; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f1f5f9; overflow: hidden; padding-bottom: 15px; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table th { background: #f8fafc; color: #64748b; font-weight: 600; font-size: 12px; text-transform: uppercase; padding: 14px 24px; border-bottom: 1px solid #e2e8f0; }
.modern-table td { padding: 16px 24px; border-bottom: 1px solid #f1f5f9; vertical-align: middle; }
.modern-table tr:hover { background-color: #f8fafc; }

/* --- Pagination Actions (NEW) --- */
.pagination-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
}

.btn-load-more, .btn-collapse {
  padding: 8px 24px;
  border-radius: 30px; /* Bo tròn */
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

/* --- Content Styles --- */
.post-title { font-weight: 600; color: #1e293b; font-size: 15px; margin-bottom: 4px; display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden; }
.post-excerpt { font-size: 13px; color: #64748b; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }

/* Badges */
.link-badge { display: inline-flex; align-items: center; gap: 5px; padding: 4px 10px; border-radius: 6px; font-size: 12px; font-weight: 500; }
.link-badge.artist { background: #eff6ff; color: #1d4ed8; border: 1px solid #dbeafe; }
.link-badge.artwork { background: #fff7ed; color: #c2410c; border: 1px solid #ffedd5; }
.link-badge.collection { background: #f0fdf4; color: #15803d; border: 1px solid #dcfce7; }

.status-badge { padding: 4px 8px; border-radius: 12px; font-size: 11px; font-weight: 700; text-transform: uppercase; }
.status-published { background: #dcfce7; color: #166534; }
.status-draft { background: #f1f5f9; color: #64748b; }

/* Buttons */
.action-buttons { display: flex; justify-content: flex-end; gap: 8px; }
.btn-icon { width: 32px; height: 32px; border: none; background: transparent; cursor: pointer; color: #94a3b8; border-radius: 6px; display: flex; align-items: center; justify-content: center; font-size: 16px; transition: 0.2s; }
.btn-icon.edit:hover { background: #dbeafe; color: #2563eb; }
.btn-icon.delete:hover { background: #fee2e2; color: #dc2626; }

/* --- Modal Styles --- */
.modal-backdrop { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(15, 23, 42, 0.6); z-index: 1000; display: flex; justify-content: center; align-items: center; backdrop-filter: blur(4px); }
.modal-panel { background: #fff; width: 700px; max-width: 95%; border-radius: 12px; display: flex; flex-direction: column; box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25); max-height: 90vh; }
.modal-header { padding: 16px 24px; border-bottom: 1px solid #e2e8f0; display: flex; justify-content: space-between; align-items: center; }
.modal-header h3 { margin: 0; font-size: 18px; font-weight: 700; color: #1e293b; }
.btn-close { background: none; border: none; font-size: 20px; color: #94a3b8; cursor: pointer; }
.modal-body { padding: 24px; overflow-y: auto; }

/* Form Radio Group */
.section-bg { background: #f8fafc; padding: 16px; border-radius: 8px; border: 1px solid #e2e8f0; }
.radio-group { display: flex; gap: 10px; flex-wrap: wrap; }
.radio-item { padding: 8px 16px; background: #fff; border: 1px solid #cbd5e1; border-radius: 6px; cursor: pointer; font-size: 13px; font-weight: 500; transition: 0.2s; user-select: none; }
.radio-item:hover { border-color: #94a3b8; }
.radio-item.active { background: #0052cc; color: #fff; border-color: #0052cc; }

.form-group { margin-bottom: 16px; }
.form-group label { display: block; margin-bottom: 6px; font-weight: 600; font-size: 13px; color: #475569; }
.form-control { width: 100%; padding: 10px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 14px; outline: none; }
.form-control:focus { border-color: #0052cc; }

.modal-footer { padding: 16px 24px; border-top: 1px solid #e2e8f0; background: #f8fafc; display: flex; justify-content: flex-end; gap: 10px; }
.btn-cancel { padding: 8px 16px; border: 1px solid #cbd5e1; background: #fff; border-radius: 6px; cursor: pointer; font-weight: 500; }
.btn-save { padding: 8px 16px; background: #0052cc; color: #fff; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; }

.loading-state { padding: 40px; text-align: center; color: #94a3b8; }
.spinner { width: 30px; height: 30px; border: 3px solid #e2e8f0; border-top-color: #3b82f6; border-radius: 50%; margin: 0 auto 10px; animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
</style>