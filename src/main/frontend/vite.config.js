import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/login': 'http://localhost:8080',
      '/goods': 'http://localhost:8080',
      '/miaosha': 'http://localhost:8080',
      '/order': 'http://localhost:8080',
      '/user': 'http://localhost:8080'
    }
  },
  build: {
    outDir: '../static'
  }
})
