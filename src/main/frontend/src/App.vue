<template>
  <div id="app">
    <NavBar />
    <div class="container" style="padding-top:70px">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import NavBar from './components/NavBar.vue'
</script>

<style>
body { background: #f5f5f5; font-family: "Microsoft YaHei", sans-serif; }
.container { max-width: 800px; margin: 0 auto; }
</style>
