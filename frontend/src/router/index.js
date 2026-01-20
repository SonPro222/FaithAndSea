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
const DesignTitleTab = () => import('@/components/Admin/Tab/DesignTitleTab.vue');
const PosterManagerTab = () => import('@/components/Admin/Tab/TabPoster.vue');
const AdminMilestone = () => import('@/components/Admin/Tab/AdminMilestone.vue');
const routes = [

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
            {
                path: 'designtitletab',
                component: DesignTitleTab,
                meta: { title: 'Quản Lý Giao Diện' },

            },
            {
                path: 'poster-manager',
                component: PosterManagerTab,
                meta: { title: 'Quản Lý Poster' }
            },
            {
                path: 'milestone',
                component: AdminMilestone,

            }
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

router.beforeEach(async (to, from, next) => {
    const userStore = useUserStore();

    // 1. Nếu trang không yêu cầu auth thì cho qua
    if (!to.meta.requiresAuth) {
        return next();
    }

    // 2. Load user nếu chưa có
    if (!userStore.user && !userStore.isLoading) {
        await userStore.fetchUser();
    }

    // --- 👇 THÊM ĐOẠN LOG NÀY ĐỂ DEBUG ---
    console.log("--- DEBUG ROUTER GUARD ---");
    console.log("Đang vào trang:", to.path);
    console.log("Quyền yêu cầu (Meta Role):", to.meta.role);
    console.log("User hiện tại:", userStore.user);
    console.log("User Role (Frontend thấy):", userStore.user?.role);
    // -------------------------------------

    // 3. Kiểm tra đăng nhập
    if (!userStore.user) {
        alert("Vui lòng đăng nhập để truy cập!");
        return next('/');
    }

    // 4. Kiểm tra quyền (Role)
    // Lưu ý: Đảm bảo role trong DB là "ADMIN" (viết hoa) giống hệt trong routes
    if (to.meta.role && userStore.user.role !== to.meta.role) {
        console.error(`BỊ CHẶN: User Role '${userStore.user.role}' khác với Yêu cầu '${to.meta.role}'`);
        alert("Bạn không có quyền truy cập trang này!");
        return next('/');
    }

    // 5. Thỏa mãn -> Cho vào
    next();
});

export default router;