<template>
  <div class="admin-studio mt-5">

    <!-- 1. SIDEBAR: NAVIGATION -->
    <aside class="sidebar">
      <div class="brand">
        <h1>AG. STUDIO</h1>
        <span class="version">v1.0.0</span>
      </div>

      <div class="nav-group">
        <label>Core Data</label>
        <a href="#" :class="{ active: activeTab === 'dashboard' }" @click.prevent="activeTab = 'dashboard'">
          <span class="icon">◎</span> Dashboard & Logs
        </a>
      </div>

      <div class="nav-group">
        <label>Thực Thể (Entities)</label>
        <a href="#" :class="{ active: activeTab === 'users' }" @click.prevent="activeTab = 'users'">
          <span class="icon">☺</span> Users (Người dùng)
        </a>
        <a href="#" :class="{ active: activeTab === 'artists' }" @click.prevent="activeTab = 'artists'">
          <span class="icon">◈</span> Artists (Họa sĩ)
        </a>
        <a href="#" :class="{ active: activeTab === 'collections' }" @click.prevent="activeTab = 'collections'">
          <span class="icon">◫</span> Collections (BST)
        </a>
        <a href="#" :class="{ active: activeTab === 'artworks' }" @click.prevent="activeTab = 'artworks'">
          <span class="icon">🖼</span> Artworks (Tranh)
        </a>
        <a href="#" :class="{ active: activeTab === 'posts' }" @click.prevent="activeTab = 'posts'">
          <span class="icon">✎</span> Posts (Bài viết)
        </a>
      </div>

      <div class="nav-group">
        <label>Tương Tác & Báo Cáo</label>
        <a href="#" :class="{ active: activeTab === 'comments' }" @click.prevent="activeTab = 'comments'">
          <span class="icon">💬</span> Comments
        </a>
        <a href="#" :class="{ active: activeTab === 'logs' }" @click.prevent="activeTab = 'logs'">
          <span class="icon">⚡</span> System Logs
        </a>
      </div>
    </aside>

    <!-- 2. MAIN CONTENT AREA -->
    <main class="main-content">

      <!-- TOP HEADER -->
      <header class="top-header">
        <div class="breadcrumbs">
          <span>Admin</span> / <span class="current">{{ getTabTitle }}</span>
        </div>
        <div class="admin-actions">
          <button class="btn-icon">🔔</button>
          <div class="profile-mini">
            <img src="https://lh3.googleusercontent.com/a/default-user=s96-c" alt="Admin">
            <span>Em Yêu</span>
          </div>
        </div>
      </header>

      <!-- DYNAMIC CONTENT VIEW -->
      <div class="content-body">

        <!-- HEADER CỦA TAB -->
        <div class="view-header" v-if="activeTab !== 'dashboard'">
          <div class="view-info">
            <h2>Quản Lý {{ getTabTitle }}</h2>
            <p>Danh sách và thao tác dữ liệu hệ thống</p>
          </div>
          <div class="view-actions">
            <div class="search-box">
              <span class="icon">🔍</span>
              <input type="text" placeholder="Tìm kiếm...">
            </div>
            <button class="btn-create" @click="openModal('create')">
              + Tạo Mới
            </button>
          </div>
        </div>

        <!-- VIEW 1: DASHBOARD (Thống kê từ Logs) -->
        <div v-if="activeTab === 'dashboard'" class="dashboard-view reveal-up">
          <div class="stats-cards">
            <div class="card">
              <h3>Tổng Views</h3>
              <div class="num">125.4K</div>
              <div class="sub">Table: view_logs</div>
            </div>
            <div class="card">
              <h3>Tổng Likes</h3>
              <div class="num">4.2K</div>
              <div class="sub">Table: likes</div>
            </div>
            <div class="card">
              <h3>Shares</h3>
              <div class="num">890</div>
              <div class="sub">Table: share_logs</div>
            </div>
            <div class="card highlight">
              <h3>Admin Actions</h3>
              <div class="num">56</div>
              <div class="sub">Table: admin_logs</div>
            </div>
          </div>

          <!-- Bảng Report mẫu -->
          <div class="panel mt-4">
            <div class="panel-head">Báo Cáo Hoạt Động Gần Đây (view_logs)</div>
            <table class="data-table">
              <thead><tr><th>ID</th><th>Target</th><th>IP Address</th><th>Thời gian</th></tr></thead>
              <tbody>
              <tr v-for="i in 5" :key="i">
                <td>#{{ 1000 + i }}</td>
                <td><span class="tag">ARTWORK</span> ID: 45</td>
                <td>192.168.1.{{ i }}</td>
                <td>2026-01-09 10:30</td>
              </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- VIEW 2: USERS TABLE -->
        <div v-else-if="activeTab === 'users'" class="table-view reveal-up">
          <table class="data-table">
            <thead>
            <tr>
              <th>ID</th>
              <th>User Info (Email/Name)</th>
              <th>Provider</th>
              <th>Role</th>
              <th>Created At</th>
              <th class="text-right">Actions</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="user in mockUsers" :key="user.id">
              <td>#{{ user.id }}</td>
              <td>
                <div class="user-cell">
                  <img :src="user.avatar_url || 'https://via.placeholder.com/40'" class="avatar">
                  <div>
                    <div class="fw-bold">{{ user.full_name }}</div>
                    <div class="text-muted">{{ user.email }}</div>
                  </div>
                </div>
              </td>
              <td><span class="badge" :class="user.provider.toLowerCase()">{{ user.provider }}</span></td>
              <td><span class="role-badge" :class="user.role.toLowerCase()">{{ user.role }}</span></td>
              <td>{{ formatDate(user.created_at) }}</td>
              <td class="text-right">
                <button class="btn-action edit" @click="openModal('edit', user)">✎</button>
                <button class="btn-action delete">×</button>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <!-- VIEW 3: ARTWORKS TABLE -->
        <div v-else-if="activeTab === 'artworks'" class="table-view reveal-up">
          <table class="data-table">
            <thead>
            <tr>
              <th>ID</th>
              <th width="80">Image</th>
              <th>Title</th>
              <th>Artist</th>
              <th>Collection</th>
              <th>Views</th>
              <th class="text-right">Actions</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="art in mockArtworks" :key="art.id">
              <td>#{{ art.id }}</td>
              <td><img :src="art.image_url" class="thumb-art"></td>
              <td class="fw-bold">{{ art.title }}</td>
              <td>{{ art.artist_name }}</td>
              <td>{{ art.collection_name || '—' }}</td>
              <td>{{ art.view_count }}</td>
              <td class="text-right">
                <button class="btn-action view">👁</button>
                <button class="btn-action edit">✎</button>
                <button class="btn-action delete">×</button>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <!-- GENERIC EMPTY STATE FOR OTHER TABS -->
        <div v-else class="empty-placeholder reveal-up">
          <div class="icon-placeholder">📂</div>
          <h3>Quản lý {{ getTabTitle }}</h3>
          <p>Giao diện bảng (Table) tương tự Artworks/Users sẽ hiển thị ở đây.</p>
          <p class="text-muted">Kết nối API để load dữ liệu từ bảng <strong>{{ activeTab }}</strong></p>
        </div>

      </div>
    </main>

    <!-- 3. MODAL (CRUD FORM) -->
    <div v-if="showModal" class="modal-backdrop" @click.self="closeModal">
      <div class="modal-panel reveal-up">
        <div class="modal-header">
          <h3>{{ modalMode === 'create' ? 'Tạo Mới' : 'Chỉnh Sửa' }} {{ getTabTitle }}</h3>
          <button class="btn-close" @click="closeModal">✕</button>
        </div>

        <div class="modal-body">
          <!-- Form động: Tùy tab mà hiện field khác nhau -->
          <form @submit.prevent="saveData">

            <!-- Trường cho Users -->
            <div v-if="activeTab === 'users'">
              <div class="form-group">
                <label>Email</label>
                <input type="email" class="form-control" placeholder="user@example.com">
              </div>
              <div class="form-group">
                <label>Full Name</label>
                <input type="text" class="form-control" placeholder="Tên đầy đủ">
              </div>
              <div class="form-group">
                <label>Role</label>
                <select class="form-control"><option>USER</option><option>ADMIN</option></select>
              </div>
            </div>

            <!-- Trường cho Artworks -->
            <div v-if="activeTab === 'artworks'">
              <div class="form-group">
                <label>Tiêu đề tác phẩm (Title)</label>
                <input type="text" class="form-control" placeholder="Nhập tên tranh...">
              </div>
              <div class="form-group">
                <label>Hình ảnh (Image URL)</label>
                <div class="upload-area">Kéo thả ảnh hoặc dán link</div>
              </div>
              <div class="row">
                <div class="col-6 form-group">
                  <label>Họa sĩ (Artist ID)</label>
                  <select class="form-control"><option>Chọn họa sĩ...</option></select>
                </div>
                <div class="col-6 form-group">
                  <label>Bộ sưu tập (Collection ID)</label>
                  <select class="form-control"><option>Chọn BST...</option></select>
                </div>
              </div>
              <div class="form-group">
                <label>Mô tả (Description)</label>
                <textarea class="form-control" rows="4"></textarea>
              </div>
            </div>

            <!-- Generic Fields -->
            <div v-if="activeTab !== 'users' && activeTab !== 'artworks'">
              <p>Form dynamic cho bảng <strong>{{ activeTab }}</strong> sẽ được render tại đây.</p>
            </div>

            <div class="modal-footer">
              <button type="button" class="btn-cancel" @click="closeModal">Hủy bỏ</button>
              <button type="submit" class="btn-save">Lưu Dữ Liệu</button>
            </div>
          </form>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import axios from 'axios';
