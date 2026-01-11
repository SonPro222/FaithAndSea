<template>
  <div class="artwork-detail-page" v-if="artwork">
    <div class="nav-back-container container-fluid">
      <button class="btn-back" @click="router.push('/artwork')">
        <span class="icon">←</span> Quay lại bộ sưu tập
      </button>
    </div>

    <div class="container-fluid content-container">
      <div class="row">
        <div class="col-lg-8 artwork-display-col">

          <div class="artwork-frame">
            <img :src="artwork.imageUrl" class="main-image" :alt="artwork.title">
          </div>

          <div v-if="relatedPosts.length > 0" class="related-post-container reveal-up">
            <h3 class="section-heading mb-4">Góc nhìn & Phê bình ({{ relatedPosts.length }})</h3>
            <div v-for="post in relatedPosts" :key="post.id" class="post-editorial-box mb-5">
              <div class="editorial-header">
                <span class="editorial-label">Bài viết</span>
                <h2 class="editorial-title">{{ post.title }}</h2>
                <div class="editorial-meta">
                  <span>Tác giả ID: {{ post.createdBy }}</span>
                  <span class="dot"></span>
                  <span>{{ formatDate(post.createdAt) }}</span>
                </div>
              </div>
              <div class="editorial-content">
                <div class="editorial-body"
                     v-html="isPostExpanded(post.id) ? post.content : getShortContent(post.content)">
                </div>
                <div class="editorial-footer text-center mt-4">
                  <button class="btn-read-full" @click="togglePostExpand(post.id)">
                    {{ isPostExpanded(post.id) ? 'Thu gọn bài viết' : 'Đọc toàn bộ bài viết' }}
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div class="comments-section-wrapper">
            <h3 class="section-heading">Thảo Luận Nghệ Thuật</h3>
            <div class="divider-small"></div>

            <div class="comment-input-box">
              <div class="user-info">
                <img :src="currentUser.avatar" class="user-avatar-small" alt="Me">
                <span class="user-name">Đang bình luận với tên: <strong>{{ currentUser.name }}</strong></span>
              </div>
              <textarea
                  v-model="newComment"
                  class="comment-textarea"
                  placeholder="Chia sẻ cảm nhận của bạn về tác phẩm này..."
                  rows="3"
              ></textarea>
              <div class="d-flex justify-content-end mt-3">
                <button class="btn-submit-comment" @click="handlePostComment" :disabled="!newComment.trim() || isSubmitting">
                  {{ isSubmitting ? 'Đang gửi...' : 'Gửi Bình Luận' }}
                </button>
              </div>
            </div>

            <div class="comments-list">
              <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <div class="comment-avatar">
                  <img :src="`https://ui-avatars.com/api/?name=User+${comment.userId}&background=random`" alt="Avatar">
                </div>
                <div class="comment-content">
                  <div class="comment-header">
                    <span class="c-name">
                      {{ comment.userId === currentUserId ? currentUser.name : `Thành viên #${comment.userId}` }}
                    </span>
                    <span class="c-date">{{ formatDate(comment.createdAt) }}</span>
                  </div>
                  <p class="c-text">{{ comment.content }}</p>

                  <button v-if="comment.userId === currentUserId"
                          class="btn-delete-cmt"
                          @click="deleteComment(comment.id)">
                    Xóa
                  </button>
                </div>
              </div>

              <div v-if="comments.length === 0" class="text-muted text-center py-3">
                Chưa có bình luận nào. Hãy là người đầu tiên!
              </div>
            </div>
          </div>
        </div>

        <div class="col-lg-4 artwork-info-col">
          <div class="info-sticky-wrapper">
            <div class="museum-label">
              <h2 class="artist-name-heading">{{ artwork.artistName || 'Họa sĩ ẩn danh' }}</h2>
              <h1 class="artwork-title">{{ artwork.title }}</h1>

              <div class="artwork-meta-grid">
                <div class="meta-row">
                  <span class="label">Năm sáng tác:</span>
                  <span class="value">{{ artwork.yearCreated || 'N/A' }}</span>
                </div>
                <div class="meta-row" v-if="artwork.collectionTitle">
                  <span class="label">Bộ sưu tập:</span>
                  <span class="value">{{ artwork.collectionTitle }}</span>
                </div>
                <div class="meta-row">
                  <span class="label">Chất liệu:</span>
                  <span class="value">{{ artwork.medium }} ({{ artwork.material }})</span>
                </div>
                <div class="meta-row">
                  <span class="label">Kích thước:</span>
                  <span class="value">
                    {{ artwork.widthCm }}x{{ artwork.heightCm }}{{ artwork.depthCm ? 'x' + artwork.depthCm : '' }} cm
                  </span>
                </div>
              </div>

              <div class="artwork-stats-box">
                <div class="stat-item"><span class="icon">👁</span> {{ stats.views }} Views</div>
                <div class="stat-item"><span class="icon">♥</span> {{ stats.likes }} Likes</div>
                <div class="stat-item"><span class="icon">↗</span> {{ stats.shares }} Shares</div>
              </div>
            </div>

            <div class="artwork-description">
              <p>{{ artwork.description }}</p>
            </div>

            <div class="action-buttons">
              <button class="btn-action-outline" :class="{ 'active-like': isLiked }" @click="toggleLike">
                {{ isLiked ? '♥ Đã Yêu Thích' : '♡ Yêu Thích' }}
              </button>
              <button class="btn-action-black" @click="showContactModal = true">
                Liên hệ sở hữu
              </button>
            </div>

            <div class="artist-mini-profile">
              <div class="artist-avatar">
                <img src="https://via.placeholder.com/60" alt="Artist">
              </div>
              <div class="artist-info">
                <span class="sub">Về Họa Sĩ</span>
                <h4>{{ artwork.artistName }}</h4>
                <router-link :to="`/artist?id=${artwork.artistId}`" class="link-profile">Xem hồ sơ nghệ sĩ →</router-link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showContactModal" class="contact-modal-backdrop" @click.self="showContactModal = false">
      <div class="contact-modal reveal-up">
        <div class="modal-header">
          <h3>Liên Hệ Sở Hữu Tác Phẩm</h3>
          <button class="btn-close" @click="showContactModal = false">✕</button>
        </div>
        <div class="modal-body">
          <p>Bạn đang quan tâm đến tác phẩm: <strong>{{ artwork.title }}</strong></p>
          <div class="contact-info">
            <div class="info-row"><span class="lbl">Email:</span><span class="val">lehoangson11041996@gmail.com</span></div>
            <div class="info-row"><span class="lbl">Điện thoại:</span><span class="val">0898 988 818</span></div>
          </div>
          <a :href="`mailto:lehoangson11041996@gmail.com?subject=Quan tâm tác phẩm ${artwork.title}&body=Xin chào, tôi là User ID: ${currentUserId}. Tôi quan tâm đến tác phẩm này.`" class="btn-send-mail">✉️ Gửi Email Ngay</a>
        </div>
      </div>
    </div>

  </div>
  <div v-else class="text-center py-5 loading-text">Đang tải tác phẩm...</div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';

