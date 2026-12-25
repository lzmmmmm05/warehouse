// 归属：徐培博（公共基础模块）
import { createRouter, createWebHashHistory } from 'vue-router'
import { getUser } from '@/utils/auth'

import Login from '@/views/auth/Login.vue'
import Register from '@/views/auth/Register.vue'
import MainLayout from '@/layout/MainLayout.vue'
import Home from '@/views/Home.vue'
import GoodsList from '@/views/basic/GoodsList.vue'
import InboundList from '@/views/stock/InboundList.vue'
import OutboundList from '@/views/stock/OutboundList.vue'
import InventoryList from '@/views/inventory/InventoryList.vue'
import Profile from '@/views/profile/Profile.vue'

const routes = [
  { path: '/login', name: 'Login', component: Login, meta: { public: true } },
  { path: '/register', name: 'Register', component: Register, meta: { public: true } },
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', name: 'Home', component: Home, meta: { title: '首页' } },
      { path: 'profile', name: 'Profile', component: Profile, meta: { title: '个人中心' } },
      { path: 'goods', name: 'GoodsList', component: GoodsList, meta: { title: '商品信息' } },
      { path: 'inbound', name: 'InboundList', component: InboundList, meta: { title: '入库单管理' } },
      { path: 'outbound', name: 'OutboundList', component: OutboundList, meta: { title: '出库单管理' } },
      { path: 'inventory', name: 'InventoryList', component: InventoryList, meta: { title: '库存查询' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  const user = getUser()
  if (to.meta.public) {
    return user && to.path === '/login' ? '/' : true
  }
  if (!user) {
    return { path: '/login' }
  }
  return true
})

export default router
