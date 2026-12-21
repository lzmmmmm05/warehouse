import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    open: false,
    proxy: {
      // 后端 context path 是 /warehouse，所以 /api/** 要重写为 /warehouse/api/**
      '/api': {
        target: 'http://localhost:8090',
        changeOrigin: true,
        rewrite: (path) => '/warehouse' + path
      }
    }
  }
})