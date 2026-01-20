<template>
  <div class="view-container reveal-up">

    <div class="view-header-modern">
      <div class="view-info">
        <h2 class="title">Quản Lý Chặng Đường (Timeline)</h2>
        <p class="subtitle">Tổng số: <b>{{ milestones.length }}</b> cột mốc</p>
      </div>
      <div class="action-wrapper">
        <button class="btn-add" @click="openModal('create')">
          <span class="icon">+</span> Thêm Cột Mốc Mới
        </button>
      </div>
    </div>

    <div class="card-box">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>Đang tải dữ liệu...</p>
      </div>

      <div v-else class="table-responsive">
        <table class="modern-table">
          <thead>
          <tr>
            <th width="80">Năm</th>
            <th width="100">Hình Ảnh</th>
            <th>Tiêu Đề & Mô Tả</th>
            <th width="120" class="text-end">Hành Động</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="item in milestones" :key="item.id">
            <td>
              <span class="year-badge">{{ item.eventYear }}</span>
            </td>

            <td>
              <div class="img-preview-box">
                <img :src="item.imageUrl || 'https://via.placeholder.com/50'" alt="img">
              </div>
            </td>

            <td>
              <div class="content-info">
                <div class="item-title">{{ item.title }}</div>
                <div class="item-desc">{{ item.description }}</div>
              </div>
            </td>

            <td class="text-end">
              <button class="btn-icon edit" @click="openModal('edit', item)" title="Sửa">
                ✎
              </button>
              <button class="btn-icon delete" @click="deleteItem(item)" title="Xóa">
                ✕
              </button>
            </td>
          </tr>

          <tr v-if="milestones.length === 0">
            <td colspan="4" class="text-center py-5 text-muted">
              Chưa có dữ liệu chặng đường nào.
            </td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="showModal" class="modal-backdrop" @click.self="closeModal">
      <div class="custom-modal reveal-up">
        <div class="modal-header">
          <h3>{{ modalMode === 'create' ? 'Thêm Cột Mốc Mới' : 'Cập Nhật Cột Mốc' }}</h3>
          <button class="btn-close" @click="closeModal">✕</button>
        </div>

        <div class="modal-body">
          <form @submit.prevent="saveData">
            <div class="form-group">
              <label>Năm sự kiện (*)</label>
              <input type="number" v-model="formData.eventYear" class="form-control" required placeholder="VD: 2025">
            </div>

            <div class="form-group">
              <label>Tiêu đề (*)</label>
              <input type="text" v-model="formData.title" class="form-control" required placeholder="VD: Triển lãm quốc tế...">
            </div>

            <div class="form-group">
              <label>Link Ảnh (URL)</label>
              <input type="text" v-model="formData.imageUrl" class="form-control" placeholder="https://...">
              <div class="preview-area" v-if="formData.imageUrl">
                <p>Xem trước:</p>
                <img :src="formData.imageUrl" alt="Preview">
              </div>
            </div>

            <div class="form-group">
              <label>Mô tả chi tiết</label>
              <textarea v-model="formData.description" class="form-control" rows="3" placeholder="Mô tả ngắn gọn về sự kiện..."></textarea>
            </div>

            <div class="modal-footer">
              <button type="button" class="btn-cancel" @click="closeModal">Hủy bỏ</button>
              <button type="submit" class="btn-save">
                {{ modalMode === 'create' ? 'Tạo Mới' : 'Lưu Thay Đổi' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
/* --- 1. Imports --- */
import { ref, onMounted } from 'vue';
import axios from 'axios';

/* --- 2. Interfaces --- */
interface Milestone {
  id?: number;
  eventYear: number;
  title: string;
  description: string;
  imageUrl: string;
}

/* --- 3. State & Configuration --- */
const milestones = ref<Milestone[]>([]);
const loading = ref(false);
const showModal = ref(false);
const modalMode = ref<'create' | 'edit'>('create');
const formData = ref<Partial<Milestone>>({});

/* --- 4. API Actions --- */

// GET: Lấy danh sách (Public API)
const fetchData = async () => {
  loading.value = true;
  try {
    const res = await axios.get('/api/milestones');
    milestones.value = res.data;
  } catch (e) {
    console.error(e);
    alert("Lỗi tải dữ liệu.");
  } finally {
    loading.value = false;
  }
};

// POST/PUT: Lưu dữ liệu (Admin API)
const saveData = async () => {
  try {
    if (modalMode.value === 'create') {
      // POST /api/admin/milestones
      await axios.post('/api/admin/milestones', formData.value);
      alert("Đã thêm mới thành công!");
    } else {
      // PUT /api/admin/milestones/{id}
      await axios.put(`/api/admin/milestones/${formData.value.id}`, formData.value);
      alert("Đã cập nhật thành công!");
    }
    closeModal();
    fetchData(); // Load lại bảng
  } catch (e) {
    console.error(e);
    alert("Có lỗi xảy ra khi lưu dữ liệu.");
  }
};

// DELETE: Xóa dữ liệu (Admin API)
const deleteItem = async (item: Milestone) => {
  if (!confirm(`Bạn chắc chắn muốn xóa sự kiện năm ${item.eventYear}: "${item.title}"?`)) return;

  try {
    // DELETE /api/admin/milestones/{id}
    await axios.delete(`/api/admin/milestones/${item.id}`);
    alert("Đã xóa thành công!");
    fetchData();
  } catch (e) {
    alert("Không thể xóa (Lỗi server).");
  }
};

/* --- 5. UI Actions --- */
const openModal = (mode: 'create' | 'edit', item?: Milestone) => {
  modalMode.value = mode;
  if (mode === 'edit' && item) {
    formData.value = { ...item };
  } else {
    formData.value = {
      eventYear: new Date().getFullYear(),
      title: '',
      description: '',
      imageUrl: ''
    };
  }
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
};

/* --- 6. Lifecycle --- */
onMounted(() => {
  fetchData();
});
</script>

<style scoped>
/* --- Layout Header --- */
.view-header-modern { display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px; }
.title { font-size: 24px; font-weight: 700; color: #1e293b; margin: 0; }
.subtitle { font-size: 14px; color: #64748b; margin: 5px 0 0; }

/* --- Button Styles --- */
.btn-add {
  background: #111; color: #fff; border: none; padding: 10px 20px;
  border-radius: 6px; font-size: 13px; font-weight: 600; cursor: pointer;
  display: flex; align-items: center; gap: 8px; transition: 0.2s;
}
.btn-add:hover { background: #333; transform: translateY(-2px); }

/* --- Table Styles --- */
.card-box { background: #fff; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f1f5f9; overflow: hidden; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table th { background: #f8fafc; color: #64748b; font-weight: 600; font-size: 12px; text-transform: uppercase; padding: 14px 24px; border-bottom: 1px solid #e2e8f0; }
.modern-table td { padding: 16px 24px; border-bottom: 1px solid #f1f5f9; vertical-align: middle; }
.modern-table tr:hover { background-color: #f8fafc; }

/* Item Styles */
.year-badge { background: #e0e7ff; color: #4338ca; padding: 4px 10px; border-radius: 4px; font-weight: 700; font-size: 14px; }
.img-preview-box { width: 40px; height: 40px; border-radius: 50%; overflow: hidden; border: 1px solid #eee; }
.img-preview-box img { width: 100%; height: 100%; object-fit: cover; }
.item-title { font-weight: 600; color: #334155; font-size: 14px; }
.item-desc { color: #94a3b8; font-size: 12px; max-width: 300px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

/* Action Buttons */
.btn-icon { width: 32px; height: 32px; border: none; background: transparent; border-radius: 6px; cursor: pointer; transition: 0.2s; font-size: 16px; display: flex; align-items: center; justify-content: center; }
.btn-icon:hover { background: #f1f5f9; }
.edit { color: #3b82f6; }
.delete { color: #ef4444; }

/* --- Modal Styles --- */
.modal-backdrop {
  position: fixed; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.5); z-index: 1000;
  display: flex; justify-content: center; align-items: center;
}
.custom-modal {
  background: #fff; width: 500px; max-width: 90%;
  border-radius: 10px; overflow: hidden; box-shadow: 0 10px 40px rgba(0,0,0,0.2);
}
.modal-header { padding: 20px; border-bottom: 1px solid #eee; display: flex; justify-content: space-between; align-items: center; }
.modal-header h3 { margin: 0; font-size: 18px; font-weight: 700; }
.btn-close { background: none; border: none; font-size: 18px; cursor: pointer; }
.modal-body { padding: 20px; }

/* Form Styles */
.form-group { margin-bottom: 15px; }
.form-group label { display: block; font-size: 13px; font-weight: 600; color: #64748b; margin-bottom: 5px; }
.form-control {
  width: 100%; padding: 10px; border: 1px solid #e2e8f0; border-radius: 6px;
  font-size: 14px; outline: none; transition: 0.2s;
}
.form-control:focus { border-color: #3b82f6; }

.preview-area { margin-top: 10px; text-align: center; background: #f8fafc; padding: 10px; border-radius: 6px; }
.preview-area img { width: 60px; height: 60px; object-fit: cover; border-radius: 50%; border: 2px solid #fff; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }

.modal-footer { display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px; }
.btn-cancel { background: #f1f5f9; color: #64748b; border: none; padding: 10px 20px; border-radius: 6px; cursor: pointer; font-weight: 600; }
.btn-save { background: #3b82f6; color: #fff; border: none; padding: 10px 20px; border-radius: 6px; cursor: pointer; font-weight: 600; }
.btn-save:hover { background: #2563eb; }

/* Loading */
.loading-state { padding: 40px; text-align: center; color: #94a3b8; }
.spinner { width: 30px; height: 30px; border: 3px solid #e2e8f0; border-top-color: #3b82f6; border-radius: 50%; margin: 0 auto 10px; animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
</style>