import { ref, computed ,watch} from 'vue';
//HỨNG DỮ LIỆU
const collections = ref([]);
const posts = ref([]);
const loading = ref(false);

const fetchCollections = async () => {
  loading.value = true;
  try {
    const res = await axios.get('/api/collections');
    collections.value = res.data;
  } catch (e) {
    console.error('Lỗi load collections', e);
  } finally {
    loading.value = false;
  }
};

const fetchPosts = async () => {
  loading.value = true;
  try {
    const res = await axios.get('/api/posts');
    posts.value = res.data;
  } catch (e) {
    console.error('Lỗi load posts', e);
  } finally {
    loading.value = false;
  }
};




// --- STATE ---
const activeTab = ref('dashboard'); // Tab mặc định
const showModal = ref(false);
const modalMode = ref('create'); // 'create' | 'edit'
const selectedItem = ref(null);

// --- MOCK DATA ---
const mockUsers = ref([
  { id: 1, email: 'emyeu@gmail.com', full_name: 'Em Yêu', avatar_url: 'https://lh3.googleusercontent.com/a/default-user=s96-c', provider: 'GOOGLE', role: 'ADMIN', created_at: '2024-01-01' },
  { id: 2, email: 'user@test.com', full_name: 'Nguyen Van A', avatar_url: '', provider: 'LOCAL', role: 'USER', created_at: '2024-02-15' },
]);