const route = useRoute();
const router = useRouter();

// Dữ liệu
const artwork = ref(null);
const relatedPosts = ref([]);
const comments = ref([]);
const newComment = ref('');
const isSubmitting = ref(false); // Trạng thái nút gửi comment

// Trạng thái & User
const showContactModal = ref(false);
const expandedPostIds = ref({});
const isLiked = ref(false);
const currentUserId = 1; // FIX CỨNG ADMIN ID = 1
const currentUser = ref({
  name: "Em Yêu (Admin)",
  avatar: "https://ui-avatars.com/api/?name=Em+Yeu&background=0D8ABC&color=fff"
});

// Stats
const stats = ref({ views: 0, likes: 0, shares: 0 });

// --- 1. KHỞI TẠO ---
const initData = async () => {
  const id = route.params.id;
  if (!id) return;

  try {
    const resArt = await axios.get(`/api/artworks/${id}`);
    artwork.value = resArt.data;

    // Gọi song song các API
    await Promise.all([
      fetchRealTimeStats(id),
      fetchRelatedPosts(id),
      fetchComments(id),
      checkIfUserLiked(id)
    ]);
  } catch (error) {
    console.error("Lỗi khởi tạo:", error);
  }
};

// --- 2. STATS & LIKE ---
const fetchRealTimeStats = async (id) => {
  try {
    const [resViews, resLikes, resShares] = await Promise.all([
      axios.get(`/api/stats/views/artwork/${id}`),
      axios.get(`/api/likes/artwork/${id}/count`),
      axios.get(`/api/shares/artwork/${id}/count`)
    ]);
    stats.value = { views: resViews.data, likes: resLikes.data, shares: resShares.data };
  } catch (e) { console.error("Lỗi stats"); }
};

