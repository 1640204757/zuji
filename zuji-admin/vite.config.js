import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 3001,
    proxy: {
      '/admin': {
        target: 'http://localhost:9011',
        changeOrigin: true
      },
      '/checkin': {
        target: 'http://localhost:9011',
        changeOrigin: true
      }
    }
  }
})
