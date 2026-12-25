// 归属：徐培博（公共基础模块）
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

/**
 * 开发：vite dev（5173），/api 与 /upload 代理到 8090，改 cookiePath 避免 session 丢失。
 * 生产：npm run deploy → 产物拷进 Tomcat 的 warehouse 应用目录，单端口 8090 访问
 *       http://localhost:8090/warehouse/ ，因此 base 要带 /warehouse/。
 */
export default defineConfig(({ command }) => ({
  base: command === 'build' ? '/warehouse/' : '/',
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
      '/api': {
        target: 'http://localhost:8090',
        changeOrigin: true,
        cookiePathRewrite: '/',
        rewrite: (path) => '/warehouse' + path
      },
      '/upload': {
        target: 'http://localhost:8090',
        changeOrigin: true,
        rewrite: (path) => '/warehouse' + path
      }
    }
  }
}))