<template>
  <div class="admin-studio "style="margin-top: 7rem;">

    <aside class="sidebar">
      <div class="brand">
        <h1>AG. STUDIO</h1>
        <span class="version">v1.0.0</span>
      </div>

      <div class="nav-group">
        <label>Tổng Quan</label>
        <a href="#" :class="{ active: activeTab === 'dashboard' }" @click.prevent="activeTab = 'dashboard'">
          <span class="icon">📊</span> Bảng Điều Khiển
        </a>
      </div>

      <div class="nav-group">
        <label>Quản Lý Dữ Liệu</label>
        <a href="#" :class="{ active: activeTab === 'users' }" @click.prevent="activeTab = 'users'">
          <span class="icon">👥</span> Người Dùng
        </a>
        <a href="#" :class="{ active: activeTab === 'artists' }" @click.prevent="activeTab = 'artists'">
          <span class="icon">🎨</span> Họa Sĩ
        </a>
        <a href="#" :class="{ active: activeTab === 'collections' }" @click.prevent="activeTab = 'collections'">
          <span class="icon">📂</span> Bộ Sưu Tập
        </a>
        <a href="#" :class="{ active: activeTab === 'artworks' }" @click.prevent="activeTab = 'artworks'">
          <span class="icon">🖼</span> Tác Phẩm
        </a>
        <a href="#" :class="{ active: activeTab === 'posts' }" @click.prevent="activeTab = 'posts'">
          <span class="icon">📝</span> Bài Viết
        </a>
      </div>
    </aside>

    <main class="main-content">
      <header class="top-header">
        <div class="breadcrumbs">
          <span>Hệ Thống</span> / <span class="current">{{ getTabTitle }}</span>
        </div>
        <div class="admin-actions">
          <div class="profile-mini">
            <img src="https://via.placeholder.com/40" alt="Admin">
            <span>Admin</span>
          </div>
        </div>
      </header>

      <div class="content-body">

        <div class="view-header" v-if="activeTab !== 'dashboard'">
          <div class="view-info">
            <h2>Quản Lý {{ getTabTitle }}</h2>
            <p>Danh sách dữ liệu hệ thống</p>
          </div>
          <div class="view-actions" v-if="activeTab !== 'users'">
            <button class="btn-create" @click="openModal('create')">
              + Thêm Mới
            </button>
          </div>
        </div>

        <div v-if="activeTab === 'dashboard'" class="dashboard-view reveal-up">

          <div class="stats-cards">
            <div class="card highlight">
              <h3>Tổng Lượt Xem (Artworks)</h3>
              <div class="num">{{ formatNumber(stats.totalViews) }}</div>
              <div class="sub">View Logs</div>
            </div>
            <div class="card">
              <h3>Tổng Tác Phẩm</h3>
              <div class="num">{{ artworks.length }}</div>
              <div class="sub">Hệ thống</div>
            </div>
            <div class="card">
              <h3>Tổng Người Dùng</h3>
              <div class="num">{{ users.length }}</div>
              <div class="sub">Hệ thống</div>
            </div>
          </div>

          <div class="row mt-4">
            <div class="col-md-12">
              <div class="card p-0">
                <div class="card-header bg-white border-bottom p-3">
                  <h5 class="m-0">🔥 Top Tác Phẩm Lan Tỏa Nhất</h5>
                </div>
                <table class="data-table">
                  <thead>
                  <tr>
                    <th>Tên Tác Phẩm</th>
                    <th>Lượt Share</th>
                  </tr>
                  </thead>
                  <tbody>
                  <tr v-for="(item, idx) in shareReport" :key="idx">
                    <td class="fw-bold">{{ item.artworkTitle || 'Artwork #' + item.artworkId }}</td>
                    <td>
                        <span class="badge bg-info text-white" style="font-size: 14px;">
                          {{ item.shareCount }}
                        </span>
                    </td>
                  </tr>
                  <tr v-if="shareReport.length === 0">
                    <td colspan="2" class="text-center p-4">Chưa có dữ liệu share.</td>
                  </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>

          <div class="row mt-4">
            <div class="col-md-12">
              <div class="card p-0">
                <div class="card-header bg-white border-bottom p-3">
                  <h5 class="m-0">👁 Thống Kê Lượt Xem Chi Tiết</h5>
                </div>
                <div style="max-height: 400px; overflow-y: auto;">
                  <table class="data-table">
                    <thead>
                    <tr>
                      <th width="50">ID</th>
                      <th>Tên Tác Phẩm</th>
                      <th>Lượt Xem</th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr v-for="art in artworks" :key="art.id">
                      <td>{{ art.id }}</td>
                      <td>
                        <div class="d-flex align-items-center gap-2">
                          <img :src="art.imageUrl || 'https://via.placeholder.com/30'" class="avatar rounded" style="width:30px; height:30px;">
                          <span>{{ art.title }}</span>
                        </div>
                      </td>
                      <td>
                        <span class="fw-bold text-primary">{{ art.viewCount || 0 }}</span>
                      </td>
                    </tr>
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else-if="activeTab === 'users'" class="table-view reveal-up">
          <div v-if="loading" class="text-center p-4">Đang tải dữ liệu...</div>
          <table v-else class="data-table">
            <thead>
            <tr>
              <th>ID</th>
              <th>Thông Tin</th>
              <th>Nguồn</th>
              <th>Vai Trò</th>
              <th>Trạng Thái</th>
              <th>Ngày Tạo</th>
              <th class="text-right">Thao Tác</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="user in users" :key="user.id">
              <td>#{{ user.id }}</td>
              <td>
                <div class="user-cell">
                  <img :src="user.avatarUrl || 'https://via.placeholder.com/40'" class="avatar">
                  <div>
                    <div class="fw-bold">{{ user.fullName }}</div>
                    <div class="text-muted" style="font-size: 11px;">{{ user.email }}</div>
                  </div>
                </div>
              </td>
              <td><span class="badge bg-light text-dark">{{ user.provider }}</span></td>
              <td>
                <span class="badge" :class="user.role === 'ADMIN' ? 'bg-danger' : (user.role === 'ARTIST' ? 'bg-info' : 'bg-primary')">
                  {{ user.role }}
                </span>
              </td>
              <td>
                <span class="badge" :class="user.status === 'ACTIVE' ? 'bg-success' : 'bg-secondary'">
                  {{ user.status === 'ACTIVE' ? 'Hoạt Động' : 'Đã Khóa' }}
                </span>
              </td>
              <td>{{ formatDate(user.createdAt) }}</td>
              <td class="text-right">
                <div class="dropdown d-inline-block">
                  <button class="btn-action" title="Tùy chọn" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                    ⚙️
                  </button>
                  <ul class="dropdown-menu dropdown-menu-end shadow border-0">
                    <li>
                      <a class="dropdown-item" href="#" @click.prevent="toggleUserStatus(user.id)">
                        {{ user.status === 'ACTIVE' ? '🔒 Khóa Tài Khoản' : '🔓 Mở Khóa' }}
                      </a>
                    </li>
                    <li><hr class="dropdown-divider"></li>
                    <li v-if="user.role === 'USER'">
                      <a class="dropdown-item text-primary" href="#" @click.prevent="promoteToArtist(user.id)">
                        🎨 Cấp Quyền Họa Sĩ
                      </a>
                    </li>
                    <li v-if="user.role === 'ARTIST'">
                      <a class="dropdown-item text-danger" href="#" @click.prevent="demoteToUser(user.id)">
                        ⬇️ Thu Hồi Quyền Họa Sĩ
                      </a>
                    </li>
                  </ul>
                </div>
              </td>
            </tr>
            <tr v-if="users.length === 0"><td colspan="7" class="text-center p-4">Chưa có người dùng.</td></tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="activeTab === 'artists'" class="table-view reveal-up">
          <div v-if="loading" class="text-center p-4">Đang tải dữ liệu...</div>
          <table v-else class="data-table">
            <thead>
            <tr>
              <th>ID</th>
              <th>Họa Sĩ</th>
              <th>Tiểu Sử</th>
              <th>Ngày Tạo</th>
              <th class="text-right">Thao Tác</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="artist in artists" :key="artist.id">
              <td>#{{ artist.id }}</td>
              <td>
                <div class="user-cell">
                  <img :src="artist.avatarUrl || 'https://via.placeholder.com/40'" class="avatar">
                  <div><div class="fw-bold">{{ artist.name }}</div></div>
                </div>
              </td>
              <td><div class="text-muted text-truncate" style="max-width: 300px;">{{ artist.bio }}</div></td>
              <td>{{ formatDate(artist.createdAt) }}</td>
              <td class="text-right">
                <button class="btn-action edit" @click="openModal('edit', artist)">✎</button>
                <button class="btn-action delete" @click="deleteItem(artist.id!)">×</button>
              </td>
            </tr>
            <tr v-if="artists.length === 0"><td colspan="5" class="text-center p-4">Chưa có dữ liệu.</td></tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="activeTab === 'collections'" class="table-view reveal-up">
          <div v-if="loading" class="text-center p-4">Đang tải dữ liệu...</div>
          <table v-else class="data-table">
            <thead>
            <tr>
              <th>ID</th>
              <th>Ảnh Bìa</th>
              <th>Tên Bộ Sưu Tập</th>
              <th>Mô Tả</th>
              <th>Ngày Tạo</th>
              <th class="text-right">Thao Tác</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="col in collections" :key="col.id">
              <td>#{{ col.id }}</td>
              <td>
                <img :src="col.thumbnailUrl || 'https://via.placeholder.com/50'" class="thumb-art">
              </td>
              <td class="fw-bold">{{ col.title }}</td>
              <td><div class="text-muted text-truncate" style="max-width: 300px;">{{ col.description }}</div></td>
              <td>{{ formatDate(col.createdAt) }}</td>
              <td class="text-right">
                <button class="btn-action edit" @click="openModal('edit', col)">✎</button>
                <button class="btn-action delete" @click="deleteItem(col.id!)">×</button>
              </td>
            </tr>
            <tr v-if="collections.length === 0"><td colspan="6" class="text-center p-4">Chưa có dữ liệu.</td></tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="activeTab === 'artworks'" class="table-view reveal-up">
          <div v-if="loading" class="text-center p-4">Đang tải dữ liệu...</div>
          <table v-else class="data-table">
            <thead>
            <tr>
              <th>ID</th>
              <th>Hình Ảnh</th>
              <th>Tên Tác Phẩm</th>
              <th>Thông Số</th>
              <th>Họa Sĩ / BST</th>
              <th>Lượt Xem</th>
              <th class="text-right">Thao Tác</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="art in artworks" :key="art.id">
              <td>#{{ art.id }}</td>
              <td>
                <img :src="art.imageUrl || 'https://via.placeholder.com/50'" class="thumb-art">
              </td>
              <td>
                <div class="fw-bold">{{ art.title }}</div>
                <div class="text-muted" style="font-size: 11px;">Năm: {{ art.yearCreated }}</div>
              </td>
              <td>
                <div style="font-size: 11px;">{{ art.medium }}</div>
                <div style="font-size: 11px;" class="text-muted">{{ art.material }}</div>
                <div style="font-size: 10px;">{{ art.widthCm }}x{{ art.heightCm }} cm</div>
              </td>
              <td>
                <div class="tag">Artist ID: {{ art.artistId }}</div>
                <div v-if="art.collectionId" class="tag mt-1" style="background:#e3fcef; color:#006644">Coll ID: {{ art.collectionId }}</div>
              </td>
              <td>{{ art.viewCount }}</td>
              <td class="text-right">
                <button class="btn-action edit" @click="openModal('edit', art)">✎</button>
                <button class="btn-action delete" @click="deleteItem(art.id!)">×</button>
              </td>
            </tr>
            <tr v-if="artworks.length === 0"><td colspan="7" class="text-center p-4">Chưa có dữ liệu.</td></tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="activeTab === 'posts'" class="table-view reveal-up">
          <div v-if="loading" class="text-center p-4">Đang tải dữ liệu...</div>
          <table v-else class="data-table">
            <thead>
            <tr>
              <th>ID</th>
              <th>Tiêu Đề</th>
              <th>Liên Kết</th>
              <th>Trạng Thái</th>
              <th>Lượt Xem</th>
              <th class="text-right">Thao Tác</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="p in posts" :key="p.id">
              <td>#{{ p.id }}</td>
              <td class="fw-bold">{{ p.title }}</td>
              <td>
                <span v-if="p.artistId" class="tag bg-info text-white">Họa Sĩ: {{ p.artistId }}</span>
                <span v-else-if="p.artworkId" class="tag bg-warning text-dark">Tác Phẩm: {{ p.artworkId }}</span>
                <span v-else-if="p.collectionId" class="tag bg-success text-white">BST: {{ p.collectionId }}</span>
                <span v-else class="text-muted">Chưa liên kết</span>
              </td>
              <td>
                <span class="badge" :class="p.status === 'PUBLISHED' ? 'bg-success' : 'bg-secondary'">
                  {{ p.status }}
                </span>
              </td>
              <td>{{ p.viewCount }}</td>
              <td class="text-right">
                <button class="btn-action edit" @click="openModal('edit', p)">✎</button>
                <button class="btn-action delete" @click="deleteItem(p.id!)">×</button>
              </td>
            </tr>
            <tr v-if="posts.length === 0"><td colspan="6" class="text-center p-4">Chưa có bài viết.</td></tr>
            </tbody>
          </table>
        </div>

      </div>
    </main>

    <div v-if="showModal" class="modal-backdrop" @click.self="closeModal">
      <div class="modal-panel reveal-up" :class="{ 'modal-lg': activeTab === 'posts' }">
        <div class="modal-header">
          <h3>{{ modalMode === 'create' ? 'Thêm Mới' : 'Cập Nhật' }} {{ getTabTitle }}</h3>
          <button class="btn-close" @click="closeModal">✕</button>
        </div>

        <div class="modal-body">
          <form @submit.prevent="saveData">

            <div v-if="activeTab === 'artists'">
              <div class="form-group">
                <label>Tên Họa Sĩ <span class="text-danger">*</span></label>
                <input v-model="formData.name" type="text" class="form-control" required>
              </div>
              <div class="form-group">
                <label>Avatar URL</label>
                <input v-model="formData.avatarUrl" type="text" class="form-control">
              </div>
              <div class="form-group">
                <label>Tiểu Sử</label>
                <textarea v-model="formData.bio" class="form-control" rows="4"></textarea>
              </div>
              <div class="form-group">
                <label>User ID Liên Kết</label>
                <input v-model="formData.userId" type="number" class="form-control">
              </div>
            </div>

            <div v-if="activeTab === 'collections'">
              <div class="form-group">
                <label>Tên Bộ Sưu Tập <span class="text-danger">*</span></label>
                <input v-model="formCollection.title" type="text" class="form-control" required>
              </div>
              <div class="form-group">
                <label>Ảnh Bìa (Thumbnail URL)</label>
                <input v-model="formCollection.thumbnailUrl" type="text" class="form-control">
              </div>
              <div class="form-group">
                <label>Mô Tả</label>
                <textarea v-model="formCollection.description" class="form-control" rows="4"></textarea>
              </div>
            </div>

            <div v-if="activeTab === 'artworks'">
              <div class="form-group">
                <label>Tên Tác Phẩm <span class="text-danger">*</span></label>
                <input v-model="formArtwork.title" type="text" class="form-control" required>
              </div>
              <div class="form-group">
                <label>Hình Ảnh (URL) <span class="text-danger">*</span></label>
                <input v-model="formArtwork.imageUrl" type="text" class="form-control" required>
              </div>
              <div class="form-group">
                <label>Mô Tả</label>
                <textarea v-model="formArtwork.description" class="form-control" rows="2"></textarea>
              </div>

              <div class="row">
                <div class="col-6 form-group">
                  <label>Họa Sĩ (Bắt buộc) <span class="text-danger">*</span></label>
                  <select v-model="formArtwork.artistId" class="form-control" required>
                    <option :value="undefined" disabled>-- Chọn Họa Sĩ --</option>
                    <option v-for="a in artists" :key="a.id" :value="a.id">
                      {{ a.name }}
                    </option>
                  </select>
                </div>
                <div class="col-6 form-group">
                  <label>Bộ Sưu Tập</label>
                  <select v-model="formArtwork.collectionId" class="form-control">
                    <option :value="null">-- Không thuộc BST --</option>
                    <option v-for="c in collections" :key="c.id" :value="c.id">
                      {{ c.title }}
                    </option>
                  </select>
                </div>
              </div>

              <div class="row">
                <div class="col-6 form-group">
                  <label>Chất Liệu</label>
                  <input v-model="formArtwork.material" type="text" class="form-control">
                </div>
                <div class="col-6 form-group">
                  <label>Màu/Loại</label>
                  <input v-model="formArtwork.medium" type="text" class="form-control">
                </div>
              </div>
              <div class="row">
                <div class="col-4 form-group">
                  <label>Rộng (cm)</label>
                  <input v-model="formArtwork.widthCm" type="number" step="0.1" class="form-control">
                </div>
                <div class="col-4 form-group">
                  <label>Cao (cm)</label>
                  <input v-model="formArtwork.heightCm" type="number" step="0.1" class="form-control">
                </div>
                <div class="col-4 form-group">
                  <label>Dày (cm)</label>
                  <input v-model="formArtwork.depthCm" type="number" step="0.1" class="form-control">
                </div>
              </div>
              <div class="form-group">
                <label>Năm Sáng Tác</label>
                <input v-model="formArtwork.yearCreated" type="number" class="form-control">
              </div>
            </div>

            <div v-if="activeTab === 'posts'">
              <div class="form-group">
                <label>Tiêu Đề Bài Viết <span class="text-danger">*</span></label>
                <input v-model="formPost.title" type="text" class="form-control" required>
              </div>

              <div class="form-group">
                <label>Nội Dung</label>
                <textarea v-model="formPost.content" class="form-control" rows="6"></textarea>
              </div>

              <div class="row">
                <div class="col-6 form-group">
                  <label>Trạng Thái</label>
                  <select v-model="formPost.status" class="form-control">
                    <option value="DRAFT">Nháp (DRAFT)</option>
                    <option value="PUBLISHED">Công Khai (PUBLISHED)</option>
                    <option value="ARCHIVED">Lưu Trữ (ARCHIVED)</option>
                  </select>
                </div>
                <div class="col-6 form-group">
                  <label>Người Tạo (User ID)</label>
                  <input v-model="formPost.createdBy" type="number" class="form-control" required placeholder="Nhập ID Admin">
                </div>
              </div>

              <div class="form-group border p-3 rounded bg-light">
                <label class="fw-bold mb-2">Liên Kết Với (Chọn 1):</label>
                <div class="d-flex gap-3 mb-3">
                  <label><input type="radio" v-model="postLinkType" value="none"> Không</label>
                  <label><input type="radio" v-model="postLinkType" value="artist"> Họa Sĩ</label>
                  <label><input type="radio" v-model="postLinkType" value="artwork"> Tác Phẩm</label>
                  <label><input type="radio" v-model="postLinkType" value="collection"> Bộ Sưu Tập</label>
                </div>

                <div v-if="postLinkType === 'artist'">
                  <select v-model="formPost.artistId" class="form-control">
                    <option :value="null">-- Chọn Họa Sĩ --</option>
                    <option v-for="a in artists" :key="a.id" :value="a.id">{{ a.name }}</option>
                  </select>
                </div>
                <div v-if="postLinkType === 'artwork'">
                  <select v-model="formPost.artworkId" class="form-control">
                    <option :value="null">-- Chọn Tác Phẩm --</option>
                    <option v-for="art in artworks" :key="art.id" :value="art.id">{{ art.title }}</option>
                  </select>
                </div>
                <div v-if="postLinkType === 'collection'">
                  <select v-model="formPost.collectionId" class="form-control">
                    <option :value="null">-- Chọn Bộ Sưu Tập --</option>
                    <option v-for="c in collections" :key="c.id" :value="c.id">{{ c.title }}</option>
                  </select>
                </div>
              </div>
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