const checkIfUserLiked = async (artworkId) => {
  try {
    const res = await axios.get(`/api/likes/artwork/${artworkId}/users`);
    const users = res.data;
    isLiked.value = !!users.find(u => u.id === currentUserId);
  } catch (e) { console.error("Lỗi check like"); }
};

const toggleLike = async () => {
  try {
    await axios.post(`/api/likes/artwork/${artwork.value.id}`, null, { params: { userId: currentUserId } });
    isLiked.value = !isLiked.value;
    const resCount = await axios.get(`/api/likes/artwork/${artwork.value.id}/count`);
    stats.value.likes = resCount.data;
    alert(isLiked.value ? "Đã yêu thích!" : "Đã bỏ yêu thích!");
  } catch (e) { alert("Lỗi tương tác."); }
};

// --- 3. COMMENTS (API THẬT) ---
const fetchComments = async (artworkId) => {
  try {
    // GET /api/comments/artwork/{artworkId}
    const res = await axios.get(`/api/comments/artwork/${artworkId}`);
    // Đảo ngược mảng để comment mới nhất lên đầu
    comments.value = res.data.reverse();
  } catch (e) {
    console.error("Lỗi tải bình luận:", e);
  }
};

const handlePostComment = async () => {
  if (!newComment.value.trim()) return;
  isSubmitting.value = true;

  try {
    // Payload theo CommentDTO
    const payload = {
      userId: currentUserId,
      targetType: 'ARTWORK',
      targetId: artwork.value.id,
      content: newComment.value
    };

    // POST /api/comments
    const res = await axios.post('/api/comments', payload);

    // Thêm comment mới vào đầu danh sách hiển thị
    comments.value.unshift(res.data);
    newComment.value = ''; // Reset ô nhập
  } catch (e) {
    console.error("Lỗi gửi bình luận:", e);
    alert("Không thể gửi bình luận. Vui lòng thử lại.");
  } finally {
    isSubmitting.value = false;
  }
};

const deleteComment = async (commentId) => {
  if(!confirm("Bạn có chắc muốn xóa bình luận này?")) return;
  try {
    // DELETE /api/comments/{id}?userId=...
    await axios.delete(`/api/comments/${commentId}`, { params: { userId: currentUserId } });
    // Xóa khỏi danh sách hiển thị
    comments.value = comments.value.filter(c => c.id !== commentId);
  } catch (e) {
    alert("Không thể xóa bình luận.");
  }
}

// --- 4. POSTS (GIỮ NGUYÊN) ---
const fetchRelatedPosts = async (artworkId) => {
  try {
    const res = await axios.get('/api/posts');
    relatedPosts.value = res.data.filter(p => p.artwork && p.artwork.id == artworkId);
  } catch (e) { console.error("Lỗi tải bài viết"); }
};

