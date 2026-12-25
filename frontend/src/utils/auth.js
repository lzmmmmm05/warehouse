// 归属：徐培博（公共基础模块）
/** 登录态存 localStorage（Session 登录，前端只存身份快照用于渲染） */
const KEY = 'loginUser'

export function getUser() {
  try {
    const raw = localStorage.getItem(KEY)
    return raw ? JSON.parse(raw) : null
  } catch (e) {
    return null
  }
}

export function setUser(user) {
  localStorage.setItem(KEY, JSON.stringify(user))
}

export function clearUser() {
  localStorage.removeItem(KEY)
}