<script setup lang="ts">
import axios from 'axios';
import { ref, computed, watch, onMounted } from 'vue';

// --- INTERFACES ---
interface User {
  id: number;
  email: string;
  fullName: string;
  avatarUrl: string;
  provider: string;
  role: 'USER' | 'ADMIN' | 'ARTIST';
  status: string; // Đã sửa theo Java DTO
  createdAt?: string;
}

interface Artist {
  id?: number;
  name: string;
  bio: string;
  avatarUrl: string;
  userId?: number | null;
  createdAt?: string;
}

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
  description: string;
  imageUrl: string;
  material: string;
  medium: string;
  widthCm: number;
  heightCm: number;
  depthCm: number;
  yearCreated: number;
  artistId: number;
  collectionId?: number | null;
  viewCount?: number;
  createdAt?: string;
}

interface Post {
  id?: number;
  title: string;
  content: string;
  artistId?: number | null;
  artworkId?: number | null;
  collectionId?: number | null;
  createdBy: number;
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';
  viewCount?: number;
  createdAt?: string;
  updatedAt?: string;
}

interface ShareReportItem {
  artworkId: number;
  artworkTitle: string;
  shareCount: number;
}

// --- STATE ---
const activeTab = ref('dashboard');
const showModal = ref(false);
const modalMode = ref<'create' | 'edit'>('create');
const loading = ref(false);

