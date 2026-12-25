<!-- 归属：徐培博（公共基础模块） -->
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
        <div v-for="group in navGroups" :key="group.title" class="wms-nav-group">
          <div class="wms-nav-group-title">{{ group.title }}</div>
          <router-link
            v-for="item in group.items"
            :key="item.path"
            :to="item.path"
            class="wms-nav-item"
            active-class="active"
          >
            {{ item.name }}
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
import authApi from '@/api/auth'

const route = useRoute()
const router = useRouter()
const user = getUser() || { username: '' }

const navGroups = [
  { title: '基础资料', items: [{ path: '/goods', name: '商品信息' }] },
  {
    title: '出入库业务',
    items: [
      { path: '/inbound', name: '入库单管理' },
      { path: '/outbound', name: '出库单管理' }
    ]
  },
  { title: '库存管理', items: [{ path: '/inventory', name: '库存查询' }] }
]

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