const mockArtworks = ref([
  { id: 101, title: 'Giấc Mơ Màu Lam', image_url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807632/108_egeqhu.jpg', artist_name: 'Lê Thiết Cương', collection_name: 'Mùa Thu', view_count: 1200 },
  { id: 102, title: 'Đêm Đầy Sao', image_url: 'https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807625/106_nbbrif.jpg', artist_name: 'Hồng Việt Dũng', collection_name: null, view_count: 530 },
]);

// --- COMPUTED ---
const getTabTitle = computed(() => {
  const titles = {
    dashboard: 'Dashboard',
    users: 'Người Dùng (Users)',
    artists: 'Họa Sĩ (Artists)',
    collections: 'Bộ Sưu Tập',
    artworks: 'Tác Phẩm Nghệ Thuật',
    posts: 'Bài Viết (Posts)',
    comments: 'Bình Luận',
    logs: 'Báo Cáo & Logs'
  };
  return titles[activeTab.value] || activeTab.value;
});

// --- METHODS ---
const openModal = (mode, item = null) => {
  modalMode.value = mode;
  selectedItem.value = item;
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
  selectedItem.value = null;
};

const saveData = () => {
  alert('Chức năng Lưu sẽ gọi API Backend!');
  closeModal();
};

const formatDate = (str) => new Date(str).toLocaleDateString('vi-VN');

</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@600;700&family=Inter:wght@300;400;500;600&display=swap');

/* --- LAYOUT & VARIABLES --- */
.admin-studio {
  display: flex;
  height: 100vh;
  background-color: #f4f5f7;
  font-family: 'Inter', sans-serif;
  color: #172b4d;
}

/* SIDEBAR */
.sidebar {
  width: 260px;
  background: #ffffff;
  border-right: 1px solid #dfe1e6;
  display: flex;
  flex-direction: column;
  padding: 24px 0;
  overflow-y: auto;
}

.brand { padding: 0 24px 30px; }
.brand h1 { font-family: 'Playfair Display', serif; font-size: 22px; margin: 0; letter-spacing: -0.5px; }
.version { font-size: 11px; color: #97a0af; font-weight: 600; }

.nav-group { margin-bottom: 25px; }
.nav-group label { display: block; padding: 0 24px 8px; font-size: 11px; font-weight: 700; text-transform: uppercase; color: #6b778c; letter-spacing: 0.5px; }
.nav-group a {
  display: flex; align-items: center; gap: 12px;
  padding: 10px 24px;
  text-decoration: none; color: #42526e;
  font-size: 14px; font-weight: 500;
  border-left: 3px solid transparent;
  transition: all 0.2s;
}
.nav-group a:hover { background: #f4f5f7; color: #172b4d; }
.nav-group a.active { background: #ebecf0; color: #0052cc; border-left-color: #0052cc; font-weight: 600; }
.nav-group .icon { width: 20px; text-align: center; }

/* MAIN CONTENT */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-header {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #dfe1e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
}
.breadcrumbs { font-size: 14px; color: #6b778c; }
.breadcrumbs .current { color: #172b4d; font-weight: 600; }

.admin-actions { display: flex; align-items: center; gap: 20px; }
.profile-mini { display: flex; align-items: center; gap: 10px; font-size: 14px; font-weight: 500; }
.profile-mini img { width: 32px; height: 32px; border-radius: 50%; }

/* CONTENT BODY */
.content-body { flex: 1; padding: 30px; overflow-y: auto; }

.view-header { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 30px; }
.view-info h2 { font-family: 'Playfair Display', serif; margin: 0; font-size: 28px; }
.view-info p { margin: 5px 0 0; color: #6b778c; font-size: 14px; }

.view-actions { display: flex; gap: 15px; }
.search-box { display: flex; align-items: center; background: #fff; border: 1px solid #dfe1e6; border-radius: 4px; padding: 0 10px; }
.search-box input { border: none; padding: 8px; outline: none; font-size: 14px; }
.btn-create { background: #0052cc; color: #fff; border: none; padding: 8px 20px; border-radius: 4px; font-weight: 600; cursor: pointer; transition: background 0.2s; }
.btn-create:hover { background: #0747a6; }

/* DASHBOARD STATS */
.stats-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; margin-bottom: 30px; }
.card { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
.card h3 { margin: 0 0 10px; font-size: 12px; text-transform: uppercase; color: #6b778c; }
.card .num { font-size: 28px; font-weight: 700; color: #172b4d; margin-bottom: 5px; }
.card .sub { font-size: 12px; color: #2ecc71; font-family: monospace; }
.card.highlight { background: #0052cc; }
.card.highlight h3, .card.highlight .num { color: #fff; }
.card.highlight .sub { color: #b3d4ff; }

/* DATA TABLES */
.table-view, .panel { background: #fff; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); overflow: hidden; }
.panel-head { padding: 15px 20px; font-weight: 600; border-bottom: 1px solid #dfe1e6; background: #fafbfc; }
.data-table { width: 100%; border-collapse: collapse; }
.data-table th { background: #fafbfc; text-align: left; padding: 12px 20px; font-size: 12px; text-transform: uppercase; color: #6b778c; font-weight: 700; border-bottom: 1px solid #dfe1e6; }
.data-table td { padding: 12px 20px; border-bottom: 1px solid #dfe1e6; font-size: 14px; vertical-align: middle; }
.data-table tr:hover { background: #f4f5f7; }

/* Custom Cells */
.user-cell { display: flex; align-items: center; gap: 10px; }
.avatar { width: 36px; height: 36px; border-radius: 50%; }
.thumb-art { width: 50px; height: 50px; object-fit: cover; border-radius: 4px; border: 1px solid #eee; }
.fw-bold { font-weight: 600; }
.text-muted { font-size: 12px; color: #6b778c; }
.text-right { text-align: right; }

/* Badges */
.badge { padding: 2px 8px; border-radius: 10px; font-size: 11px; font-weight: 700; background: #dfe1e6; color: #42526e; }
.badge.google { background: #e3fcef; color: #006644; }
.role-badge { font-weight: 700; font-size: 11px; }
.role-badge.admin { color: #ff5630; }
.tag { background: #ebecf0; padding: 2px 5px; border-radius: 3px; font-size: 10px; font-weight: 700; }

/* Action Buttons */
.btn-action { background: none; border: none; cursor: pointer; color: #6b778c; padding: 5px; font-size: 16px; transition: color 0.2s; }
.btn-action.edit:hover { color: #0052cc; }
.btn-action.delete:hover { color: #de350b; }
.btn-action.view:hover { color: #00875a; }

/* EMPTY STATE */
.empty-placeholder { text-align: center; padding: 80px 0; color: #6b778c; }
.icon-placeholder { font-size: 48px; margin-bottom: 20px; opacity: 0.5; }

/* MODAL */
.modal-backdrop { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(9,30,66,0.54); z-index: 999; display: flex; justify-content: center; align-items: center; }
.modal-panel { background: #fff; width: 600px; max-width: 90%; max-height: 90vh; border-radius: 8px; overflow: hidden; display: flex; flex-direction: column; }
.modal-header { padding: 20px 24px; border-bottom: 1px solid #dfe1e6; display: flex; justify-content: space-between; align-items: center; }
.modal-header h3 { margin: 0; font-size: 20px; font-weight: 600; }
.btn-close { border: none; background: none; font-size: 20px; cursor: pointer; color: #6b778c; }
.modal-body { padding: 24px; overflow-y: auto; }
.modal-footer { padding: 20px 24px; border-top: 1px solid #dfe1e6; display: flex; justify-content: flex-end; gap: 10px; }

/* Form Elements */
.form-group { margin-bottom: 20px; }
.form-group label { display: block; font-size: 12px; font-weight: 600; color: #42526e; margin-bottom: 6px; }
.form-control { width: 100%; padding: 10px; border: 2px solid #dfe1e6; border-radius: 4px; font-size: 14px; transition: border 0.2s; }
.form-control:focus { border-color: #0052cc; outline: none; }
.upload-area { border: 2px dashed #dfe1e6; padding: 30px; text-align: center; border-radius: 4px; color: #6b778c; cursor: pointer; }
.upload-area:hover { border-color: #0052cc; color: #0052cc; }

.btn-cancel { background: none; border: none; color: #42526e; font-weight: 500; cursor: pointer; padding: 10px 20px; }
.btn-save { background: #0052cc; color: #fff; border: none; border-radius: 3px; font-weight: 600; padding: 10px 20px; cursor: pointer; }

/* ANIMATION */
.reveal-up { animation: slideUp 0.4s ease-out; }
@keyframes slideUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
</style>