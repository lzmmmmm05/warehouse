<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>商品信息</h2>
        <div class="wms-toolbar-actions">
          <input v-model.trim="keyword" class="wms-input" placeholder="搜索编号/名称" @keyup.enter="search" />
          <button class="wms-btn wms-btn-plain" @click="search">查询</button>
          <button v-if="hasPerm('goods:add')" class="wms-btn wms-btn-primary" @click="openAdd">+ 新增商品</button>
        </div>
      </div>

      <table class="wms-table">
        <thead>
          <tr>
            <th>编号</th><th>名称</th><th>分类</th><th>规格</th><th>单位</th>
            <th>单价</th><th>安全库存</th><th>状态</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.goodsNo }}</td>
            <td>
              <img v-if="row.imageUrl" :src="assetUrl(row.imageUrl)" class="wms-thumb" alt="" />
              {{ row.goodsName }}
            </td>
            <td>{{ categoryName(row.categoryId) }}</td>
            <td>{{ row.spec || '-' }}</td>
            <td>{{ unitText(row.unit) }}</td>
            <td>{{ row.unitPrice }}</td>
            <td>{{ row.safetyQty }}</td>
            <td>
              <span class="wms-tag" :class="row.status === 1 ? 'wms-tag-ok' : 'wms-tag-off'">
                {{ row.status === 1 ? '启用' : '停用' }}
              </span>
            </td>
            <td class="wms-ops">
              <button v-if="hasPerm('goods:edit')" class="wms-btn wms-btn-link" @click="openEdit(row)">修改</button>
              <button v-if="hasPerm('goods:delete')" class="wms-btn wms-btn-link" @click="remove(row)">删除</button>
            </td>
          </tr>
          <tr v-if="list.length === 0"><td colspan="9" class="wms-empty">暂无数据</td></tr>
        </tbody>
      </table>

      <WmsPager :total="total" :page-num="query.pageNum" :page-size="query.pageSize" @change="onPage" />
    </div>

    <WmsDialog v-model="formVisible" :title="form.id ? '修改商品' : '新增商品'" width="600px" :loading="saving" @confirm="save">
      <div class="wms-form-grid">
        <label class="wms-field"><span>商品编号 *</span><input v-model.trim="form.goodsNo" :disabled="!!form.id" placeholder="SPU-1001" /></label>
        <label class="wms-field"><span>商品名称 *</span><input v-model.trim="form.goodsName" /></label>
        <label class="wms-field"><span>分类</span>
          <select v-model.number="form.categoryId" class="wms-select wms-block">
            <option :value="0">请选择</option>
            <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.categoryName }}</option>
          </select>
        </label>
        <label class="wms-field"><span>单位</span>
          <select v-model="form.unit" class="wms-select wms-block">
            <option v-for="u in units" :key="u.itemValue" :value="u.itemValue">{{ u.itemText }}</option>
          </select>
        </label>
        <label class="wms-field"><span>规格</span><input v-model.trim="form.spec" /></label>
        <label class="wms-field"><span>单价</span><input v-model="form.unitPrice" type="number" step="0.01" /></label>
        <label class="wms-field"><span>安全库存</span><input v-model="form.safetyQty" type="number" step="0.01" /></label>
        <label class="wms-field"><span>供应商</span>
          <select v-model.number="form.supplierId" class="wms-select wms-block">
            <option :value="0">请选择</option>
            <option v-for="s in suppliers" :key="s.id" :value="s.id">{{ s.supplierName }}</option>
          </select>
        </label>
      </div>

      <label class="wms-field"><span>商品图片</span>
        <input type="file" accept="image/*" @change="upload" />
        <small v-if="form.imageUrl" class="wms-muted">{{ form.imageUrl }}</small>
      </label>

      <label class="wms-field"><span>备注</span><input v-model.trim="form.remark" /></label>
    </WmsDialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import goodsApi from '@/api/goods'
import categoryApi from '@/api/category'
import supplierApi from '@/api/supplier'
import dictApi from '@/api/dict'
import { hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'
import { assetUrl } from '@/utils/env'
import WmsPager from '@/components/WmsPager.vue'
import WmsDialog from '@/components/WmsDialog.vue'
import useCrud from '@/composables/useCrud'

const { list, total, query, load, search, onPage } = useCrud(goodsApi)
const keyword = query.keyword

const categories = ref([])
const suppliers = ref([])
const units = ref([])
const saving = ref(false)
const formVisible = ref(false)
const form = reactive({
  id: null, goodsNo: '', goodsName: '', categoryId: 0, spec: '', unit: '1',
  unitPrice: 0, safetyQty: 0, supplierId: 0, imageUrl: '', remark: '', status: 1
})

onMounted(async () => {
  load()
  try { categories.value = (await categoryApi.list({ pageNum: 1, pageSize: 200 })).list || [] } catch (e) { /* 后端未实现 */ }
  try { suppliers.value = (await supplierApi.all()) || [] } catch (e) { /* 后端未实现 */ }
  try { units.value = (await dictApi.items('goods_unit')) || [] } catch (e) { units.value = [] }
})

function categoryName(id) {
  const c = categories.value.find((x) => x.id === id)
  return c ? c.categoryName : id || '-'
}
function unitText(v) {
  const u = units.value.find((x) => x.itemValue === v)
  return u ? u.itemText : v || '-'
}

function openAdd() {
  Object.assign(form, {
    id: null, goodsNo: '', goodsName: '', categoryId: 0, spec: '', unit: '1',
    unitPrice: 0, safetyQty: 0, supplierId: 0, imageUrl: '', remark: '', status: 1
  })
  formVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row })
  formVisible.value = true
}

async function upload(e) {
  const file = e.target.files && e.target.files[0]
  if (!file) return
  const fd = new FormData()
  fd.append('file', file)
  try {
    const url = await goodsApi.upload(fd)
    form.imageUrl = typeof url === 'string' ? url : (url && url.url) || ''
    toast('图片已上传', 'success')
  } catch (err) {
    // 拦截器已提示
  }
}

async function save() {
  if (!form.goodsNo || !form.goodsName) return toast('编号和名称必填')
  saving.value = true
  try {
    if (form.id) {
      await goodsApi.update({ ...form })
    } else {
      await goodsApi.add({ ...form })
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
  if (!confirm(`确认删除商品「${row.goodsName}」？`)) return
  try {
    await goodsApi.remove(row.id)
    toast('已删除', 'success')
    load()
  } catch (e) {
    // ignore
  }
}
</script>