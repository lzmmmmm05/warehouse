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
      // cookiePathRewrite: 后端 Set-Cookie 的 Path=/warehouse，浏览器不会把它带给 /api/**，
      // 会让 session 丢失（表现为登录后立刻 401 跳回登录页），这里统一改写成 /
      '/api': {
        target: 'http://localhost:8090',
        changeOrigin: true,
        cookiePathRewrite: '/',
        rewrite: (path) => '/warehouse' + path
      },
      // 商品图片等上传文件（UploadUtil 存到 webapp/upload/），开发环境同样要代理
      '/upload': {
        target: 'http://localhost:8090',
        changeOrigin: true,
        rewrite: (path) => '/warehouse' + path
      }
    }
  }
})