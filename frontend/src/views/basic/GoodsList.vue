<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>商品信息</h2>
        <div class="wms-toolbar-actions">
          <input v-model.trim="keyword" class="wms-input" placeholder="搜索编号/名称" @keyup.enter="search" />
          <button class="wms-btn wms-btn-plain" @click="search">查询</button>
          <button v-if="hasPerm('goods:add')" class="wms-btn wms-btn-primary" disabled title="后端 /api/goods/add 待实现">
            + 新增商品
          </button>
        </div>
      </div>

      <p class="wms-hint">
        本页是给朱栗坤的示例骨架：接口 `/api/goods/list` 由后端 `GoodsServlet` 提供（
        <code>docs/组员接入指南.md</code> §2 有完整模板）。后端就绪后，把 <code>load()</code> 里的注释解开即可。
      </p>

      <table class="wms-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>商品编号</th>
            <th>商品名称</th>
            <th>分类</th>
            <th>规格</th>
            <th>单位</th>
            <th>单价</th>
            <th>安全库存</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.goodsNo }}</td>
            <td>{{ row.goodsName }}</td>
            <td>{{ row.categoryName || row.categoryId }}</td>
            <td>{{ row.spec || '-' }}</td>
            <td>{{ row.unitText || row.unit }}</td>
            <td>{{ row.unitPrice }}</td>
            <td>{{ row.safetyQty }}</td>
            <td>
              <span class="wms-tag" :class="row.status === 1 ? 'wms-tag-ok' : 'wms-tag-off'">
                {{ row.status === 1 ? '启用' : '停用' }}
              </span>
            </td>
            <td class="wms-ops">
              <button v-if="hasPerm('goods:edit')" class="wms-btn wms-btn-link" disabled>修改</button>
              <button v-if="hasPerm('goods:delete')" class="wms-btn wms-btn-link" disabled>删除</button>
            </td>
          </tr>
          <tr v-if="list.length === 0">
            <td colspan="10" class="wms-empty">
              暂无数据（后端 GoodsServlet 尚未实现时这里就是空的）
            </td>
          </tr>
        </tbody>
      </table>

      <WmsPager :total="total" :page-num="query.pageNum" :page-size="query.pageSize" @change="onPageChange" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import goodsApi from '@/api/goods'
import { hasPerm } from '@/utils/auth'
import WmsPager from '@/components/WmsPager.vue'

const list = ref([])
const total = ref(0)
const keyword = ref('')
const query = reactive({ pageNum: 1, pageSize: 10 })

async function load() {
  try {
    const page = await goodsApi.list({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: keyword.value
    })
    list.value = page.list || []
    total.value = page.total || 0
  } catch (e) {
    // 后端未实现时返回 404/403，拦截器已提示，这里保持空列表
    list.value = []
    total.value = 0
  }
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