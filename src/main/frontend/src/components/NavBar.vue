<template>
  <nav class="navbar navbar-inverse navbar-fixed-top">
    <div class="container">
      <div class="navbar-header">
        <router-link class="navbar-brand" to="/goods">秒杀系统</router-link>
      </div>
      <ul class="nav navbar-nav navbar-right">
        <li v-if="user"><a href="#">{{ user.nickname || user.id }}</a></li>
        <li><router-link to="/goods">商品列表</router-link></li>
      </ul>
    </div>
  </nav>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../api/request.js'

const user = ref(null)
onMounted(async () => {
  try {
    const res = await request.get('/user/info')
    user.value = res.data
  } catch (e) { /* 未登录 */ }
})
</script>
