import { createRouter, createWebHashHistory } from 'vue-router'
import { getUser, hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'

import Login from '@/views/auth/Login.vue'
import Register from '@/views/auth/Register.vue'
import MainLayout from '@/layout/MainLayout.vue'
import Home from '@/views/Home.vue'
import UserList from '@/views/system/UserList.vue'
import RoleList from '@/views/system/RoleList.vue'
import MenuList from '@/views/system/MenuList.vue'
import DictList from '@/views/system/DictList.vue'
import LogList from '@/views/system/LogList.vue'
import CategoryList from '@/views/basic/CategoryList.vue'
import GoodsList from '@/views/basic/GoodsList.vue'
import SupplierList from '@/views/basic/SupplierList.vue'
import InboundList from '@/views/stock/InboundList.vue'
import OutboundList from '@/views/stock/OutboundList.vue'
import InventoryList from '@/views/inventory/InventoryList.vue'
import Profile from '@/views/profile/Profile.vue'

/**
 * 路由 path 与 menu.path 一一对应（docs/命名规范.md §3.1）。
 * meta.perm 是前端守卫用的权限码；后端 PermissionFilter 才是最终防线。
 */
const routes = [
  { path: '/login', name: 'Login', component: Login, meta: { public: true } },
  { path: '/register', name: 'Register', component: Register, meta: { public: true } },
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', name: 'Home', component: Home, meta: { title: '首页' } },
      { path: 'profile', name: 'Profile', component: Profile, meta: { title: '个人中心' } },
      { path: 'user', name: 'UserList', component: UserList, meta: { title: '用户管理', perm: 'user:list' } },
      { path: 'role', name: 'RoleList', component: RoleList, meta: { title: '角色管理', perm: 'role:list' } },
      { path: 'menu', name: 'MenuList', component: MenuList, meta: { title: '菜单管理', perm: 'menu:list' } },
      { path: 'dict', name: 'DictList', component: DictList, meta: { title: '数据字典', perm: 'dict:list' } },
      { path: 'log', name: 'LogList', component: LogList, meta: { title: '操作日志', perm: 'log:list' } },
      { path: 'category', name: 'CategoryList', component: CategoryList, meta: { title: '商品分类', perm: 'category:list' } },
      { path: 'goods', name: 'GoodsList', component: GoodsList, meta: { title: '商品信息', perm: 'goods:list' } },
      { path: 'supplier', name: 'SupplierList', component: SupplierList, meta: { title: '供应商管理', perm: 'supplier:list' } },
      { path: 'inbound', name: 'InboundList', component: InboundList, meta: { title: '入库单管理', perm: 'inbound:list' } },
      { path: 'outbound', name: 'OutboundList', component: OutboundList, meta: { title: '出库单管理', perm: 'outbound:list' } },
      { path: 'inventory', name: 'InventoryList', component: InventoryList, meta: { title: '库存查询', perm: 'inventory:list' } }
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
  if (to.meta.perm && !hasPerm(to.meta.perm)) {
    toast('没有访问权限：' + to.path, 'error')
    return { path: '/' }
  }
  return true
})

export default router