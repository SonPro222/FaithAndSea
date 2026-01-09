<script setup>
import NavBar from './components/TrangChu/NavBar.vue'
import Content from "@/components/TrangChu/Content.vue";
import FooterBar from "./components/TrangChu/FooterBar.vue";

</script>

<template>
  <NavBar></NavBar>


<main>
  <router-view></router-view>
</main>

<!--  <FooterBar>-->

  <FooterBar></FooterBar>
</template>

<style scoped></style>