// Lists
const users = ref<User[]>([]);
const artists = ref<Artist[]>([]);
const collections = ref<Collection[]>([]);
const artworks = ref<Artwork[]>([]);
const posts = ref<Post[]>([]);

// Stats
const stats = ref({ totalViews: 0 });
const shareReport = ref<ShareReportItem[]>([]);

// Form Data
const formData = ref<Partial<Artist>>({});
const formCollection = ref<Partial<Collection>>({});
const formArtwork = ref<Partial<Artwork>>({});
const formPost = ref<Partial<Post>>({});

const postLinkType = ref<'none' | 'artist' | 'artwork' | 'collection'>('none');

// --- API FETCHING ---
const fetchData = async () => {
  loading.value = true;
  try {
    if (activeTab.value === 'dashboard') {
      const resViews = await axios.get('/api/stats/views/artworks/total');
      stats.value.totalViews = resViews.data;

      const resShares = await axios.get('/api/shares/admin/report');
      shareReport.value = resShares.data;

      // Load thêm list để hiển thị chi tiết
      const [resUsers, resArts] = await Promise.all([
        axios.get('/api/admin/users'),
        axios.get('/api/artworks')
      ]);
      users.value = resUsers.data;
      artworks.value = resArts.data;

    } else if (activeTab.value === 'users') {
      const res = await axios.get('/api/admin/users');
      users.value = res.data;
    } else if (activeTab.value === 'artists') {
      const res = await axios.get('/api/artists');
      artists.value = res.data;
    } else if (activeTab.value === 'collections') {
      const res = await axios.get('/api/collections');
      collections.value = res.data;
    } else if (activeTab.value === 'artworks') {
      const [resArt, resArtist, resColl] = await Promise.all([
        axios.get('/api/artworks'),
        axios.get('/api/artists'),
        axios.get('/api/collections')
      ]);
      artworks.value = resArt.data;
      artists.value = resArtist.data;
      collections.value = resColl.data;
    } else if (activeTab.value === 'posts') {
      const [resPosts, resArt, resArtist, resColl] = await Promise.all([
        axios.get('/api/posts'),
        axios.get('/api/artworks'),
        axios.get('/api/artists'),
        axios.get('/api/collections')
      ]);
      posts.value = resPosts.data;
      artworks.value = resArt.data;
      artists.value = resArtist.data;
      collections.value = resColl.data;
    }
  } catch (e) {
    console.error(`Lỗi tải dữ liệu ${activeTab.value}:`, e);
  } finally {
    loading.value = false;
  }
};

