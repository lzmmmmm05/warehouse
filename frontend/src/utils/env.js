// 归属：徐培博（公共基础模块）
/**
 * 运行环境相关路径。
 * 开发：前端在 5173，/api 由 Vite 代理到后端。
 * 生产：前端产物与后端同域部署在 /warehouse/ 下，接口地址是 /warehouse/api。
 */
export const API_BASE = import.meta.env.PROD ? '/warehouse/api' : '/api'

/** 上传文件等静态资源地址：后端返回 /upload/xxx，生产环境要补 /warehouse 前缀 */
export function assetUrl(path) {
  if (!path) return ''
  if (/^https?:\/\//i.test(path)) return path
  const prefix = import.meta.env.PROD ? '/warehouse' : ''
  return prefix + (path.startsWith('/') ? path : '/' + path)
}

export const IS_PROD = !!import.meta.env.PROD