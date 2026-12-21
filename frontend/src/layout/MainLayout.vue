<template>
  <div class="wms-layout">
    <aside class="wms-sidebar">
      <div class="wms-brand">
        <span class="wms-brand-mark">W</span>
        <div>
          <strong>仓库管理系统</strong>
          <small>WMS v1.0</small>
        </div>
      </div>

      <nav class="wms-nav">
        <router-link to="/" class="wms-nav-item" active-class="active" exact-active-class="active">
          首页
        </router-link>
        <div v-for="group in groups" :key="group.id" class="wms-nav-group">
          <div class="wms-nav-group-title">{{ group.menuName }}</div>
          <router-link
            v-for="item in group.children"
            :key="item.id"
            :to="item.path"
            class="wms-nav-item"
            active-class="active"
          >
            {{ item.menuName }}
          </router-link>
        </div>
      </nav>
    </aside>

    <div class="wms-main">
      <header class="wms-topbar">
        <div class="wms-topbar-title">{{ pageTitle }}</div>
        <div class="wms-topbar-user">
          <router-link to="/profile" class="wms-user-name" title="个人中心">
            {{ user.realName || user.username }}
          </router-link>
          <span class="wms-user-roles">{{ roleText }}</span>
          <button class="wms-btn wms-btn-plain" @click="logout">退出</button>
        </div>
      </header>

      <main class="wms-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUser, clearUser } from '@/utils/auth'
import { ROLE_TEXT } from '@/utils/const'
import authApi from '@/api/auth'

const route = useRoute()
const router = useRouter()
const user = getUser() || { username: '', perms: [], menus: [], roleCodes: [] }

/** 后端登录返回的 menus（M 目录 + C 菜单），按 parentId 组装侧边栏 */
const groups = computed(() => {
  const menus = Array.isArray(user.menus) ? user.menus : []
  const dirs = menus.filter((m) => m.menuType === 'M')
  return dirs.map((d) => ({
    id: d.id,
    menuName: d.menuName,
    children: menus
      .filter((m) => m.menuType === 'C' && m.parentId === d.id)
      .sort((a, b) => a.sort - b.sort)
  }))
})

const roleText = computed(() =>
  (user.roleCodes || []).map((c) => ROLE_TEXT[c] || c).join(' / ')
)

const pageTitle = computed(() => route.meta.title || route.name || '')

async function logout() {
  try {
    await authApi.logout()
  } catch (e) {
    // 后端已失效也照样清本地
  }
  clearUser()
  router.push('/login')
}
</script>