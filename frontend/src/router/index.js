import { createRouter, createWebHistory } from 'vue-router';
import { useUserStore } from '@/stores/userStore';
const Content = () => import('@/components/TrangChu/Content.vue');
const Artwork = () => import('@/components/TrangChu/Artworks.vue');
const Detail = () => import('@/components/TrangChu/Details.vue');
const Favorite = () => import('@/components/TrangChu/Favorite.vue');
const Admin = () => import('@/components/Admin/Admin.vue');
const Artist = () => import('@/components/TrangChu/Artist.vue');
const ArtistsTab = () => import('@/components/Admin/Tab/ArtistsTab.vue');
const ArtworksTab = () => import('@/components/Admin/Tab/ArtworksTab.vue');
const CollectionsTab = () => import('@/components/Admin/Tab/CollectionsTab.vue');
const DashboardTab = () => import('@/components/Admin/Tab/DashboardTab.vue');
const PostsTab = () => import('@/components/Admin/Tab/PostsTab.vue');
const UsersTab = () => import('@/components/Admin/Tab/UsersTab.vue');
const Poster = () => import('@/components/TrangChu/Poster.vue');
const routes = [
    {
        path: '/poster',
        name: 'Poster',
        component: Poster
    },
    {
        path: '/artist',
        name: 'artist',
        component: Artist
    },
    {
        path: '/admin',
        component: Admin, // File Admin.vue (Layout chính)
        // 👇 THÊM DÒNG NÀY: Đánh dấu trang này cần đăng nhập và phải là ADMIN
        meta: { requiresAuth: true, role: 'ADMIN' },
        children: [
            { path: 'dashboard',
                component: DashboardTab },
            { path: 'users',
                component: UsersTab },
            { path: 'postsTab',
                component: PostsTab },
            { path: 'collectionsTab',
                component: CollectionsTab },
            { path: 'artworksTab',
                component: ArtworksTab },
            { path: 'artistsTab',
                component: ArtistsTab },
        ]
    },

    {
        path: '/',
        name: 'Home',
        component: Content
    },
    {
        path: '/artwork',
        name: 'Artwork',
        component: Artwork
    },
    {
        path: '/details/:id',
        name: 'Detail',
        component: Detail
    },
    {
        path: '/favorite',
        name: 'Favorite',
        component: Favorite
    }
];
const router = createRouter({
    history: createWebHistory(),
    routes
});
// Vẫn trong file router/index.js, đặt trước export default router

router.beforeEach(async (to, from, next) => {
    const userStore = useUserStore();

    // 1. Nếu trang không yêu cầu gì cả (Trang chủ, chi tiết...), cho qua luôn
    if (!to.meta.requiresAuth) {
        return next();
    }

    // 2. Nếu User chưa được load (trường hợp F5 lại trang), phải gọi API lấy thông tin trước
    if (!userStore.user && !userStore.isLoading) {
        await userStore.fetchUser();
    }

    // 3. Kiểm tra đăng nhập
    if (!userStore.user) {
        // Chưa đăng nhập mà đòi vào Admin -> Đuổi về trang chủ (hoặc login)
        alert("Vui lòng đăng nhập để truy cập!");
        return next('/');
    }

    // 4. Kiểm tra quyền (Role)
    if (to.meta.role && userStore.user.role !== to.meta.role) {
        // Đã đăng nhập nhưng không phải ADMIN -> Đuổi về trang chủ
        alert("Bạn không có quyền truy cập trang này!");
        return next('/');
    }

    // 5. Thỏa mãn tất cả -> Cho vào
    next();
});

export default router;