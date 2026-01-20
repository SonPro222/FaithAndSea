<template>
  <div class="poster-manager">
    <div class="section-intro">
      <h2>Quản Lý Poster Triển Lãm</h2>
      <p>Cập nhật hình ảnh, nội dung và tùy chỉnh giao diện hiển thị cho Poster sự kiện.</p>
    </div>

    <div v-if="loading" class="text-center py-5">
      <div class="spinner-border text-primary" role="status"></div>
      <p class="mt-2 text-muted">Đang tải dữ liệu poster...</p>
    </div>

    <div v-else>
      <div v-for="(item, index) in posters" :key="item.id" class="poster-card mb-5">

        <div class="poster-card-header">
          <span class="id-badge">Poster #{{ item.id }}</span>
          <div class="actions">
            <button class="btn-delete" @click="deletePoster(item.id)">Xóa</button>
          </div>
        </div>

        <div class="poster-card-body">
          <div class="row">

            <div class="col-md-7 border-end pe-4">
              <h5 class="section-label">1. Nội Dung Chi Tiết</h5>

              <div class="row mb-3">
                <div class="col-md-6">
                  <label>Tiêu đề phụ (Tag nhỏ)</label>
                  <input type="text" v-model="item.subTitle" class="form-control-custom" placeholder="Vd: TRIỂN LÃM ĐẶC BIỆT...">
                </div>
                <div class="col-md-6">
                  <label>Tiêu đề chính (Tên sự kiện)</label>
                  <input type="text" v-model="item.mainTitle" class="form-control-custom font-weight-bold" placeholder="Vd: TRUSTING FAITH">
                </div>
              </div>

              <div class="mb-3">
                <label>Nội dung bài viết / Thơ</label>
                <textarea v-model="item.content" class="form-control-custom" rows="6" placeholder="Nhập nội dung bài viết..."></textarea>
              </div>

              <div class="row">
                <div class="col-md-6">
                  <label>Địa điểm tổ chức</label>
                  <input type="text" v-model="item.location" class="form-control-custom" placeholder="Vd: Đồi Thiên An, Huế">
                </div>
                <div class="col-md-6">
                  <label>Thời gian diễn ra</label>
                  <input type="text" v-model="item.eventTime" class="form-control-custom" placeholder="Vd: 01/01/2026 - 31/12/2026">
                </div>
                <div class="mb-3">
                  <label>Tên nghệ sĩ / Họa sĩ</label>
                  <input type="text" v-model="item.artistName" class="form-control-custom" placeholder="Vd: Nguyễn Văn Tùng">
                </div>
              </div>
            </div>

            <div class="col-md-5 ps-4">
              <h5 class="section-label">2. Giao Diện & Hình Ảnh</h5>

              <div class="mb-3">
                <label>Đường dẫn ảnh nền (URL)</label>
                <input type="text" v-model="item.imageUrl" class="form-control-custom" placeholder="https://...">
              </div>

              <div class="image-preview mb-3">
                <img :src="item.imageUrl || 'https://via.placeholder.com/400x200'" alt="Preview">
                <span class="preview-label">Xem trước ảnh nền</span>
              </div>

              <div class="row align-items-center">
                <div class="col-md-6">
                  <label>Màu chữ chủ đạo</label>
                  <div class="d-flex align-items-center gap-2">
                    <input type="color" v-model="item.textColor" class="color-picker-input">
                    <span class="text-muted small">{{ item.textColor }}</span>
                  </div>
                </div>

                <div class="col-md-6">
                  <label>Vị trí nội dung</label>
                  <select v-model="item.contentPosition" class="form-control-custom">
                    <option value="left">Căn Trái (Left)</option>
                    <option value="center">Căn Giữa (Center)</option>
                    <option value="right">Căn Phải (Right)</option>
                  </select>
                </div>
              </div>
            </div>

          </div>
        </div>

        <div class="poster-card-footer text-end">
          <button class="btn-save" @click="updatePoster(item)">
            <span v-if="updatingId === item.id">Đang lưu...</span>
            <span v-else>💾 Lưu Cập Nhật Poster Này</span>
          </button>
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
interface Poster {
  id: number;
  subTitle: string;
  mainTitle: string;
  content: string;
  location: string;
  eventTime: string;
  artistName: string;
  imageUrl: string;
  textColor: string;
  contentPosition: string;
}

/* --- 3. State & Configuration --- */
const posters = ref<Poster[]>([]);
const loading = ref(false);
const updatingId = ref<number | null>(null);

