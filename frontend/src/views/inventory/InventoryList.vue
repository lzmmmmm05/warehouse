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
            <th>商品编号</th><th>商品名称</th><th>规格</th><th>单位</th>
            <th>库存数量</th><th>安全库存</th><th>库存状态</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.goodsId">
            <td><code>{{ row.goodsNo }}</code></td>
            <td>{{ row.goodsName }}</td>
            <td>{{ row.spec || '-' }}</td>
            <td>{{ unitText(row.unit) }}</td>
            <td><strong>{{ row.stockQty }}</strong></td>
            <td>{{ row.safetyQty }}</td>
            <td><span class="wms-tag" :class="stockClass(row)">{{ stockText(row) }}</span></td>
          </tr>
          <tr v-if="list.length === 0"><td colspan="7" class="wms-empty">暂无库存数据</td></tr>
        </tbody>
      </table>

      <WmsPager :total="total" :page-num="query.pageNum" :page-size="query.pageSize" @change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import inventoryApi from '@/api/inventory'
import { UNIT_OPTIONS } from '@/utils/const'
import WmsPager from '@/components/WmsPager.vue'
import useCrud from '@/composables/useCrud'

const { list, total, query, load, search, onPage } = useCrud(inventoryApi)
const keyword = query.keyword

onMounted(load)

function unitText(v) {
  const u = UNIT_OPTIONS.find((x) => x.itemValue === v)
  return u ? u.itemText : v || '-'
}

function stockText(row) {
  const qty = Number(row.stockQty) || 0
  const safe = Number(row.safetyQty)
  if (!Number.isNaN(safe) && safe > 0 && qty < safe) return '低于安全库存'
  return '正常'
}
function stockClass(row) {
  return stockText(row) === '正常' ? 'wms-tag-ok' : 'wms-tag-off'
}
</script>
