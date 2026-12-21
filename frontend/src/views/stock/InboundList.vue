<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>入库单管理</h2>
        <div class="wms-toolbar-actions">
          <input v-model.trim="keyword" class="wms-input" placeholder="搜索单据号" @keyup.enter="search" />
          <button class="wms-btn wms-btn-plain" @click="search">查询</button>
          <button v-if="hasPerm('inbound:add')" class="wms-btn wms-btn-primary" @click="openAdd">+ 新建入库单</button>
        </div>
      </div>

      <table class="wms-table">
        <thead>
          <tr><th>单据号</th><th>供应商</th><th>类型</th><th>总数量</th><th>总金额</th><th>状态</th><th>制单</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td><code>{{ row.orderNo }}</code></td>
            <td>{{ row.supplierName || row.supplierId || '-' }}</td>
            <td>{{ typeText(row.inType) }}</td>
            <td>{{ row.totalQty }}</td>
            <td>{{ row.totalAmt }}</td>
            <td>
              <span class="wms-tag" :class="statusClass(row.status)">{{ statusText(row.status) }}</span>
            </td>
            <td>{{ row.createBy || '-' }}<br /><small class="wms-muted">{{ row.createTime || '' }}</small></td>
            <td class="wms-ops">
              <button class="wms-btn wms-btn-link" @click="openDetail(row)">明细</button>
              <button v-if="hasPerm('inbound:audit') && row.status === 1" class="wms-btn wms-btn-link" @click="audit(row)">审核入库</button>
              <button v-if="hasPerm('inbound:delete') && row.status !== 2" class="wms-btn wms-btn-link" @click="remove(row)">删除</button>
            </td>
          </tr>
          <tr v-if="list.length === 0"><td colspan="8" class="wms-empty">暂无入库单</td></tr>
        </tbody>
      </table>

      <WmsPager :total="total" :page-num="query.pageNum" :page-size="query.pageSize" @change="onPage" />
    </div>

    <!-- 新建入库单 -->
    <WmsDialog v-model="formVisible" title="新建入库单" width="680px" :loading="saving" @confirm="save">
      <div class="wms-form-grid">
        <label class="wms-field"><span>供应商</span>
          <select v-model.number="form.supplierId" class="wms-select wms-block">
            <option :value="0">请选择</option>
            <option v-for="s in suppliers" :key="s.id" :value="s.id">{{ s.supplierName }}</option>
          </select>
        </label>
        <label class="wms-field"><span>入库类型</span>
          <select v-model="form.inType" class="wms-select wms-block">
            <option v-for="t in inTypes" :key="t.itemValue" :value="t.itemValue">{{ t.itemText }}</option>
          </select>
        </label>
      </div>

      <table class="wms-table">
        <thead><tr><th>商品</th><th>数量</th><th>单价</th><th>小计</th><th></th></tr></thead>
        <tbody>
          <tr v-for="(it, i) in form.items" :key="i">
            <td>
              <select v-model.number="it.goodsId" class="wms-select wms-block">
                <option :value="0">请选择</option>
                <option v-for="g in goods" :key="g.id" :value="g.id">{{ g.goodsName }}</option>
              </select>
            </td>
            <td><input v-model.number="it.inQty" class="wms-input wms-input-sm" type="number" step="1" min="0" /></td>
            <td><input v-model.number="it.unitPrice" class="wms-input wms-input-sm" type="number" step="0.01" min="0" /></td>
            <td>{{ (it.inQty * it.unitPrice).toFixed(2) }}</td>
            <td><button class="wms-btn wms-btn-link" @click="form.items.splice(i, 1)">删除</button></td>
          </tr>
        </tbody>
      </table>
      <button class="wms-btn wms-btn-plain" @click="addItem">+ 添加一行</button>
      <p class="wms-muted">合计数量 {{ totalQty }}，合计金额 {{ totalAmt }}</p>
      <label class="wms-field"><span>备注</span><input v-model.trim="form.remark" /></label>
    </WmsDialog>

    <!-- 明细 -->
    <WmsDialog v-model="detailVisible" title="入库单明细" width="620px">
      <p class="wms-muted">{{ detail.orderNo }} ／ 状态：{{ statusText(detail.status) }}</p>
      <table class="wms-table">
        <thead><tr><th>商品</th><th>数量</th><th>单价</th><th>小计</th></tr></thead>
        <tbody>
          <tr v-for="it in detail.items || []" :key="it.id">
            <td>{{ it.goodsName || it.goodsId }}</td>
            <td>{{ it.inQty }}</td>
            <td>{{ it.unitPrice }}</td>
            <td>{{ it.totalAmt }}</td>
          </tr>
          <tr v-if="!detail.items || detail.items.length === 0"><td colspan="4" class="wms-empty">无明细</td></tr>
        </tbody>
      </table>
      <template #footer>
        <button class="wms-btn wms-btn-plain" @click="detailVisible = false">关闭</button>
      </template>
    </WmsDialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import inboundApi from '@/api/inbound'