/* --- 4. API Actions --- */

// GET: Lấy danh sách (Public API)
const fetchPosters = async () => {
  loading.value = true;
  try {
    const response = await axios.get('/api/content/poster');
    posters.value = response.data;
  } catch (error) {
    console.error("Lỗi tải poster:", error);
    alert("Không thể tải danh sách Poster.");
  } finally {
    loading.value = false;
  }
};

// PUT: Cập nhật (Admin API)
const updatePoster = async (item: Poster) => {
  if (!confirm("Xác nhận cập nhật thông tin cho Poster này?")) return;

  updatingId.value = item.id;
  try {
    // URL: /api/admin/content/poster/{id}
    await axios.put(`/api/admin/content/poster/${item.id}`, item);
    alert("Cập nhật Poster thành công!");
  } catch (error) {
    console.error("Lỗi update:", error);
    alert("Có lỗi xảy ra khi lưu! (Kiểm tra quyền Admin)");
  } finally {
    updatingId.value = null;
  }
};

// DELETE: Xóa (Admin API)
const deletePoster = async (id: number) => {
  if (!confirm("Bạn có chắc muốn xóa Poster này? Hành động không thể phục hồi!")) return;
  try {
    // URL: /api/admin/content/poster/{id}
    await axios.delete(`/api/admin/content/poster/${id}`);
    posters.value = posters.value.filter(p => p.id !== id); // Xóa khỏi UI
    alert("Đã xóa poster.");
  } catch (error) {
    console.error(error);
    alert("Lỗi khi xóa poster.");
  }
};

/* --- 5. Lifecycle Hooks --- */
onMounted(() => {
  fetchPosters();
});
</script>

<style scoped>
.poster-manager { font-family: 'Inter', sans-serif; color: #172b4d; }
.section-intro h2 { font-family: 'Playfair Display', serif; font-size: 24px; font-weight: 700; margin-bottom: 5px; }
.section-intro p { color: #6b778c; font-size: 14px; margin-bottom: 30px; }

/* CARD STYLE */
.poster-card { background: #fff; border: 1px solid #dfe1e6; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); overflow: hidden; }
.poster-card-header { background: #f4f5f7; padding: 15px 25px; border-bottom: 1px solid #dfe1e6; display: flex; justify-content: space-between; align-items: center; }
.id-badge { font-weight: 700; color: #42526e; text-transform: uppercase; font-size: 12px; letter-spacing: 1px; }
.btn-delete { background: transparent; border: 1px solid #ff5630; color: #ff5630; padding: 4px 12px; border-radius: 4px; font-size: 12px; cursor: pointer; transition: 0.2s; }
.btn-delete:hover { background: #ff5630; color: #fff; }

.poster-card-body { padding: 30px; }
.section-label { font-size: 14px; text-transform: uppercase; color: #0052cc; font-weight: 700; margin-bottom: 20px; letter-spacing: 0.5px; }

/* FORM INPUTS */
label { display: block; font-size: 12px; font-weight: 600; color: #5e6c84; margin-bottom: 6px; }
.form-control-custom { width: 100%; padding: 10px 12px; border: 2px solid #dfe1e6; border-radius: 6px; font-size: 14px; color: #172b4d; transition: all 0.2s; margin-bottom: 5px; }
.form-control-custom:focus { border-color: #0052cc; outline: none; }
textarea.form-control-custom { line-height: 1.6; resize: vertical; }

/* IMAGE PREVIEW */
.image-preview { width: 100%; height: 180px; background: #ebecf0; border-radius: 8px; overflow: hidden; position: relative; border: 1px dashed #c1c7d0; }
.image-preview img { width: 100%; height: 100%; object-fit: cover; }
.preview-label { position: absolute; bottom: 0; left: 0; right: 0; background: rgba(0,0,0,0.6); color: #fff; font-size: 11px; text-align: center; padding: 4px; }

/* COLOR PICKER */
.color-picker-input { width: 50px; height: 35px; border: none; padding: 0; background: none; cursor: pointer; }

/* FOOTER BUTTON */
.poster-card-footer { padding: 15px 30px; border-top: 1px solid #dfe1e6; background: #fafbfc; }
.btn-save { background: #0052cc; color: #fff; border: none; padding: 10px 24px; border-radius: 6px; font-weight: 600; font-size: 14px; cursor: pointer; transition: 0.2s; box-shadow: 0 2px 4px rgba(0,82,204,0.3); }
.btn-save:hover { background: #0747a6; transform: translateY(-1px); }
</style>