watch(activeTab, () => fetchData());

const getTabTitle = computed(() => {
  const titles: Record<string, string> = {
    dashboard: 'Bảng Thống Kê',
    users: 'Người Dùng',
    artists: 'Họa Sĩ',
    collections: 'Bộ Sưu Tập',
    artworks: 'Tác Phẩm',
    posts: 'Bài Viết'
  };
  return titles[activeTab.value] || activeTab.value;
});

// --- HELPER ---
const formatNumber = (num: number) => new Intl.NumberFormat().format(num);

// --- USER ACTIONS ---
const toggleUserStatus = async (id: number) => {
  try {
    const res = await axios.patch(`/api/admin/users/${id}/toggle-status`);
    const updatedUser = res.data;
    const index = users.value.findIndex(u => u.id === id);
    if (index !== -1) {
      users.value[index] = updatedUser;
      if (updatedUser.status === 'ACTIVE') {
        alert(`Đã MỞ KHÓA thành công cho: ${updatedUser.fullName}`);
      } else {
        alert(`Đã KHÓA tài khoản: ${updatedUser.fullName}`);
      }
    }
  } catch (e) {
    alert('Có lỗi xảy ra.');
  }
};

const promoteToArtist = async (id: number) => {
  if (!confirm('Nâng cấp lên Họa sĩ?')) return;
  try {
    const res = await axios.patch(`/api/admin/users/${id}/promote`);
    const index = users.value.findIndex(u => u.id === id);
    if (index !== -1) users.value[index] = res.data;
    alert('Đã cấp quyền Họa sĩ!');
  } catch (e) { alert('Lỗi.'); }
};

