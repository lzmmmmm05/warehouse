<template>
  <div class="wms-page">
    <div class="wms-card">
      <h2>欢迎，{{ user.realName || user.username }}</h2>
      <p class="wms-muted">当前角色：{{ roleText }}</p>

      <div class="wms-stat-row">
        <div class="wms-stat">
          <strong>{{ (user.perms || []).length }}</strong>
          <span>权限点</span>
        </div>
        <div class="wms-stat">
          <strong>{{ menuCount }}</strong>
          <span>可见菜单</span>
        </div>
        <div class="wms-stat">
          <strong>{{ (user.roleCodes || []).length }}</strong>
          <span>角色数</span>
        </div>
      </div>
    </div>

    <div class="wms-card">
      <h3>快速开始</h3>
      <ul class="wms-list">
        <li>左侧菜单按登录时后端返回的权限树动态生成（`menu` 表 + `role_menu`）。</li>
        <li>按钮按权限码显隐：<code>v-if="hasPerm('goods:add')"</code>，后端 `PermissionFilter` 同样校验。</li>
        <li>接口统一走 <code>src/api/*.js</code>，返回 `{code,msg,data}`，拦截器已统一处理 401/403。</li>
      </ul>
    </div>

    <div class="wms-card">
      <h3>本机环境</h3>
      <table class="wms-table">
        <tbody>
          <tr><th>后端</th><td>http://localhost:8090/warehouse（Tomcat 9）</td></tr>
          <tr><th>前端</th><td>http://localhost:5173（Vite，/api 已代理）</td></tr>
          <tr><th>数据库</th><td>MySQL 8.0.29 : 3307 / warehouse</td></tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { getUser } from '@/utils/auth'
import { ROLE_TEXT } from '@/utils/const'

const user = getUser() || { username: '', perms: [], roleCodes: [], menus: [] }
const roleText = (user.roleCodes || []).map((c) => ROLE_TEXT[c] || c).join(' / ')
const menuCount = (user.menus || []).filter((m) => m.menuType === 'C').length
</script>