// 归属：徐培博（公共基础模块）
/**
 * 轻量提示（不引入 UI 框架）。需要 Element Plus 时把 toast 换成 ElMessage 即可。
 */
export function toast(msg, type = 'error', duration = 2600) {
  if (!msg) return
  const el = document.createElement('div')
  el.className = 'wms-toast wms-toast-' + type
  el.textContent = msg
  document.body.appendChild(el)
  setTimeout(() => {
    el.classList.add('wms-toast-out')
    setTimeout(() => el.remove(), 300)
  }, duration)
}

export default toast