const demoteToUser = async (id: number) => {
  if (!confirm('Thu hồi quyền Họa sĩ?')) return;
  try {
    const res = await axios.patch(`/api/admin/users/${id}/demote`);
    const index = users.value.findIndex(u => u.id === id);
    if (index !== -1) users.value[index] = res.data;
    alert('Đã thu hồi quyền!');
  } catch (e) { alert('Lỗi.'); }
};

// --- MODAL & CRUD ---
const openModal = (mode: 'create' | 'edit', item: any = null) => {
  modalMode.value = mode;
  if (activeTab.value === 'artists') {
    if (mode === 'edit' && item) formData.value = { ...item };
    else formData.value = { name: '', avatarUrl: '', bio: '', userId: null };
  } else if (activeTab.value === 'collections') {
    if (mode === 'edit' && item) formCollection.value = { ...item };
    else formCollection.value = { title: '', description: '', thumbnailUrl: '' };
  } else if (activeTab.value === 'artworks') {
    if (mode === 'edit' && item) formArtwork.value = { ...item };
    else formArtwork.value = { title: '', imageUrl: '', yearCreated: 2024, artistId: undefined, collectionId: null };
  }
  else if (activeTab.value === 'posts') {
    if (mode === 'edit' && item) {
      // Clone dữ liệu từ item vào formPost
      formPost.value = { ...item };

      // LOGIC QUAN TRỌNG: Xác định loại liên kết hiện tại
      if (item.artistId) {
        postLinkType.value = 'artist';
        // Đảm bảo chỉ giữ artistId, xóa các ID khác để radio button hiển thị đúng
        formPost.value.artworkId = null;
        formPost.value.collectionId = null;
      }
      else if (item.artworkId) {
        postLinkType.value = 'artwork';
        formPost.value.artistId = null;
        formPost.value.collectionId = null;
      }
      else if (item.collectionId) {
        postLinkType.value = 'collection';
        formPost.value.artistId = null;
        formPost.value.artworkId = null;
      }
      else {
        // Trường hợp không liên kết gì cả
        postLinkType.value = 'none';
        formPost.value.artistId = null;
        formPost.value.artworkId = null;
        formPost.value.collectionId = null;
      }
    } else {
      // Tạo mới: Reset sạch sẽ
      formPost.value = { title: '', content: '', status: 'DRAFT', createdBy: 1 };
      postLinkType.value = 'none';
    }
  }
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
  formData.value = {};
  formCollection.value = {};
  formArtwork.value = {};
  formPost.value = {};
};