const togglePostExpand = (id) => expandedPostIds.value[id] = !expandedPostIds.value[id];
const isPostExpanded = (id) => !!expandedPostIds.value[id];
const getShortContent = (html) => html ? (html.replace(/<[^>]*>?/gm, '').substring(0, 300) + (html.length > 300 ? '...' : '')) : '';

const formatDate = (str) => str ? new Date(str).toLocaleDateString('vi-VN', { year: 'numeric', month: 'long', day: 'numeric', hour: '2-digit', minute:'2-digit' }) : '';

watch(() => route.params.id, () => { initData(); window.scrollTo(0,0); });
onMounted(() => { initData(); window.scrollTo(0,0); });
</script>

<style scoped>
/* GIỮ NGUYÊN CSS NHƯ CŨ, CHỈ THÊM CHÚT CHO COMMENT */
@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,600;0,700;1,400&family=Inter:wght@300;400;500;600&display=swap');

.artwork-detail-page { background-color: #fdfdfd; min-height: 100vh; font-family: 'Inter', sans-serif; color: #222; padding-top: 80px; }
.loading-text { font-size: 1.2rem; color: #666; margin-top: 100px; }
.nav-back-container { padding: 20px 40px; border-bottom: 1px solid #eee; background: #fff; }
.btn-back { background: none; border: none; font-size: 14px; text-transform: uppercase; letter-spacing: 1px; color: #666; cursor: pointer; transition: color 0.3s; }
.btn-back:hover { color: #000; }
.content-container { padding: 0; }
.artwork-display-col { background-color: #f4f4f4; padding: 60px 40px; min-height: 100vh; display: flex; flex-direction: column; align-items: center; }
.artwork-frame { box-shadow: 0 30px 60px rgba(0,0,0,0.15); max-width: 90%; background: #fff; padding: 15px; margin-bottom: 60px; }
.main-image { display: block; max-width: 100%; height: auto; max-height: 80vh; }

.related-post-container { width: 100%; max-width: 800px; margin-bottom: 50px; }
.post-editorial-box { background: #fff; padding: 40px; border-radius: 4px; box-shadow: 0 5px 20px rgba(0,0,0,0.05); margin-bottom: 30px; }
.editorial-label { font-size: 11px; text-transform: uppercase; color: #999; margin-bottom: 10px; display: block; }
.editorial-title { font-family: 'Playfair Display', serif; font-size: 1.8rem; margin-bottom: 15px; }
.editorial-meta { font-size: 13px; color: #666; margin-bottom: 20px; display: flex; gap: 10px; }
.editorial-body { font-size: 16px; line-height: 1.7; color: #333; text-align: justify; }
.btn-read-full { background: transparent; border: 1px solid #333; padding: 8px 20px; text-transform: uppercase; font-size: 11px; cursor: pointer; transition: 0.3s; }
.btn-read-full:hover { background: #333; color: #fff; }

.artwork-info-col { padding: 60px 50px; background-color: #fff; border-left: 1px solid #eaeaea; }
.info-sticky-wrapper { position: sticky; top: 100px; }
.museum-label { margin-bottom: 30px; border-bottom: 1px solid #111; padding-bottom: 20px; }
.artist-name-heading { font-size: 1.2rem; text-transform: uppercase; color: #555; margin-bottom: 10px; }
.artwork-title { font-family: 'Playfair Display', serif; font-size: 2.5rem; font-weight: 700; font-style: italic; margin-bottom: 20px; }
.artwork-meta-grid { font-size: 14px; color: #444; margin-bottom: 20px; }
.meta-row { display: flex; justify-content: space-between; border-bottom: 1px solid #eee; padding: 8px 0; }
.meta-row .label { font-weight: 600; color: #888; }
.artwork-stats-box { display: flex; gap: 15px; margin-top: 15px; background: #f9f9f9; padding: 10px; border-radius: 4px; }
.stat-item { font-size: 13px; color: #555; font-weight: 600; }
.artwork-description { font-size: 15px; line-height: 1.6; color: #333; margin-bottom: 30px; text-align: justify; }
.action-buttons { display: flex; gap: 10px; margin-bottom: 40px; }
.btn-action-black { flex: 1; background: #111; color: #fff; border: 1px solid #111; padding: 12px; text-transform: uppercase; font-size: 12px; cursor: pointer; }
.btn-action-outline { flex: 1; background: transparent; color: #111; border: 1px solid #111; padding: 12px; text-transform: uppercase; font-size: 12px; cursor: pointer; transition: 0.3s; }
.btn-action-outline:hover { background: #f5f5f5; }
.active-like { background: #e74c3c; border-color: #e74c3c; color: #fff; }
.artist-mini-profile { display: flex; align-items: center; gap: 15px; padding: 20px; background: #f9f9f9; border-radius: 4px; }
.artist-avatar img { width: 50px; height: 50px; border-radius: 50%; object-fit: cover; }
.artist-info h4 { margin: 0; font-family: 'Playfair Display', serif; font-size: 16px; }
.link-profile { font-size: 12px; color: #000; }

.comments-section-wrapper { width: 100%; max-width: 800px; margin-top: 20px; }
.section-heading { font-family: 'Playfair Display', serif; font-size: 1.6rem; margin-bottom: 10px; }
.divider-small { width: 40px; height: 3px; background: #111; margin-bottom: 20px; }
.comment-input-box { background: #fff; padding: 20px; border: 1px solid #eee; margin-bottom: 30px; }
.comment-textarea { width: 100%; border: none; border-bottom: 1px solid #ddd; padding: 10px 0; outline: none; }
.btn-submit-comment { background: #111; color: #fff; border: none; padding: 8px 20px; font-size: 11px; text-transform: uppercase; margin-top: 10px; cursor: pointer; }
.btn-submit-comment:disabled { background: #ccc; cursor: not-allowed; }
.comment-item { display: flex; gap: 15px; padding: 20px 0; border-bottom: 1px solid #f5f5f5; }
.comment-avatar img { width: 40px; height: 40px; border-radius: 50%; }
.comment-content { flex: 1; }
.c-name { font-weight: 600; font-size: 13px; }
.c-date { font-size: 11px; color: #999; margin-left: 10px; }
.c-text { font-size: 14px; color: #444; margin: 5px 0 0; }
.btn-delete-cmt { font-size: 11px; color: #e74c3c; background: none; border: none; cursor: pointer; margin-top: 5px; padding: 0; }
.btn-delete-cmt:hover { text-decoration: underline; }

.contact-modal-backdrop { position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.6); z-index: 9999; display: flex; justify-content: center; align-items: center; }
.contact-modal { background: #fff; width: 90%; max-width: 500px; border-radius: 8px; overflow: hidden; box-shadow: 0 10px 40px rgba(0,0,0,0.2); }
.modal-header { padding: 20px; border-bottom: 1px solid #eee; display: flex; justify-content: space-between; align-items: center; }
.modal-header h3 { margin: 0; font-family: 'Playfair Display', serif; font-size: 1.5rem; }
.btn-close { background: none; border: none; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 30px; }
.contact-info { margin: 20px 0; background: #f9f9f9; padding: 15px; border-radius: 4px; }
.info-row { display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 14px; }
.btn-send-mail { display: block; width: 100%; padding: 12px; background: #0052cc; color: #fff; text-align: center; text-decoration: none; border-radius: 4px; font-weight: 600; }
.btn-send-mail:hover { background: #0041a3; }

.reveal-up { animation: fadeInUp 0.6s ease-out; }
@keyframes fadeInUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }

@media (max-width: 991px) {
  .artwork-display-col { padding: 30px 15px; }
  .artwork-info-col { border-left: none; padding: 30px 20px; }
  .info-sticky-wrapper { position: static; }
}
</style>