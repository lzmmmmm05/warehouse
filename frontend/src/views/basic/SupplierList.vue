<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>供应商管理</h2>
        <div class="wms-toolbar-actions">
          <input v-model.trim="keyword" class="wms-input" placeholder="搜索编码/名称" @keyup.enter="search" />
          <button class="wms-btn wms-btn-plain" @click="search">查询</button>
          <button v-if="hasPerm('supplier:add')" class="wms-btn wms-btn-primary" @click="openAdd">+ 新增供应商</button>
        </div>
      </div>

      <table class="wms-table">
        <thead>
          <tr><th>编码</th><th>名称</th><th>联系人</th><th>电话</th><th>类型</th><th>地址</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.supplierCode }}</td>
            <td>{{ row.supplierName }}</td>
            <td>{{ row.contactName || '-' }}</td>
            <td>{{ row.phone || '-' }}</td>
            <td>{{ typeText(row.supplierType) }}</td>
            <td>{{ row.address || '-' }}</td>
            <td>
              <span class="wms-tag" :class="row.status === 1 ? 'wms-tag-ok' : 'wms-tag-off'">
                {{ row.status === 1 ? '启用' : '停用' }}
              </span>
            </td>
            <td class="wms-ops">
              <button v-if="hasPerm('supplier:edit')" class="wms-btn wms-btn-link" @click="openEdit(row)">修改</button>
              <button v-if="hasPerm('supplier:delete')" class="wms-btn wms-btn-link" @click="remove(row)">删除</button>
            </td>
          </tr>
          <tr v-if="list.length === 0"><td colspan="8" class="wms-empty">暂无数据</td></tr>
        </tbody>
      </table>

      <WmsPager :total="total" :page-num="query.pageNum" :page-size="query.pageSize" @change="onPage" />
    </div>

    <WmsDialog v-model="formVisible" :title="form.id ? '修改供应商' : '新增供应商'" width="600px" :loading="saving" @confirm="save">
      <div class="wms-form-grid">
        <label class="wms-field"><span>供应商编码 *</span><input v-model.trim="form.supplierCode" :disabled="!!form.id" placeholder="GYS-001" /></label>
        <label class="wms-field"><span>供应商名称 *</span><input v-model.trim="form.supplierName" /></label>
        <label class="wms-field"><span>联系人</span><input v-model.trim="form.contactName" /></label>
        <label class="wms-field"><span>联系电话</span><input v-model.trim="form.phone" /></label>
        <label class="wms-field"><span>类型</span>
          <select v-model="form.supplierType" class="wms-select wms-block">
            <option v-for="t in types" :key="t.itemValue" :value="t.itemValue">{{ t.itemText }}</option>
          </select>
        </label>
        <label class="wms-field"><span>状态</span>
          <select v-model.number="form.status" class="wms-select wms-block">
            <option :value="1">启用</option><option :value="0">停用</option>
          </select>
        </label>
      </div>
      <label class="wms-field"><span>地址</span><input v-model.trim="form.address" /></label>
      <label class="wms-field"><span>备注</span><input v-model.trim="form.remark" /></label>
    </WmsDialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import supplierApi from '@/api/supplier'
import dictApi from '@/api/dict'
import { hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'
import WmsPager from '@/components/WmsPager.vue'
import WmsDialog from '@/components/WmsDialog.vue'
import useCrud from '@/composables/useCrud'

const { list, total, query, load, search, onPage } = useCrud(supplierApi)
const keyword = query.keyword
const types = ref([])
const saving = ref(false)
const formVisible = ref(false)
const form = reactive({
  id: null, supplierCode: '', supplierName: '', contactName: '', phone: '',
  address: '', supplierType: '1', status: 1, remark: ''
})

onMounted(async () => {
  load()
  try { types.value = (await dictApi.items('supplier_type')) || [] } catch (e) { types.value = [] }
})

function typeText(v) {
  const t = types.value.find((x) => x.itemValue === v)
  return t ? t.itemText : v || '-'
}

function openAdd() {
  Object.assign(form, {
    id: null, supplierCode: '', supplierName: '', contactName: '', phone: '',
    address: '', supplierType: '1', status: 1, remark: ''
  })
  formVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row })
  formVisible.value = true
}

async function save() {
  if (!form.supplierCode || !form.supplierName) return toast('编码和名称必填')
  saving.value = true
  try {
    if (form.id) {
      await supplierApi.update({ ...form })
    } else {
      await supplierApi.add({ ...form })
    }
    toast('保存成功', 'success')
    formVisible.value = false
    load()
  } catch (e) {
    // ignore
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  if (!confirm(`确认删除供应商「${row.supplierName}」？`)) return
  try {
    await supplierApi.remove(row.id)
    toast('已删除', 'success')
    load()
  } catch (e) {
    // ignore
  }
}
</script>