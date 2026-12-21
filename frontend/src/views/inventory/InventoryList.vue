<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>库存查询</h2>
        <div class="wms-toolbar-actions">
          <input v-model.trim="keyword" class="wms-input" placeholder="搜索商品编号/名称" @keyup.enter="search" />
          <button class="wms-btn wms-btn-plain" @click="search">查询</button>
        </div>
      </div>

      <table class="wms-table">
        <thead>
          <tr>
            <th>商品编号</th><th>商品名称</th><th>分类</th><th>库存总量</th>
            <th>冻结</th><th>可用</th><th>状态</th><th>最近入库</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td><code>{{ row.goodsNo }}</code></td>
            <td>{{ row.goodsName }}</td>
            <td>{{ row.categoryName || '-' }}</td>
            <td>{{ row.stockQty }}</td>
            <td>{{ row.frozenQty }}</td>
            <td><strong>{{ row.availableQty }}</strong></td>
            <td><span class="wms-tag" :class="stockClass(row)">{{ stockText(row) }}</span></td>
            <td>{{ row.lastInTime || '-' }}</td>
            <td class="wms-ops">
              <button class="wms-btn wms-btn-link" @click="openDetail(row)">详情</button>
            </td>
          </tr>
          <tr v-if="list.length === 0"><td colspan="9" class="wms-empty">暂无库存数据</td></tr>
        </tbody>
      </table>

      <WmsPager :total="total" :page-num="query.pageNum" :page-size="query.pageSize" @change="onPage" />
    </div>

    <WmsDialog v-model="detailVisible" title="库存详情" width="700px">
      <p class="wms-muted">{{ detail.goodsName }}（{{ detail.goodsNo }}）</p>
      <div class="wms-stat-row">
        <div class="wms-stat"><strong>{{ detail.stockQty }}</strong><span>库存总量</span></div>
        <div class="wms-stat"><strong>{{ detail.frozenQty }}</strong><span>冻结</span></div>
        <div class="wms-stat"><strong>{{ detail.availableQty }}</strong><span>可用</span></div>
      </div>

      <h3 style="margin-top: 16px">出入库流水</h3>
      <table class="wms-table">
        <thead><tr><th>时间</th><th>类型</th><th>变动</th><th>变动前</th><th>变动后</th><th>来源单据</th></tr></thead>
        <tbody>
          <tr v-for="log in logs" :key="log.id">
            <td>{{ log.createTime }}</td>
            <td>{{ changeTypeText(log.changeType) }}</td>
            <td>{{ log.changeQty }}</td>
            <td>{{ log.beforeQty }}</td>
            <td>{{ log.afterQty }}</td>
            <td><code>{{ log.bizNo || '-' }}</code></td>
          </tr>
          <tr v-if="logs.length === 0"><td colspan="6" class="wms-empty">暂无流水</td></tr>
        </tbody>
      </table>

      <template #footer>
        <button class="wms-btn wms-btn-plain" @click="detailVisible = false">关闭</button>
      </template>
    </WmsDialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import inventoryApi from '@/api/inventory'
import dictApi from '@/api/dict'
import { toast } from '@/utils/toast'
import WmsPager from '@/components/WmsPager.vue'
import WmsDialog from '@/components/WmsDialog.vue'
import useCrud from '@/composables/useCrud'

const { list, total, query, load, search, onPage } = useCrud(inventoryApi)
const keyword = query.keyword

const detailVisible = ref(false)
const detail = reactive({ goodsNo: '', goodsName: '', stockQty: 0, frozenQty: 0, availableQty: 0 })
const logs = ref([])
const changeTypes = ref([])

onMounted(async () => {
  load()
  try { changeTypes.value = (await dictApi.items('stock_change_type')) || [] } catch (e) { changeTypes.value = [] }
})

function stockText(row) {
  const qty = Number(row.availableQty) || 0
  const safe = Number(row.safetyQty)
  if (!Number.isNaN(safe) && safe > 0 && qty < safe) return '低于安全库存'
  return '正常'
}
function stockClass(row) {
  return stockText(row) === '正常' ? 'wms-tag-ok' : 'wms-tag-off'
}
function changeTypeText(v) {
  const t = changeTypes.value.find((x) => x.itemValue === v)
  return t ? t.itemText : v || '-'
}

async function openDetail(row) {
  Object.assign(detail, row)
  logs.value = []
  detailVisible.value = true
  try {
    const data = await inventoryApi.detail(row.goodsId || row.id)
    if (data && typeof data === 'object') Object.assign(detail, data)
  } catch (e) {
    // 后端未实现 detail 时用列表行数据
  }
  try {
    const page = await inventoryApi.logs({ goodsId: row.goodsId || row.id, pageNum: 1, pageSize: 50 })
    logs.value = (page && page.list) || []
  } catch (e) {
    logs.value = []
  }
}
</script>