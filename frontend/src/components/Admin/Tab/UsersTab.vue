<template>
  <div class="view-container reveal-up">

    <div class="view-header-modern">
      <div class="view-info">
        <h2 class="title">Quản Lý Người Dùng</h2>
        <p class="subtitle">Tổng số: <b>{{ users.length }}</b> thành viên</p>
      </div>

      <div class="search-wrapper">
        <span class="search-icon">🔍</span>
        <input
            v-model="searchQuery"
            type="text"
            class="search-input"
            placeholder="Tìm theo tên, email hoặc ID..."
        >
      </div>
    </div>

    <div class="card-box">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>Đang tải dữ liệu...</p>
      </div>

      <div v-else>
        <div class="table-responsive">
          <table class="modern-table">
            <thead>
            <tr>
              <th width="80">ID</th>
              <th>Thông Tin Thành Viên</th>
              <th>Vai Trò</th>
              <th>Trạng Thái</th>
              <th class="text-end">Hành Động</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="user in paginatedUsers" :key="user.id">
              <td class="text-muted fw-bold">#{{ user.id }}</td>

              <td>
                <div class="user-profile">
                  <div class="avatar-wrapper">
                    <img
                        :src="user.avatarUrl || `https://ui-avatars.com/api/?name=${user.fullName}&background=random&color=fff&size=128`"
                        class="avatar-img"
                        alt="Avatar"
                    >
                  </div>
                  <div class="user-info">
                    <div class="user-name">{{ user.fullName }}</div>
                    <div class="user-email">{{ user.email }}</div>
                  </div>
                </div>
              </td>

              <td>
                  <span class="status-badge role"
                        :class="{
                      'role-admin': user.role === 'ADMIN',
                      'role-artist': user.role === 'ARTIST',
                      'role-user': user.role === 'USER'
                    }">
                    {{ user.role }}
                  </span>
              </td>

              <td>
                  <span class="status-badge status"
                        :class="user.status === 'ACTIVE' ? 'status-active' : 'status-blocked'">
                    <span class="dot"></span>
                    {{ user.status === 'ACTIVE' ? 'Hoạt Động' : 'Đã Khóa' }}
                  </span>
              </td>

              <td class="text-end">
                <div class="dropdown d-inline-block">
                  <button class="btn-icon" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                    <span class="dots">•••</span>
                  </button>
                  <ul class="dropdown-menu dropdown-menu-end shadow-sm border-0 custom-dropdown">
                    <li>
                      <a class="dropdown-item" href="#" @click.prevent="toggleUserStatus(user)">
                        <span class="icon">{{ user.status === 'ACTIVE' ? '🔒' : '🔓' }}</span>
                        {{ user.status === 'ACTIVE' ? 'Khóa Tài Khoản' : 'Mở Khóa' }}
                      </a>
                    </li>

                    <li><hr class="dropdown-divider"></li>

                    <li v-if="user.role === 'USER'">
                      <a class="dropdown-item text-primary-custom" href="#" @click.prevent="promoteToArtist(user.id)">
                        🎨 Cấp Quyền Họa Sĩ
                      </a>
                    </li>

                    <li v-if="user.role === 'ARTIST'">
                      <a class="dropdown-item text-danger-custom" href="#" @click.prevent="demoteToUser(user.id)">
                        ⬇️ Thu Hồi Quyền
                      </a>
                    </li>
                  </ul>
                </div>
              </td>
            </tr>

            <tr v-if="filteredUsers.length === 0">
              <td colspan="5" class="text-center py-5 text-muted">
                Không tìm thấy kết quả nào cho "{{ searchQuery }}"
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-if="!loading && filteredUsers.length > itemsPerPage" class="pagination-actions">

          <button v-if="hasMoreItems" class="btn-load-more" @click="loadMore">
            Xem thêm ({{ remainingItems }}) ↓
          </button>

          <button v-if="displayLimit > itemsPerPage" class="btn-collapse" @click="collapseList">
            Thu gọn ↑
          </button>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
