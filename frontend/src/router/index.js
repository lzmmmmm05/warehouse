import { createRouter, createWebHashHistory } from 'vue-router'
import { getUser, hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'

import Login from '@/views/auth/Login.vue'
import Register from '@/views/auth/Register.vue'
import MainLayout from '@/layout/MainLayout.vue'
import Home from '@/views/Home.vue'
import UserList from '@/views/system/UserList.vue'
import GoodsList from '@/views/basic/GoodsList.vue'
import Placeholder from '@/views/common/Placeholder.vue'

/**
 * 路由与 menu.path 一一对应（docs/命名规范.md §3.1）。
 * meta.perm 为空表示登录即可访问；有值则前端校验（后端 PermissionFilter 才是最终防线）。
 */
const routes = [
  { path: '/login', name: 'Login', component: Login, meta: { public: true } },
  { path: '/register', name: 'Register', component: Register, meta: { public: true } },
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', name: 'Home', component: Home, meta: { title: '首页' } },
      { path: 'user', name: 'UserList', component: UserList, meta: { perm: 'user:list' } },
      { path: 'role', name: 'RoleList', component: Placeholder, meta: { perm: 'role:list', title: '角色管理', owner: '徐培博' } },
      { path: 'menu', name: 'MenuList', component: Placeholder, meta: { perm: 'menu:list', title: '菜单管理', owner: '徐培博' } },
      { path: 'dict', name: 'DictList', component: Placeholder, meta: { perm: 'dict:list', title: '数据字典', owner: '徐培博' } },
      { path: 'log', name: 'LogList', component: Placeholder, meta: { perm: 'log:list', title: '操作日志', owner: '徐培博' } },
      { path: 'category', name: 'CategoryList', component: Placeholder, meta: { perm: 'category:list', title: '商品分类', owner: '朱栗坤' } },
      { path: 'goods', name: 'GoodsList', component: GoodsList, meta: { perm: 'goods:list' } },
      { path: 'supplier', name: 'SupplierList', component: Placeholder, meta: { perm: 'supplier:list', title: '供应商管理', owner: '朱栗坤' } },
      { path: 'inbound', name: 'InboundList', component: Placeholder, meta: { perm: 'inbound:list', title: '入库单管理', owner: '刘子铭' } },
      { path: 'outbound', name: 'OutboundList', component: Placeholder, meta: { perm: 'outbound:list', title: '出库单管理', owner: '刘子铭' } },
      { path: 'inventory', name: 'InventoryList', component: Placeholder, meta: { perm: 'inventory:list', title: '库存查询', owner: '佟文祺' } }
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