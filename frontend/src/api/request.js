// 归属：徐培博（公共基础模块）
import axios from 'axios'
import { toast } from '@/utils/toast'
import { clearUser } from '@/utils/auth'
import { API_BASE } from '@/utils/env'

/**
 * 全局唯一 axios 实例。
 * - baseURL：开发 '/api'（Vite 代理）／生产 '/warehouse/api'（同域部署）
 * - withCredentials：后端是 HttpSession 登录，必须带 Cookie
 * - 成功时直接返回 data，失败统一弹提示；401 清登录态跳登录页
 */
const request = axios.create({
  baseURL: API_BASE,
  timeout: 10000,
  withCredentials: true
})

request.interceptors.response.use(
  (res) => {
    const body = res.data || {}
    if (body.code === 200) {
      return body.data
    }
    if (body.code === 401) {
      clearUser()
      toast(body.msg || '登录已过期，请重新登录', 'error')
      if (location.hash !== '#/login') {
        location.hash = '#/login'
      }
      return Promise.reject(new Error(body.msg || '401'))
    }
    toast(body.msg || '操作失败', 'error')
    return Promise.reject(new Error(body.msg || '业务失败'))
  },
  (err) => {
    toast('网络异常：' + (err.message || '检查后端 8090 是否启动'), 'error')
    return Promise.reject(err)
  }
)

export default request