/* --- 1. Imports --- */
import axios from 'axios';
import { ref, onMounted, computed, watch } from 'vue'; // THÊM watch

/* --- 2. Interface --- */
interface UserDTO {
  id: number;
  email: string;
  fullName: string;
  avatarUrl: string;
  role: string;
  status: string;
}

/* --- 3. State --- */
const users = ref<UserDTO[]>([]);
const loading = ref(false);
const searchQuery = ref('');

// PAGINATION CONFIG
const itemsPerPage = 9;
const displayLimit = ref(itemsPerPage);

/* --- 4. Computed Properties --- */
const filteredUsers = computed(() => {
  if (!searchQuery.value) return users.value;

  const lowerQuery = searchQuery.value.toLowerCase();
  return users.value.filter(u =>
      u.fullName?.toLowerCase().includes(lowerQuery) ||
      u.email?.toLowerCase().includes(lowerQuery) ||
      u.id.toString().includes(lowerQuery)
  );
});

// NEW: Cắt danh sách user theo giới hạn hiển thị
const paginatedUsers = computed(() => {
  return filteredUsers.value.slice(0, displayLimit.value);
});

// NEW: Kiểm tra còn item để load không
const hasMoreItems = computed(() => {
  return displayLimit.value < filteredUsers.value.length;
});

// NEW: Số lượng còn lại
const remainingItems = computed(() => {
  return filteredUsers.value.length - displayLimit.value;
});

/* --- 5. Pagination Actions --- */
const loadMore = () => {
  displayLimit.value += itemsPerPage;
};

const collapseList = () => {
  displayLimit.value = itemsPerPage;
  // Scroll nhẹ về đầu bảng user
  const table = document.querySelector('.card-box');
  if (table) table.scrollIntoView({ behavior: 'smooth' });
};

// Reset phân trang khi tìm kiếm
watch(searchQuery, () => {
  displayLimit.value = itemsPerPage;
});

/* --- 6. API Actions --- */

// GET: Lấy danh sách
const fetchData = async () => {
  loading.value = true;
  try {
    const res = await axios.get('/api/admin/users');
    users.value = res.data;
  } catch(e: any) {
    if (e.response && e.response.status === 403) {
      alert("Bạn không có quyền Admin! Hãy đăng nhập lại bằng tài khoản Admin.");
    }
  } finally {
    loading.value = false;
  }
};

// PATCH: Khóa/Mở khóa User
const toggleUserStatus = async (user: UserDTO) => {
  const actionName = user.status === 'ACTIVE' ? 'KHÓA' : 'MỞ KHÓA';
  if(!confirm(`Bạn có chắc muốn ${actionName} tài khoản ${user.email}?`)) return;

  try {
    const res = await axios.patch(`/api/admin/users/${user.id}/toggle-status`);
    const index = users.value.findIndex(u => u.id === user.id);
    if (index !== -1) users.value[index] = res.data;
    alert(`Đã ${actionName} thành công!`);
  } catch(e: any) {
    const msg = e.response?.data?.message || e.message || "Lỗi không xác định";
    alert(`Không thể thay đổi trạng thái. Lỗi: ${msg}`);
  }
}

// PATCH: Cấp quyền Artist
const promoteToArtist = async (id: number) => {
  if(!confirm("Xác nhận cấp quyền Họa Sĩ cho user này?")) return;
  try {
    const res = await axios.patch(`/api/admin/users/${id}/promote`);
    const index = users.value.findIndex(u => u.id === id);
    if (index !== -1) users.value[index] = res.data;
    alert("Đã nâng cấp lên Họa Sĩ!");
  } catch(e: any) {
    alert("Lỗi: " + (e.response?.data?.message || e.message));
  }
}