const saveData = async () => {
  try {
    if (activeTab.value === 'artists') {
      const payload = {
        id: formData.value.id,
        name: formData.value.name,
        bio: formData.value.bio,
        avatarUrl: formData.value.avatarUrl,
        userId: formData.value.userId ? Number(formData.value.userId) : null
      };
      if (modalMode.value === 'create') await axios.post('/api/artists', payload);
      else await axios.put(`/api/artists/${payload.id}`, payload);
      alert('Lưu Họa Sĩ thành công!');
    } else if (activeTab.value === 'collections') {
      const payload = {
        id: formCollection.value.id,
        title: formCollection.value.title,
        description: formCollection.value.description,
        thumbnailUrl: formCollection.value.thumbnailUrl
      };
      if (modalMode.value === 'create') await axios.post('/api/collections', payload);
      else await axios.put(`/api/collections/${payload.id}`, payload);
      alert('Lưu Bộ Sưu Tập thành công!');
    } else if (activeTab.value === 'artworks') {
      if (!formArtwork.value.artistId) { alert("Vui lòng chọn Họa sĩ!"); return; }
      const payload = {
        id: formArtwork.value.id,
        title: formArtwork.value.title,
        description: formArtwork.value.description,
        imageUrl: formArtwork.value.imageUrl,
        material: formArtwork.value.material,
        medium: formArtwork.value.medium,
        widthCm: Number(formArtwork.value.widthCm),
        heightCm: Number(formArtwork.value.heightCm),
        depthCm: Number(formArtwork.value.depthCm),
        yearCreated: Number(formArtwork.value.yearCreated),
        artistId: Number(formArtwork.value.artistId),
        collectionId: formArtwork.value.collectionId ? Number(formArtwork.value.collectionId) : null
      };
      if (modalMode.value === 'create') await axios.post('/api/artworks', payload);
      else await axios.put(`/api/artworks/${payload.id}`, payload);
      alert('Lưu Tác Phẩm thành công!');
    }
    // --- 4. POSTS (ĐÃ SỬA LOGIC RÀNG BUỘC) ---
    else if (activeTab.value === 'posts') {
      // Lấy giá trị từ radio button (postLinkType: 'none' | 'artist' | 'artwork' | 'collection')
      const linkType = postLinkType.value;

      // Khởi tạo các ID là null hết trước
      let finalArtistId = null;
      let finalArtworkId = null;
      let finalCollectionId = null;

      // Chỉ lấy ID tương ứng với loại được chọn
      if (linkType === 'artist') {
        finalArtistId = formPost.value.artistId ? Number(formPost.value.artistId) : null;
      } else if (linkType === 'artwork') {
        // QUAN TRỌNG: Khi chọn Artwork, ArtistID phải là NULL (để thỏa mãn check constraint)
        // Nếu muốn hiển thị tên họa sĩ trong bài viết, Backend sẽ tự join từ bảng Artwork sang.
        finalArtworkId = formPost.value.artworkId ? Number(formPost.value.artworkId) : null;
      } else if (linkType === 'collection') {
        finalCollectionId = formPost.value.collectionId ? Number(formPost.value.collectionId) : null;
      }

      const payload = {
        id: formPost.value.id,
        title: formPost.value.title,
        content: formPost.value.content,
        status: formPost.value.status,
        createdBy: Number(formPost.value.createdBy),

        // Gửi ID trực tiếp cho Artist (vì trong PostDTO có field artistId phẳng)
        artistId: finalArtistId,

        // Gửi Object con cho Artwork và Collection (để Mapper Java lấy được .getId())
        artwork: finalArtworkId ? { id: finalArtworkId } : null,
        collection: finalCollectionId ? { id: finalCollectionId } : null
      };

      if (modalMode.value === 'create') {
        await axios.post('/api/posts', payload);
      } else {
        await axios.put(`/api/posts/${payload.id}`, payload);
      }
      alert('Lưu Bài Viết thành công!');
    }

    fetchData();
    closeModal();
  } catch (e: any) {
    const msg = e.response?.data?.message || 'Có lỗi xảy ra.';
    alert(msg);
  }
};

