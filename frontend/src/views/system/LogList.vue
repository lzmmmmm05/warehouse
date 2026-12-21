<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>操作日志</h2>
        <div class="wms-toolbar-actions">
          <input v-model.trim="keyword" class="wms-input" placeholder="搜索操作人/模块" @keyup.enter="search" />
          <button class="wms-btn wms-btn-plain" @click="search">查询</button>
        </div>
      </div>

      <table class="wms-table">
        <thead><tr><th>ID</th><th>操作人</th><th>模块</th><th>动作</th><th>IP</th><th>时间</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.username || '-' }}</td>
            <td><code>{{ row.module }}</code></td>
            <td>{{ row.operation }}</td>
            <td>{{ row.ip || '-' }}</td>
            <td>{{ row.createTime || '-' }}</td>
            <td class="wms-ops">
              <button v-if="hasPerm('log:delete')" class="wms-btn wms-btn-link" @click="remove(row)">删除</button>
            </td>
          </tr>
          <tr v-if="list.length === 0"><td colspan="7" class="wms-empty">暂无日志</td></tr>
        </tbody>
      </table>

      <WmsPager :total="total" :page-num="query.pageNum" :page-size="query.pageSize" @change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import logApi from '@/api/log'
import { hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'
import WmsPager from '@/components/WmsPager.vue'
import useCrud from '@/composables/useCrud'

const { list, total, query, load, search, onPage } = useCrud(logApi)
const keyword = query.keyword

onMounted(load)

async function remove(row) {
  if (!confirm('确认删除该日志？')) return
  try {
    await logApi.remove(row.id)
    toast('已删除', 'success')
    load()
  } catch (e) {
    // ignore
  }
}
</script>