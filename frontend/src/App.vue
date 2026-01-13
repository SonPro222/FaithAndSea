<!--<script setup>-->
<!--import NavBar from './components/TrangChu/NavBar.vue'-->
<!--import FooterBar from "./components/TrangChu/FooterBar.vue";-->
<!--</script>-->
<!--<template>-->
<!--  <NavBar></NavBar>-->
<!--<main>-->
<!--  <router-view></router-view>-->
<!--</main>-->
<!--  <FooterBar></FooterBar>-->
<!--</template>-->
<!--<style scoped></style>-->
<script setup>
import { onMounted } from 'vue';
import { useUserStore } from '@/stores/userStore';
import NavBar from '@/components/TrangChu/NavBar.vue'; // Ví dụ
import Footer from '@/components/TrangChu/FooterBar.vue';

const userStore = useUserStore();

onMounted(() => {
  // Tự động kiểm tra đăng nhập khi app khởi chạy
  userStore.fetchUser();
});
</script>

<template>
  <NavBar />
  <router-view />
  <Footer />
</template>