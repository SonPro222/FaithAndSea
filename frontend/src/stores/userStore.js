import { defineStore } from 'pinia';
import axios from 'axios';

export const useUserStore = defineStore('user', {
    state: () => ({
        user: null,       // Chứa thông tin user (id, name, avatar...)
        isLoading: false
    }),

    getters: {
        isAuthenticated: (state) => !!state.user, // Trả về true nếu đã đăng nhập
    },

    actions: {
        // Hàm này gọi ngay khi F5 trang web
        async fetchUser() {
            this.isLoading = true;
            try {
                // Gọi API Backend kiểm tra Session
                const res = await axios.get('/api/auth/me');
                this.user = res.data;
                console.log("Đã đăng nhập:", this.user.fullName);
            } catch (error) {
                // Nếu lỗi 401 (Chưa đăng nhập) -> Set user = null
                this.user = null;
                console.log("Chưa đăng nhập (Khách vãng lai)");
            } finally {
                this.isLoading = false;
            }
        },

        // Hàm đăng xuất
        async logout() {
            try {
                await axios.post('/api/auth/logout');
                this.user = null;
                // Reload trang hoặc chuyển về Home
                window.location.href = '/';
            } catch (error) {
                console.error("Lỗi đăng xuất", error);
            }
        }
    }
});