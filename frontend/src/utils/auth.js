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

/** 是否拥有某个权限码，如 hasPerm('goods:add') */
export function hasPerm(perm) {
  const u = getUser()
  return !!(u && Array.isArray(u.perms) && u.perms.includes(perm))
}

/** 是否拥有某个角色，如 hasRole('admin') */
export function hasRole(code) {
  const u = getUser()
  return !!(u && Array.isArray(u.roleCodes) && u.roleCodes.includes(code))
}