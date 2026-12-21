<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>商品分类</h2>
        <div class="wms-toolbar-actions">
          <button v-if="hasPerm('category:add')" class="wms-btn wms-btn-primary" @click="openAdd(0)">+ 新增分类</button>
        </div>
      </div>

      <table class="wms-table">
        <thead><tr><th>分类名称</th><th>编码</th><th>排序</th><th>状态</th><th>备注</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="row in flat" :key="row.id">
            <td :style="{ paddingLeft: 12 + row.depth * 18 + 'px' }">{{ row.categoryName }}</td>
            <td><code>{{ row.categoryCode }}</code></td>
            <td>{{ row.sort }}</td>
            <td>
              <span class="wms-tag" :class="row.status === 1 ? 'wms-tag-ok' : 'wms-tag-off'">
                {{ row.status === 1 ? '启用' : '停用' }}
              </span>
            </td>
            <td>{{ row.remark || '-' }}</td>
            <td class="wms-ops">
              <button v-if="hasPerm('category:add')" class="wms-btn wms-btn-link" @click="openAdd(row.id)">加子类</button>
              <button v-if="hasPerm('category:edit')" class="wms-btn wms-btn-link" @click="openEdit(row)">修改</button>
              <button v-if="hasPerm('category:delete')" class="wms-btn wms-btn-link" @click="remove(row)">删除</button>
            </td>
          </tr>
          <tr v-if="flat.length === 0"><td colspan="6" class="wms-empty">暂无分类</td></tr>
        </tbody>
      </table>
    </div>

    <WmsDialog v-model="formVisible" :title="form.id ? '修改分类' : '新增分类'" :loading="saving" @confirm="save">
      <label class="wms-field"><span>上级分类</span>
        <select v-model.number="form.parentId" class="wms-select wms-block">
          <option :value="0">（顶级分类）</option>
          <option v-for="c in parentOptions" :key="c.id" :value="c.id">{{ '　'.repeat(c.depth) }}{{ c.categoryName }}</option>
        </select>
      </label>
      <label class="wms-field"><span>分类编码 *</span><input v-model.trim="form.categoryCode" placeholder="SP-001" /></label>
      <label class="wms-field"><span>分类名称 *</span><input v-model.trim="form.categoryName" /></label>
      <label class="wms-field"><span>排序</span><input v-model.number="form.sort" type="number" step="10" /></label>
      <label class="wms-field"><span>备注</span><input v-model.trim="form.remark" /></label>
    </WmsDialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import categoryApi from '@/api/category'
import { hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'
import { buildTree, flattenTree } from '@/utils/tree'
import WmsDialog from '@/components/WmsDialog.vue'

const rows = ref([])
const saving = ref(false)
const formVisible = ref(false)
const form = reactive({ id: null, parentId: 0, categoryCode: '', categoryName: '', sort: 10, remark: '' })

const flat = computed(() => flattenTree(buildTree(rows.value)))
const parentOptions = computed(() => flat.value)

async function load() {
  try {
    const page = await categoryApi.list({ pageNum: 1, pageSize: 200 })
    rows.value = page.list || []
  } catch (e) {
    rows.value = []
  }
}

onMounted(load)

function openAdd(parentId) {
  Object.assign(form, { id: null, parentId, categoryCode: '', categoryName: '', sort: 10, remark: '' })
  formVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row })
  formVisible.value = true
}

async function save() {
  if (!form.categoryCode || !form.categoryName) return toast('编码和名称必填')
  saving.value = true
  try {
    if (form.id) {
      await categoryApi.update({ ...form })
    } else {
      await categoryApi.add({ ...form })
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
  if (!confirm(`确认删除分类「${row.categoryName}」？`)) return
  try {
    await categoryApi.remove(row.id)
    toast('已删除', 'success')
    load()
  } catch (e) {
    // ignore
  }
}
</script>