<template>
  <div class="login-box">
    <h2 class="text-center">秒杀系统登录</h2>
    <form @submit.prevent="handleLogin">
      <div class="form-group">
        <label>手机号</label>
        <input v-model="mobile" class="form-control" placeholder="请输入手机号" required />
      </div>
      <div class="form-group">
        <label>密码</label>
        <input v-model="password" type="password" class="form-control" placeholder="请输入密码" required />
      </div>
      <button type="submit" class="btn btn-primary btn-block" :disabled="loading">
        {{ loading ? '登录中...' : '登录' }}
      </button>
      <p v-if="error" class="text-danger text-center">{{ error }}</p>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request.js'
import { inputPassToFormPass } from '../utils/md5.js'

const mobile = ref('13000000000')
const password = ref('123456')
const loading = ref(false)
const error = ref('')
const router = useRouter()

async function handleLogin() {
  loading.value = true
  error.value = ''
  try {
    const formPass = inputPassToFormPass(password.value)
    await request.post('/login', { mobile: mobile.value, password: formPass })
    router.push('/goods')
  } catch (e) {
    error.value = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-box { max-width: 360px; margin: 100px auto; padding: 30px; background: #fff; border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,.1); }
</style>
