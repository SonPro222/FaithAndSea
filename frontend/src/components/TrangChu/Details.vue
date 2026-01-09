<template>
  <div class="artwork-detail-page">
    <!-- Breadcrumb / Back Navigation -->
    <div class="nav-back-container container-fluid">
      <button class="btn-back" @click="goBack">
        <span class="icon">←</span> Quay lại bộ sưu tập
      </button>
    </div>

    <div class="container-fluid content-container">
      <div class="row">

        <!-- CỘT 1: HÌNH ẢNH (Bên Trái - Chiếm 65%) -->
        <div class="col-lg-8 artwork-display-col">
          <div class="artwork-frame">
            <img :src="artwork.image_url" class="main-image" :alt="artwork.title">
          </div>

          <!-- Section Bình Luận nằm dưới ảnh trên Mobile, hoặc rộng rãi ở dưới -->
          <div class="comments-section-wrapper">
            <h3 class="section-heading">Thảo Luận Nghệ Thuật</h3>
            <div class="divider-small"></div>

            <!-- Input Bình Luận -->
            <div class="comment-input-box">
              <div v-if="currentUser" class="user-info">
                <img :src="currentUser.avatar" class="user-avatar-small" alt="Me">
                <span class="user-name">Đang bình luận với tên: <strong>{{ currentUser.name }}</strong></span>
              </div>
              <div v-else class="login-prompt">
                <a href="#">Đăng nhập Google</a> để tham gia bình luận.
              </div>

              <textarea
                  v-model="newComment"
                  class="comment-textarea"
                  placeholder="Chia sẻ cảm nhận của bạn về tác phẩm này..."
                  rows="3"
                  :disabled="!currentUser"
              ></textarea>

              <div class="d-flex justify-content-end mt-3">
                <button class="btn-submit-comment" @click="postComment" :disabled="!newComment || !currentUser">
                  Gửi Bình Luận
                </button>
              </div>
            </div>

            <!-- Danh Sách Bình Luận -->
            <div class="comments-list">
              <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <div class="comment-avatar">
                  <img :src="comment.user_avatar" :alt="comment.user_name">
                </div>
                <div class="comment-content">
                  <div class="comment-header">
                    <span class="c-name">{{ comment.user_name }}</span>
                    <span class="c-date">{{ formatDate(comment.created_at) }}</span>
                  </div>
                  <p class="c-text">{{ comment.content }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- CỘT 2: THÔNG TIN (Bên Phải - Chiếm 35% - Sticky) -->
        <div class="col-lg-4 artwork-info-col">
          <div class="info-sticky-wrapper">

            <!-- Thông tin chính (Giống nhãn trong bảo tàng) -->
            <div class="museum-label">
              <h2 class="artist-name-heading">{{ artwork.artist.name }}</h2>
              <h1 class="artwork-title">{{ artwork.title }}</h1>

              <div class="artwork-meta-grid">
                <div class="meta-row">
                  <span class="label">Năm sáng tác:</span>
                  <span class="value">{{ getYear(artwork.created_at) }}</span>
                </div>
                <div class="meta-row">
                  <span class="label">Bộ sưu tập:</span>
                  <span class="value">{{ artwork.collection ? artwork.collection.name : 'Độc bản' }}</span>
                </div>
                <div class="meta-row">
                  <span class="label">Chất liệu:</span>
                  <span class="value">Sơn dầu trên toan (Oil on Canvas)</span> <!-- Giả lập trường Material -->
                </div>
                <div class="meta-row">
                  <span class="label">Kích thước:</span>
                  <span class="value">120cm x 80cm</span> <!-- Giả lập trường Dimensions -->
                </div>
              </div>

              <div class="artwork-stats">
                <div class="stat">
                  <span class="icon">👁</span> {{ artwork.view_count.toLocaleString() }} lượt xem
                </div>
                <div class="stat">
                  <span class="icon">💬</span> {{ comments.length }} thảo luận
                </div>
              </div>
            </div>

            <!-- Mô tả chi tiết (Description from DB) -->
            <div class="artwork-description">
              <p>{{ artwork.description }}</p>
            </div>

            <!-- Nút Tương Tác -->
            <div class="action-buttons">
              <button class="btn-action-outline">
                ♥ Lưu vào Yêu Thích
              </button>
              <button class="btn-action-black">
                Liên hệ sở hữu
              </button>
            </div>

            <!-- Thông tin Artist (Reference FK) -->
            <div class="artist-mini-profile">
              <div class="artist-avatar">
                <img :src="artwork.artist.avatar" alt="Artist">
              </div>
              <div class="artist-info">
                <span class="sub">Về Họa Sĩ</span>
                <h4>{{ artwork.artist.name }}</h4>
                <a href="#" class="link-profile">Xem hồ sơ nghệ sĩ →</a>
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
import { useRouter } from 'vue-router';

const router = useRouter();

// --- MOCK DATA (Mô phỏng dữ liệu trả về từ DB: artworks, artists, users) ---

// Giả lập User đang đăng nhập (Google Account)
const currentUser = ref({
  id: 999,
  name: "Em Yêu",
  avatar: "https://lh3.googleusercontent.com/a/default-user=s96-c", // Hình Google mặc định
  email: "emyeu@gmail.com"
});

// Giả lập Artwork (SELECT * FROM artworks WHERE id = ...)
const artwork = ref({
  id: 101,
  title: "Giấc Mơ Màu Lam",
  description: "Bức tranh là sự pha trộn giữa thực tại và mộng tưởng. Sử dụng gam màu xanh lam chủ đạo, tác giả muốn dẫn dắt người xem vào một không gian tĩnh lặng, nơi những ồn ào của phố thị dừng lại sau cánh cửa. Từng nét cọ được chồng lớp dày dặn tạo nên chiều sâu không gian ba chiều.",
  image_url: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807632/108_egeqhu.jpg",
  created_at: "2024-10-15T08:30:00",
  view_count: 12504,
  collection_id: 5,
  collection: { id: 5, name: "Mùa Thu 2024" },
  artist_id: 1,
  artist: {
    id: 1,
    name: "Lê Thiết Cương",
    avatar: "https://res.cloudinary.com/dboqvs1mt/image/upload/v1767807601/18_badeyu.jpg" // Ảnh đại diện họa sĩ
  }
});

// Giả lập Comments (Liên quan đến bảng comments/posts)
const comments = ref([
  {
    id: 1,
    user_name: "Nguyễn Văn A",
    user_avatar: "https://i.pravatar.cc/150?img=1",
    content: "Một tác phẩm tuyệt vời. Màu xanh tạo cảm giác rất buồn nhưng đẹp.",
    created_at: "2024-10-16T10:00:00"
  },
  {
    id: 2,
    user_name: "Sarah Chen",
    user_avatar: "https://i.pravatar.cc/150?img=5",
    content: "The depth in this painting is incredible. I love the texture.",
    created_at: "2024-10-17T14:20:00"
  }
]);

const newComment = ref('');

// --- METHODS ---

const goBack = () => {
  // router.back(); Hoặc push về trang danh sách
  router.push('/artwork');
};

const formatDate = (dateString) => {
  /** @type {Intl.DateTimeFormatOptions} */
  const options = {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  };

  return new Date(dateString).toLocaleDateString('vi-VN', options);
};



const getYear = (dateString) => {
  return new Date(dateString).getFullYear();
};

const postComment = () => {
  if (!newComment.value.trim()) return;

  // Giả lập thêm vào DB
  const commentObj = {
    id: Date.now(),
    user_name: currentUser.value.name,
    user_avatar: currentUser.value.avatar,
    content: newComment.value,
    created_at: new Date().toISOString()
  };

  comments.value.unshift(commentObj); // Thêm lên đầu
  newComment.value = ''; // Reset input
};

onMounted(() => {
  window.scrollTo(0, 0); // Luôn cuộn lên đầu khi vào trang
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Inter:wght@300;400;500;600&display=swap');

.artwork-detail-page {
  background-color: #fdfdfd;
  min-height: 100vh;
  font-family: 'Inter', sans-serif;
  color: #222;
  padding-top: 80px; /* Tránh header fixed */
}

/* NAVIGATION BACK */
.nav-back-container {
  padding: 20px 40px;
  border-bottom: 1px solid #eee;
  background: #fff;
}
.btn-back {
  background: none; border: none;
  font-size: 14px; text-transform: uppercase; letter-spacing: 1px;
  color: #666; cursor: pointer; transition: color 0.3s;
}
.btn-back:hover { color: #000; }
.btn-back .icon { margin-right: 5px; font-size: 16px; }

/* LAYOUT CHÍNH */
.content-container {
  padding: 0; /* Full width */
}

/* CỘT TRÁI: ẢNH */
.artwork-display-col {
  background-color: #f4f4f4; /* Nền xám nhẹ làm nổi bật tranh */
  padding: 60px 40px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.artwork-frame {
  box-shadow: 0 30px 60px rgba(0,0,0,0.15); /* Đổ bóng sâu tạo cảm giác treo tường */
  max-width: 90%;
  background: #fff;
  padding: 10px; /* Viền trắng bo quanh tranh */
  margin-bottom: 80px;
}

.main-image {
  display: block;
  max-width: 100%;
  height: auto;
  max-height: 80vh; /* Không cao quá màn hình */
}

/* CỘT PHẢI: INFO (STICKY) */
.artwork-info-col {
  padding: 60px 50px;
  background-color: #fff;
  border-left: 1px solid #eaeaea;
}

.info-sticky-wrapper {
  position: sticky;
  top: 100px; /* Ghim khi cuộn */
}

/* MUSEUM LABEL STYLE */
.museum-label {
  margin-bottom: 40px;
  border-bottom: 1px solid #111;
  padding-bottom: 30px;
}

.artist-name-heading {
  font-family: 'Inter', sans-serif;
  font-size: 1.2rem;
  font-weight: 400;
  text-transform: uppercase;
  letter-spacing: 2px;
  color: #555;
  margin-bottom: 10px;
}

.artwork-title {
  font-family: 'Playfair Display', serif;
  font-size: 3rem;
  font-weight: 700;
  font-style: italic;
  margin-bottom: 30px;
  line-height: 1.1;
}

.artwork-meta-grid {
  font-size: 14px;
  color: #444;
  margin-bottom: 25px;
}

.meta-row {
  display: flex;
  justify-content: space-between;
  border-bottom: 1px solid #eee;
  padding: 8px 0;
}
.meta-row .label { font-weight: 600; color: #888; }
.meta-row .value { text-align: right; }

.artwork-stats {
  display: flex; gap: 20px; font-size: 13px; color: #888; margin-top: 15px;
}

.artwork-description {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  margin-bottom: 40px;
  text-align: justify;
}

/* ACTION BUTTONS */
.action-buttons {
  display: flex; gap: 15px; margin-bottom: 50px;
}
.btn-action-black {
  flex: 1;
  background: #111; color: #fff; border: 1px solid #111;
  padding: 15px; text-transform: uppercase; font-size: 13px; letter-spacing: 1px;
  cursor: pointer; transition: all 0.3s;
}
.btn-action-outline {
  flex: 1;
  background: transparent; color: #111; border: 1px solid #111;
  padding: 15px; text-transform: uppercase; font-size: 13px; letter-spacing: 1px;
  cursor: pointer; transition: all 0.3s;
}
.btn-action-black:hover { background: #333; }
.btn-action-outline:hover { background: #f9f9f9; }

/* ARTIST MINI PROFILE */
.artist-mini-profile {
  display: flex; align-items: center; gap: 15px;
  padding: 20px; background: #f9f9f9; border-radius: 4px;
}
.artist-avatar img {
  width: 60px; height: 60px; border-radius: 50%; object-fit: cover;
}
.artist-info h4 { margin: 0; font-family: 'Playfair Display', serif; font-size: 18px; }
.artist-info .sub { font-size: 11px; text-transform: uppercase; color: #888; display: block; margin-bottom: 4px; }
.link-profile { font-size: 12px; color: #000; text-decoration: none; border-bottom: 1px solid #ccc; }

/* COMMENT SECTION */
.comments-section-wrapper {
  width: 100%;
  max-width: 800px;
  margin-top: 20px;
}

.section-heading {
  font-family: 'Playfair Display', serif; font-size: 1.8rem; margin-bottom: 10px;
}
.divider-small { width: 40px; height: 3px; background: #111; margin-bottom: 30px; }

.comment-input-box {
  background: #fff; padding: 25px; border: 1px solid #eee; margin-bottom: 40px;
}
.user-info { display: flex; align-items: center; gap: 10px; margin-bottom: 15px; font-size: 14px; }
.user-avatar-small { width: 30px; height: 30px; border-radius: 50%; }
.comment-textarea {
  width: 100%; border: none; border-bottom: 1px solid #ddd;
  padding: 10px 0; outline: none; resize: none;
  font-family: 'Inter', sans-serif; font-size: 15px;
  transition: border-color 0.3s;
}
.comment-textarea:focus { border-bottom-color: #000; }
.btn-submit-comment {
  background: #111; color: #fff; border: none; padding: 10px 25px;
  font-size: 12px; text-transform: uppercase; letter-spacing: 1px;
  cursor: pointer; opacity: 1; transition: opacity 0.3s;
}
.btn-submit-comment:disabled { opacity: 0.5; cursor: not-allowed; }

.comments-list { border-top: 1px solid #eee; }
.comment-item {
  display: flex; gap: 15px; padding: 25px 0; border-bottom: 1px solid #f5f5f5;
}
.comment-avatar img { width: 45px; height: 45px; border-radius: 50%; object-fit: cover; }
.comment-content { flex: 1; }
.comment-header { display: flex; justify-content: space-between; margin-bottom: 8px; }
.c-name { font-weight: 600; font-size: 14px; }
.c-date { font-size: 12px; color: #999; }
.c-text { font-size: 15px; color: #444; line-height: 1.5; margin: 0; }

/* RESPONSIVE */
@media (max-width: 991px) {
  .artwork-display-col { padding: 30px 15px; min-height: auto; }
  .artwork-info-col { border-left: none; padding: 30px 20px; }
  .info-sticky-wrapper { position: static; }
  .artwork-title { font-size: 2rem; }
}
</style>