<template>
  <div class="admin-studio" style="margin-top: 7rem;">
    <aside class="sidebar">
      <div class="brand">
        <h1>AG. STUDIO</h1>
        <span class="version">v1.0.0</span>
      </div>

      <div class="nav-group">
        <label>Tổng Quan</label>
        <router-link to="/admin/dashboard" class="nav-link" active-class="active">
          <span class="icon">📊</span> Bảng Điều Khiển
        </router-link>
      </div>

      <div class="nav-group">
        <label>Quản Lý Dữ Liệu</label>
        <router-link to="/admin/users" class="nav-link" active-class="active">
          <span class="icon">👥</span> Người Dùng
        </router-link>

        <router-link to="/admin/artistsTab" class="nav-link" active-class="active">
          <span class="icon">🎨</span> Họa Sĩ
        </router-link>

        <router-link to="/admin/collectionsTab" class="nav-link" active-class="active">
          <span class="icon">📂</span> Bộ Sưu Tập
        </router-link>

        <router-link to="/admin/artworksTab" class="nav-link" active-class="active">
          <span class="icon">🖼</span> Tác Phẩm
        </router-link>

        <router-link to="/admin/postsTab" class="nav-link" active-class="active">
          <span class="icon">📝</span> Bài Viết
        </router-link>
      </div>
    </aside>

    <main class="main-content">
      <header class="top-header">
        <div class="breadcrumbs">
          <span>Hệ Thống</span> / <span class="current">{{ pageTitle }}</span>
        </div>
        <div class="admin-actions">
          <div class="profile-mini">
            <img :src="userStore.user?.avatarUrl || 'https://via.placeholder.com/40'" alt="Admin">
            <span>{{ userStore.user?.fullName || 'Admin' }}</span>
          </div>
        </div>
      </header>

      <div class="content-body">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router'; // Dùng useRoute để lấy thông tin URL
import { useUserStore } from '@/stores/userStore';

const route = useRoute();
const userStore = useUserStore();

// Tự động tính tiêu đề dựa trên đường dẫn hiện tại
const pageTitle = computed(() => {
  const path = route.path; // Ví dụ: /admin/users

  if (path.includes('dashboard')) return 'Bảng Thống Kê';
  if (path.includes('users')) return 'Quản Lý Người Dùng';
  if (path.includes('artists')) return 'Quản Lý Họa Sĩ';
  if (path.includes('collections')) return 'Bộ Sưu Tập';
  if (path.includes('artworks')) return 'Tác Phẩm';
  if (path.includes('posts')) return 'Bài Viết';

  return 'Quản Trị Hệ Thống';
});
</script>
<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@600;700&family=Inter:wght@300;400;500;600&display=swap');

/* Sửa height thành min-height để nội dung không bị cắt nếu màn hình dài */
.admin-studio {
  display: flex;
  min-height: 100vh; /* Đổi height thành min-height */
  background-color: #f4f5f7;
  font-family: 'Inter', sans-serif;
  color: #172b4d;
}

/* --- SỬA SIDEBAR Ở ĐÂY --- */
.sidebar {
  width: 260px;
  background: #ffffff;
  border-right: 1px solid #dfe1e6;
  display: flex;
  flex-direction: column;
  padding: 24px 0;

  /* Giữ cố định vị trí */
  position: fixed;
  top: 7rem;

  /* Thay đổi quan trọng: Bỏ bottom: 0, dùng height: fit-content */
  /* bottom: 0;  <-- Xóa dòng cũ này đi */
  height: fit-content; /* Chiều cao vừa khít nội dung */
  max-height: calc(100vh - 9rem); /* Giới hạn chiều cao để không bị tràn nếu menu quá dài */

  z-index: 100;
  overflow-y: auto;

  /* Trang trí thêm cho đẹp vì nó ngắn lại */
  border-bottom: 1px solid #dfe1e6;
  border-bottom-right-radius: 12px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05); /* Đổ bóng nhẹ */
}

.brand { padding: 0 24px 30px; }
.brand h1 { font-family: 'Playfair Display', serif; font-size: 22px; margin: 0; }
.version { font-size: 11px; color: #97a0af; font-weight: 600; }
.nav-group { margin-bottom: 25px; }
.nav-group label { display: block; padding: 0 24px 8px; font-size: 11px; font-weight: 700; text-transform: uppercase; color: #6b778c; }

.nav-link { display: flex; align-items: center; gap: 12px; padding: 10px 24px; text-decoration: none; color: #42526e; font-size: 14px; font-weight: 500; border-left: 3px solid transparent; transition: 0.2s; }
.nav-link:hover { background: #f4f5f7; color: #172b4d; }
.nav-link.active { background: #ebecf0; color: #0052cc; border-left-color: #0052cc; font-weight: 600; }

/* Main content */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  margin-left: 260px;
  min-height: calc(100vh - 7rem); /* Đảm bảo chiều cao tối thiểu */
  overflow: visible; /* Để footer bên ngoài hiển thị được */
}

.top-header { height: 60px; background: #fff; border-bottom: 1px solid #dfe1e6; display: flex; align-items: center; justify-content: space-between; padding: 0 30px; }
.content-body { flex: 1; padding: 30px; }

/* Animation */
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

/* Avatar Admin */
.profile-mini { display: flex; align-items: center; gap: 10px; cursor: pointer; }
.profile-mini img { width: 36px; height: 36px; border-radius: 50%; object-fit: cover; border: 1px solid #dfe1e6; }
.profile-mini span { font-weight: 600; font-size: 14px; color: #172b4d; }
</style>