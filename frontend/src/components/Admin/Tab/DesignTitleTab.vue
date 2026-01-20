<template>
  <div class="design-studio">

    <div class="section-intro">
      <h2>Quản Lý Tiêu Đề Trang Chủ</h2>
      <p>Chỉnh sửa các câu Slogan và Tiêu đề hiển thị trên trang chủ. Thay đổi sẽ cập nhật ngay lập tức.</p>
    </div>

    <div class="row">

      <div class="col-md-6 mb-4">
        <div class="card-box">
          <div class="card-header-custom">
            <span class="badge-custom">Title 1</span>
            <h3>Hành Trình & Bộ Sưu Tập</h3>
          </div>

          <div class="card-body-custom">
            <div v-if="loading1" class="text-center py-3">Đang tải dữ liệu...</div>

            <div v-else>
              <div v-for="(item, index) in listTitle1" :key="'t1-'+item.id" class="form-group-item">
                <div class="item-id">ID: #{{ item.id }}</div>

                <div class="mb-3">
                  <label>Tiêu đề phụ (Label nhỏ ở trên)</label>
                  <input type="text" v-model="item.subTitle" class="form-control-custom" placeholder="Ví dụ: HÀNH TRÌNH">
                </div>

                <div class="mb-3">
                  <label>Tiêu đề chính (Chữ to)</label>
                  <input type="text" v-model="item.mainTitle" class="form-control-custom" placeholder="Ví dụ: Faith & Sea Collections">
                </div>

                <div class="text-end">
                  <button class="btn-save" @click="updateTitle1(item)">
                    <span v-if="updatingId === item.id">Đang lưu...</span>
                    <span v-else>Lưu thay đổi</span>
                  </button>
                </div>
                <hr v-if="index < listTitle1.length - 1" class="divider">
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="col-md-6 mb-4">
        <div class="card-box">
          <div class="card-header-custom">
            <span class="badge-custom info">Title 2</span>
            <h3>Góc Nhìn & Câu Chuyện</h3>
          </div>

          <div class="card-body-custom">
            <div v-if="loading2" class="text-center py-3">Đang tải dữ liệu...</div>

            <div v-else>
              <div v-for="(item, index) in listTitle2" :key="'t2-'+item.id" class="form-group-item">
                <div class="item-id">ID: #{{ item.id }}</div>

                <div class="mb-3">
                  <label>Tiêu đề phụ (Label nhỏ ở trên)</label>
                  <input type="text" v-model="item.subTitle" class="form-control-custom" placeholder="Ví dụ: GÓC NHÌN NGHỆ THUẬT">
                </div>

                <div class="mb-3">
                  <label>Tiêu đề chính (Chữ to)</label>
                  <input type="text" v-model="item.mainTitle" class="form-control-custom" placeholder="Ví dụ: Câu Chuyện Đằng Sau...">
                </div>

                <div class="text-end">
                  <button class="btn-save btn-info-custom" @click="updateTitle2(item)">
                    <span v-if="updatingId === item.id">Đang lưu...</span>
                    <span v-else>Lưu thay đổi</span>
                  </button>
                </div>
                <hr v-if="index < listTitle2.length - 1" class="divider">
              </div>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

// STATE
const listTitle1 = ref([]);
const listTitle2 = ref([]);
const loading1 = ref(false);
const loading2 = ref(false);
const updatingId = ref(null);

// --- FETCH DATA (Giữ nguyên Public API để lấy dữ liệu hiển thị) ---
const fetchData = async () => {
  loading1.value = true;
  loading2.value = true;
  try {
    const [res1, res2] = await Promise.all([
      axios.get('/api/content/homepage-title-1'),
      axios.get('/api/content/homepage-title-2')
    ]);
    listTitle1.value = res1.data;
    listTitle2.value = res2.data;
  } catch (error) {
    console.error("Lỗi tải dữ liệu:", error);
  } finally {
    loading1.value = false;
    loading2.value = false;
  }
};

// --- UPDATE TITLE 1 (Gọi về Admin API) ---
const updateTitle1 = async (item) => {
  if(!confirm("Bạn có chắc muốn lưu thay đổi cho mục này?")) return;

  updatingId.value = item.id;
  try {
    // SỬA URL: /api/admin/...
    await axios.put(`/api/admin/content/homepage-title-1/${item.id}`, item);
    alert("Cập nhật Title 1 thành công!");
  } catch (error) {
    console.error(error);
    alert("Lỗi khi cập nhật! (Kiểm tra quyền Admin)");
  } finally {
    updatingId.value = null;
  }
};

// --- UPDATE TITLE 2 (Gọi về Admin API) ---
const updateTitle2 = async (item) => {
  if(!confirm("Bạn có chắc muốn lưu thay đổi cho mục này?")) return;

  updatingId.value = item.id;
  try {
    // SỬA URL: /api/admin/...
    await axios.put(`/api/admin/content/homepage-title-2/${item.id}`, item);
    alert("Cập nhật Title 2 thành công!");
  } catch (error) {
    console.error(error);
    alert("Lỗi khi cập nhật! (Kiểm tra quyền Admin)");
  } finally {
    updatingId.value = null;
  }
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
/* GENERAL LAYOUT */
.design-studio { font-family: 'Inter', sans-serif; color: #172b4d; }

.section-intro { margin-bottom: 30px; }
.section-intro h2 { font-family: 'Playfair Display', serif; font-size: 24px; font-weight: 700; margin-bottom: 5px; }
.section-intro p { color: #6b778c; font-size: 14px; }

/* CARD STYLES */
.card-box { background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); border: 1px solid #ebecf0; height: 100%; transition: transform 0.2s; }
.card-box:hover { transform: translateY(-2px); box-shadow: 0 8px 16px rgba(0,0,0,0.08); }

.card-header-custom { padding: 20px 25px; border-bottom: 1px solid #ebecf0; background: #fafbfc; border-top-left-radius: 12px; border-top-right-radius: 12px; }
.card-header-custom h3 { font-size: 16px; font-weight: 700; margin: 10px 0 0; color: #172b4d; }

.badge-custom { background: #0052cc; color: #fff; font-size: 10px; font-weight: 700; text-transform: uppercase; padding: 4px 8px; border-radius: 4px; letter-spacing: 1px; }
.badge-custom.info { background: #00b8d9; }

.card-body-custom { padding: 25px; }

/* FORM STYLES */
.form-group-item { position: relative; }
.item-id { position: absolute; top: 0; right: 0; font-size: 11px; color: #97a0af; font-weight: 600; background: #f4f5f7; padding: 2px 6px; border-radius: 4px; }

label { display: block; font-size: 12px; font-weight: 600; color: #5e6c84; margin-bottom: 6px; text-transform: uppercase; }

.form-control-custom { width: 100%; padding: 10px 12px; border: 2px solid #dfe1e6; border-radius: 6px; font-size: 14px; font-family: 'Inter', sans-serif; color: #172b4d; transition: all 0.2s; }
.form-control-custom:focus { border-color: #0052cc; outline: none; background: #fff; }

.divider { border: 0; border-top: 1px dashed #dfe1e6; margin: 25px 0; }

/* BUTTONS */
.btn-save { background: #0052cc; color: #fff; border: none; padding: 8px 16px; border-radius: 6px; font-weight: 600; font-size: 13px; cursor: pointer; transition: background 0.2s; }
.btn-save:hover { background: #0747a6; }
.btn-info-custom { background: #00b8d9; }
.btn-info-custom:hover { background: #00a3bf; }
</style>