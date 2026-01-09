import { createRouter, createWebHistory } from 'vue-router';

const Content = () => import('@/components/TrangChu/Content.vue');
const Artwork = () => import('@/components/TrangChu/Artworks.vue');
const Detail = () => import('@/components/TrangChu/Details.vue');
const Favorite = () => import('@/components/TrangChu/Favorite.vue');
const Admin = () => import('@/components/Admin/Admin.vue');
const Artist = () => import('@/components/TrangChu/Artist.vue');
const routes = [
    {
        path: '/artist',
        name: 'artist',
        component: Artist
    },
    {
        path: '/admin',
        name: 'admin',
        component: Admin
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

export default router;
