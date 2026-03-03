// vite.config.js
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    hmr: {
      overlay: false
    },
    proxy: {
      '/students': 'http://localhost:8080',  // Spring Boot 地址
    }
  }
})