import supplierApi from '@/api/supplier'
import goodsApi from '@/api/goods'
import dictApi from '@/api/dict'
import { getUser, hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'
import { ORDER_STATUS_TEXT } from '@/utils/const'
import WmsPager from '@/components/WmsPager.vue'
import WmsDialog from '@/components/WmsDialog.vue'
import useCrud from '@/composables/useCrud'

const { list, total, query, load, search, onPage } = useCrud(inboundApi)
const keyword = query.keyword

const suppliers = ref([])
const goods = ref([])
const inTypes = ref([])
const saving = ref(false)
const formVisible = ref(false)
const detailVisible = ref(false)
const detail = reactive({ orderNo: '', status: 0, items: [] })

const form = reactive({
  supplierId: 0, inType: '1', remark: '',
  items: [{ goodsId: 0, inQty: 1, unitPrice: 0 }]
})

const totalQty = computed(() => form.items.reduce((s, i) => s + (Number(i.inQty) || 0), 0))
const totalAmt = computed(() =>
  form.items.reduce((s, i) => s + (Number(i.inQty) || 0) * (Number(i.unitPrice) || 0), 0).toFixed(2)
)

onMounted(async () => {
  load()
  try { suppliers.value = (await supplierApi.all()) || [] } catch (e) { suppliers.value = [] }
  try { goods.value = (await goodsApi.list({ pageNum: 1, pageSize: 200 })).list || [] } catch (e) { goods.value = [] }
  try { inTypes.value = (await dictApi.items('inbound_type')) || [] } catch (e) { inTypes.value = [] }
})

function typeText(v) {
  const t = inTypes.value.find((x) => x.itemValue === v)
  return t ? t.itemText : v || '-'
}
function statusText(s) {
  return ORDER_STATUS_TEXT[s] || s
}
function statusClass(s) {
  return s === 2 ? 'wms-tag-ok' : s === 3 ? 'wms-tag-off' : ''
}

function openAdd() {
  form.supplierId = 0
  form.inType = '1'
  form.remark = ''
  form.items = [{ goodsId: 0, inQty: 1, unitPrice: 0 }]
  formVisible.value = true
}

function addItem() {
  form.items.push({ goodsId: 0, inQty: 1, unitPrice: 0 })
}

async function save() {
  const valid = form.items.filter((i) => i.goodsId > 0 && i.inQty > 0)
  if (valid.length === 0) return toast('至少添加一条有效明细')
  saving.value = true
  try {
    await inboundApi.add({
      supplierId: form.supplierId,
      inType: form.inType,
      remark: form.remark,
      totalQty: totalQty.value,
      totalAmt: totalAmt.value,
      createBy: (getUser() || {}).username,
      items: valid
    })
    toast('入库单已创建（待审核）', 'success')
    formVisible.value = false
    load()
  } catch (e) {
    // ignore
  } finally {
    saving.value = false
  }
}

async function openDetail(row) {
  Object.assign(detail, { orderNo: row.orderNo, status: row.status, items: [] })
  detailVisible.value = true
  try {
    const data = await inboundApi.get(row.id)
    Object.assign(detail, data)
  } catch (e) {
    // 后端未实现 detail 时只显示表头
  }
}

async function audit(row) {
  if (!confirm(`确认审核入库单 ${row.orderNo}？审核后将写入库存。`)) return
  try {
    await inboundApi.audit(row.id)
    toast('审核成功，库存已更新', 'success')
    load()
  } catch (e) {
    // ignore
  }
}

async function remove(row) {
  if (!confirm(`确认删除入库单 ${row.orderNo}？`)) return
  try {
    await inboundApi.remove(row.id)
    toast('已删除', 'success')
    load()
  } catch (e) {
    // ignore
  }
}
</script>