<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>用户管理</h2>
        <div class="wms-toolbar-actions">
          <input
            v-model.trim="keyword"
            class="wms-input"
            placeholder="搜索用户名/姓名"
            @keyup.enter="search"
          />
          <button class="wms-btn wms-btn-plain" @click="search">查询</button>
          <button v-if="hasPerm('user:add')" class="wms-btn wms-btn-primary" disabled title="后端 /api/user/add 待实现">
            + 新增用户
          </button>
        </div>
      </div>

      <table class="wms-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>姓名</th>
            <th>手机号</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.username }}</td>
            <td>{{ row.realName || '-' }}</td>
            <td>{{ row.phone || '-' }}</td>
            <td>
              <span class="wms-tag" :class="row.status === 1 ? 'wms-tag-ok' : 'wms-tag-off'">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td>{{ row.createTime || '-' }}</td>
            <td class="wms-ops">
              <button
                v-if="hasPerm('user:edit')"
                class="wms-btn wms-btn-link"
                disabled
                title="后端 /api/user/update 待实现"
              >修改</button>
              <button
                v-if="hasPerm('user:reset')"
                class="wms-btn wms-btn-link"
                disabled
                title="后端 /api/user/resetPwd 待实现"
              >重置密码</button>
            </td>
          </tr>
          <tr v-if="list.length === 0">
            <td colspan="7" class="wms-empty">暂无数据</td>
          </tr>
        </tbody>
      </table>

      <WmsPager
        :total="total"
        :page-num="query.pageNum"
        :page-size="query.pageSize"
        @change="onPageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import userApi from '@/api/user'
import { hasPerm } from '@/utils/auth'
import WmsPager from '@/components/WmsPager.vue'

const list = ref([])
const total = ref(0)
const keyword = ref('')
const query = reactive({ pageNum: 1, pageSize: 10 })

async function load() {
  const page = await userApi.list({
    pageNum: query.pageNum,
    pageSize: query.pageSize,
    keyword: keyword.value
  })
  list.value = page.list || []
  total.value = page.total || 0
}

function search() {
  query.pageNum = 1
  load()
}

function onPageChange({ pageNum, pageSize }) {
  query.pageNum = pageNum
  query.pageSize = pageSize
  load()
}

onMounted(load)
</script>