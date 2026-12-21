<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>数据字典</h2>
        <div class="wms-toolbar-actions">
          <input v-model.trim="newType" class="wms-input" placeholder="新增字典编码，如 goods_unit" />
          <button v-if="hasPerm('dict:add')" class="wms-btn wms-btn-primary" @click="addType">+ 新增类型</button>
        </div>
      </div>

      <div class="wms-split">
        <div class="wms-split-left">
          <div
            v-for="t in types"
            :key="t.dictCode"
            class="wms-side-item"
            :class="{ active: activeType === t.dictCode }"
            @click="selectType(t.dictCode)"
          >
            {{ t.dictCode }}
            <small>{{ t.dictName }}</small>
          </div>
        </div>

        <div class="wms-split-right">
          <div class="wms-toolbar">
            <h3>{{ activeType || '请选择字典类型' }}</h3>
            <div class="wms-toolbar-actions">
              <button v-if="hasPerm('dict:add')" class="wms-btn wms-btn-primary" @click="openAdd">+ 新增字典项</button>
            </div>
          </div>

          <table class="wms-table">
            <thead><tr><th>显示文本</th><th>存储值</th><th>排序</th><th>状态</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="row in items" :key="row.id">
                <td>{{ row.itemText }}</td>
                <td><code>{{ row.itemValue }}</code></td>
                <td>{{ row.sort }}</td>
                <td>
                  <span class="wms-tag" :class="row.status === 1 ? 'wms-tag-ok' : 'wms-tag-off'">
                    {{ row.status === 1 ? '启用' : '停用' }}
                  </span>
                </td>
                <td class="wms-ops">
                  <button v-if="hasPerm('dict:edit')" class="wms-btn wms-btn-link" @click="openEdit(row)">修改</button>
                  <button v-if="hasPerm('dict:delete')" class="wms-btn wms-btn-link" @click="remove(row)">删除</button>
                </td>
              </tr>
              <tr v-if="items.length === 0"><td colspan="5" class="wms-empty">暂无字典项</td></tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <WmsDialog v-model="formVisible" :title="form.id ? '修改字典项' : '新增字典项'" :loading="saving" @confirm="save">
      <label class="wms-field"><span>所属字典</span><input :value="activeType" disabled /></label>
      <label class="wms-field"><span>显示文本 *</span><input v-model.trim="form.itemText" placeholder="件" /></label>
      <label class="wms-field"><span>存储值 *</span><input v-model.trim="form.itemValue" placeholder="1" /></label>
      <label class="wms-field"><span>排序</span><input v-model.number="form.sort" type="number" step="10" /></label>
      <label class="wms-field"><span>状态</span>
        <select v-model.number="form.status" class="wms-select wms-block">
          <option :value="1">启用</option><option :value="0">停用</option>
        </select>
      </label>
    </WmsDialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import dictApi from '@/api/dict'
import { hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'
import WmsDialog from '@/components/WmsDialog.vue'

const types = ref([])
const items = ref([])
const activeType = ref('')
const newType = ref('')
const saving = ref(false)
const formVisible = ref(false)
const form = reactive({ id: null, itemText: '', itemValue: '', sort: 10, status: 1 })

const PRESET = [
  { dictCode: 'goods_unit', dictName: '计量单位' },
  { dictCode: 'supplier_type', dictName: '供应商类型' },
  { dictCode: 'inbound_type', dictName: '入库类型' },
  { dictCode: 'outbound_type', dictName: '出库类型' },
  { dictCode: 'stock_status', dictName: '库存状态' },
  { dictCode: 'stock_change_type', dictName: '库存变动类型' }
]

async function loadTypes() {
  try {
    const list = await dictApi.types()
    types.value = Array.isArray(list) && list.length ? list : PRESET
  } catch (e) {
    types.value = PRESET // /api/dict/types 未实现时用内置列表兜底
  }
  if (!activeType.value && types.value.length) {
    selectType(types.value[0].dictCode)
  }
}

async function selectType(code) {
  activeType.value = code
  try {
    items.value = (await dictApi.items(code)) || []
  } catch (e) {
    items.value = []
  }
}

onMounted(loadTypes)

function openAdd() {
  Object.assign(form, { id: null, itemText: '', itemValue: '', sort: 10, status: 1 })
  formVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row })
  formVisible.value = true
}

async function save() {
  if (!form.itemText || !form.itemValue) return toast('显示文本和存储值必填')
  saving.value = true
  try {
    await dictApi.addItem({ dictCode: activeType.value, ...form })
    toast('保存成功', 'success')
    formVisible.value = false
    selectType(activeType.value)
  } catch (e) {
    // ignore
  } finally {
    saving.value = false
  }
}

async function addType() {
  if (!newType.value) return toast('请输入字典编码')
  try {
    await dictApi.addType({ dictCode: newType.value })
    toast('已新增类型', 'success')
    newType.value = ''
    loadTypes()
  } catch (e) {
    // ignore
  }
}

async function remove(row) {
  if (!confirm('确认删除该字典项？')) return
  try {
    await dictApi.removeItem(row.id)
    toast('已删除', 'success')
    selectType(activeType.value)
  } catch (e) {
    // ignore
  }
}
</script>