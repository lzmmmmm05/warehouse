<template>
  <div class="wms-page">
    <div class="wms-card">
      <h2>欢迎，{{ user.realName || user.username }}</h2>
      <p class="wms-muted">仓库管理系统（精简版）</p>
    </div>

    <div class="wms-card">
      <h3>功能说明</h3>
      <ul class="wms-list">
        <li><strong>商品信息</strong>：维护商品编号、名称、规格、单位、单价、安全库存。</li>
        <li><strong>入库单管理</strong>：新建入库单后立即生效，库存随之增加。</li>
        <li><strong>出库单管理</strong>：新建出库单时会校验库存是否足够，足够则立即生效并扣减库存。</li>
        <li><strong>库存查询</strong>：库存数量按全部入库单和出库单实时汇总。</li>
      </ul>
    </div>

    <div class="wms-card">
      <h3>本机环境</h3>
      <table class="wms-table">
        <tbody>
          <tr><th>后端</th><td>http://localhost:8090/warehouse（Tomcat 9）</td></tr>
          <tr><th>前端</th><td>http://localhost:5173（Vite，/api 已代理）</td></tr>
          <tr><th>数据库</th><td>MySQL / warehouse（7 张表）</td></tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { getUser } from '@/utils/auth'

const user = getUser() || { username: '', realName: '' }
</script>