const deleteItem = async (id: number) => {
  if(!confirm('Bạn có chắc chắn muốn xóa không?')) return;
  try {
    let endpoint = '';
    if (activeTab.value === 'artists') endpoint = `/api/artists/${id}`;
    else if (activeTab.value === 'collections') endpoint = `/api/collections/${id}`;
    else if (activeTab.value === 'artworks') endpoint = `/api/artworks/${id}`;
    else if (activeTab.value === 'posts') endpoint = `/api/posts/${id}`;
    if (endpoint) {
      await axios.delete(endpoint);
      alert('Đã xóa thành công!');
      fetchData();
    }
  } catch (e) {
    alert('Không thể xóa (Có thể do ràng buộc dữ liệu).');
  }
}

const formatDate = (str?: string) => {
  if (!str) return '';
  return new Date(str).toLocaleDateString('vi-VN');
};

onMounted(() => {
  fetchData();
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:wght@600;700&family=Inter:wght@300;400;500;600&display=swap');

.admin-studio { display: flex; height: 100vh; background-color: #f4f5f7; font-family: 'Inter', sans-serif; color: #172b4d; }
.sidebar { width: 260px; background: #ffffff; border-right: 1px solid #dfe1e6; display: flex; flex-direction: column; padding: 24px 0; }
.brand { padding: 0 24px 30px; }
.brand h1 { font-family: 'Playfair Display', serif; font-size: 22px; margin: 0; }
.version { font-size: 11px; color: #97a0af; font-weight: 600; }
.nav-group { margin-bottom: 25px; }
.nav-group label { display: block; padding: 0 24px 8px; font-size: 11px; font-weight: 700; text-transform: uppercase; color: #6b778c; }
.nav-group a { display: flex; align-items: center; gap: 12px; padding: 10px 24px; text-decoration: none; color: #42526e; font-size: 14px; font-weight: 500; border-left: 3px solid transparent; transition: 0.2s; }
.nav-group a:hover { background: #f4f5f7; color: #172b4d; }
.nav-group a.active { background: #ebecf0; color: #0052cc; border-left-color: #0052cc; font-weight: 600; }

.main-content { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.top-header { height: 60px; background: #fff; border-bottom: 1px solid #dfe1e6; display: flex; align-items: center; justify-content: space-between; padding: 0 30px; }
.content-body { flex: 1; padding: 30px; overflow-y: auto; }

/* Dashboard Styles */
.stats-cards { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.card { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
.card h3 { margin: 0 0 10px; font-size: 12px; text-transform: uppercase; color: #6b778c; }
.card .num { font-size: 28px; font-weight: 700; color: #172b4d; }
.card.highlight { background: #0052cc; }
.card.highlight h3, .card.highlight .num, .card.highlight .sub { color: #fff; }

/* Table Styles */
.table-view { background: #fff; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); overflow: hidden; }
.data-table { width: 100%; border-collapse: collapse; }
.data-table th { background: #fafbfc; text-align: left; padding: 12px 20px; font-size: 12px; text-transform: uppercase; color: #6b778c; font-weight: 700; border-bottom: 1px solid #dfe1e6; }
.data-table td { padding: 12px 20px; border-bottom: 1px solid #dfe1e6; font-size: 14px; vertical-align: middle; }
.data-table tr:hover { background: #f4f5f7; }

/* Common UI Elements */
.view-header { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 30px; }
.view-info h2 { font-family: 'Playfair Display', serif; font-size: 28px; margin: 0; }
.user-cell { display: flex; align-items: center; gap: 10px; }
.avatar { width: 36px; height: 36px; border-radius: 50%; object-fit: cover; }
.thumb-art { width: 50px; height: 50px; object-fit: cover; border-radius: 4px; border: 1px solid #eee; }
.text-danger { color: #dc3545; }
.text-truncate { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.bg-info { background-color: #17a2b8; }
.bg-warning { background-color: #ffc107; }
.bg-success { background-color: #28a745; }
.bg-secondary { background-color: #6c757d; }
.bg-danger { background-color: #dc3545; }
.bg-primary { background-color: #0d6efd; }
.bg-light { background-color: #f8f9fa; }
.text-white { color: #fff; }
.text-dark { color: #343a40; }

.btn-action { background: none; border: none; cursor: pointer; color: #6b778c; padding: 5px; font-size: 16px; }
.btn-action.edit:hover { color: #0052cc; }
.btn-action.delete:hover { color: #de350b; }
.btn-create { background: #0052cc; color: #fff; border: none; padding: 8px 20px; border-radius: 4px; font-weight: 600; cursor: pointer; }

/* MODAL */
.modal-backdrop { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(9,30,66,0.54); z-index: 999; display: flex; justify-content: center; align-items: center; }
.modal-panel { background: #fff; width: 600px; max-width: 90%; max-height: 90vh; border-radius: 8px; display: flex; flex-direction: column; }
.modal-lg { width: 800px; }
.modal-header { padding: 20px 24px; border-bottom: 1px solid #dfe1e6; display: flex; justify-content: space-between; align-items: center; }
.btn-close { border: none; background: none; font-size: 20px; cursor: pointer; color: #6b778c; }
.modal-body { padding: 24px; overflow-y: auto; }
.modal-footer { padding: 20px 24px; border-top: 1px solid #dfe1e6; display: flex; justify-content: flex-end; gap: 10px; }

.form-group { margin-bottom: 20px; }
.form-group label { display: block; font-size: 12px; font-weight: 600; margin-bottom: 6px; color: #42526e; }
.form-control { width: 100%; padding: 10px; border: 2px solid #dfe1e6; border-radius: 4px; font-size: 14px; }
.form-control:focus { border-color: #0052cc; outline: none; }
.btn-save { background: #0052cc; color: #fff; border: none; padding: 10px 20px; border-radius: 4px; font-weight: 600; cursor: pointer; }
.btn-cancel { background: none; border: none; color: #42526e; font-weight: 500; cursor: pointer; padding: 10px 20px; }
.row { display: flex; gap: 15px; }
.col-6 { flex: 0 0 calc(50% - 7.5px); }
.col-4 { flex: 0 0 calc(33.33% - 10px); }

/* ANIMATION */
.reveal-up { animation: slideUp 0.4s ease-out; }
@keyframes slideUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
</style>