// PATCH: Thu hồi quyền
const demoteToUser = async (id: number) => {
  if(!confirm("Xác nhận thu hồi quyền Họa Sĩ?")) return;
  try {
    const res = await axios.patch(`/api/admin/users/${id}/demote`);
    const index = users.value.findIndex(u => u.id === id);
    if (index !== -1) users.value[index] = res.data;
    alert("Đã thu hồi quyền thành công!");
  } catch(e: any) {
    alert("Lỗi: " + (e.response?.data?.message || e.message));
  }
}

onMounted(() => fetchData());
</script>

<style scoped>
/* --- Layout Header --- */
.view-header-modern { display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px; flex-wrap: wrap; gap: 15px; }
.title { font-size: 24px; font-weight: 700; color: #1e293b; margin: 0; }
.subtitle { font-size: 14px; color: #64748b; margin: 5px 0 0; }

/* --- Search Box --- */
.search-wrapper { position: relative; width: 300px; max-width: 100%; }
.search-icon { position: absolute; left: 12px; top: 50%; transform: translateY(-50%); color: #94a3b8; font-size: 14px; }
.search-input { width: 100%; padding: 10px 10px 10px 36px; border: 1px solid #e2e8f0; border-radius: 8px; background: #fff; font-size: 14px; transition: all 0.2s; outline: none; }
.search-input:focus { border-color: #3b82f6; box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1); }

/* --- Card & Table --- */
.card-box { background: #fff; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); border: 1px solid #f1f5f9; overflow: hidden; padding-bottom: 15px; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table th { background: #f8fafc; color: #64748b; font-weight: 600; font-size: 12px; text-transform: uppercase; padding: 14px 24px; border-bottom: 1px solid #e2e8f0; letter-spacing: 0.5px; }
.modern-table td { padding: 16px 24px; border-bottom: 1px solid #f1f5f9; vertical-align: middle; }
.modern-table tr:last-child td { border-bottom: none; }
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
  border-radius: 30px;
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

/* --- User Profile Info --- */
.user-profile { display: flex; align-items: center; gap: 12px; }
.avatar-wrapper { width: 40px; height: 40px; border-radius: 50%; padding: 2px; border: 1px solid #e2e8f0; }
.avatar-img { width: 100%; height: 100%; object-fit: cover; border-radius: 50%; }
.user-name { font-weight: 600; color: #334155; font-size: 14px; }
.user-email { color: #94a3b8; font-size: 12px; }

/* --- Badges --- */
.status-badge { display: inline-flex; align-items: center; gap: 6px; padding: 4px 10px; border-radius: 20px; font-size: 11px; font-weight: 600; }
.role-admin { background: #fee2e2; color: #dc2626; }
.role-artist { background: #e0e7ff; color: #4f46e5; }
.role-user { background: #f1f5f9; color: #64748b; }
.status-active { background: #dcfce7; color: #166534; }
.status-blocked { background: #f3f4f6; color: #6b7280; }
.dot { width: 6px; height: 6px; border-radius: 50%; background-color: currentColor; }

/* --- Action Button --- */
.btn-icon { width: 32px; height: 32px; border: 1px solid transparent; background: transparent; border-radius: 6px; color: #94a3b8; display: flex; align-items: center; justify-content: center; transition: all 0.2s; cursor: pointer; }
.btn-icon:hover { background: #f1f5f9; color: #334155; }
.dots { font-weight: bold; padding-bottom: 6px; font-size: 18px; }

/* --- Dropdown Menu --- */
.custom-dropdown { border-radius: 8px; overflow: hidden; font-size: 13px; }
.dropdown-item { padding: 8px 16px; display: flex; align-items: center; gap: 8px; }
.dropdown-item:hover { background: #f8fafc; }
.text-primary-custom { color: #0052cc; font-weight: 500; }
.text-danger-custom { color: #dc2626; font-weight: 500; }
.icon { font-size: 14px; }

/* --- Loading --- */
.loading-state { padding: 40px; text-align: center; color: #94a3b8; }
.spinner { width: 30px; height: 30px; border: 3px solid #e2e8f0; border-top-color: #3b82f6; border-radius: 50%; margin: 0 auto 10px; animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
</style>