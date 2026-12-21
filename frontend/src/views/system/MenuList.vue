<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>菜单管理</h2>
        <div class="wms-toolbar-actions">
          <button v-if="hasPerm('menu:add')" class="wms-btn wms-btn-primary" @click="openAdd(0)">+ 新增目录</button>
        </div>
      </div>

      <p class="wms-hint">M=目录（侧边栏分组）　C=菜单（对应前端路由 path）　F=按钮（承载权限码 perms，如 <code>goods:add</code>）</p>

      <table class="wms-table">
        <thead>
          <tr><th>名称</th><th>类型</th><th>路由 / 权限码</th><th>排序</th><th>显示</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="row in flat" :key="row.id">
            <td :style="{ paddingLeft: 12 + row.depth * 18 + 'px' }">
              {{ row.menuName }}
            </td>
            <td>
              <span class="wms-tag" :class="typeClass(row.menuType)">{{ typeText(row.menuType) }}</span>
            </td>
            <td>
              <code v-if="row.menuType === 'F'">{{ row.perms }}</code>
              <code v-else-if="row.path">{{ row.path }}</code>
              <span v-else>-</span>
            </td>
            <td>{{ row.sort }}</td>
            <td>{{ row.visible === 1 ? '显示' : '隐藏' }}</td>
            <td class="wms-ops">
              <button v-if="hasPerm('menu:add')" class="wms-btn wms-btn-link" @click="openAdd(row.id)">加子项</button>
              <button v-if="hasPerm('menu:edit')" class="wms-btn wms-btn-link" @click="openEdit(row)">修改</button>
              <button v-if="hasPerm('menu:delete')" class="wms-btn wms-btn-link" @click="remove(row)">删除</button>
            </td>
          </tr>
          <tr v-if="flat.length === 0"><td colspan="6" class="wms-empty">暂无菜单</td></tr>
        </tbody>
      </table>
    </div>

    <WmsDialog v-model="formVisible" :title="form.id ? '修改菜单' : '新增菜单'" width="560px" :loading="saving" @confirm="save">
      <label class="wms-field"><span>上级</span>
        <select v-model.number="form.parentId" class="wms-select wms-block">
          <option :value="0">（顶级目录）</option>
          <option v-for="m in parentOptions" :key="m.id" :value="m.id">
            {{ '　'.repeat(m.depth) }}{{ m.menuName }}
          </option>
        </select>
      </label>
      <label class="wms-field"><span>名称 *</span><input v-model.trim="form.menuName" /></label>
      <label class="wms-field"><span>类型 *</span>
        <select v-model="form.menuType" class="wms-select wms-block">
          <option value="M">M 目录</option><option value="C">C 菜单</option><option value="F">F 按钮</option>
        </select>
      </label>
      <label v-if="form.menuType !== 'F'" class="wms-field"><span>前端路由</span>
        <input v-model.trim="form.path" placeholder="/goods 或 #（目录）" />
      </label>
      <label v-if="form.menuType === 'F'" class="wms-field"><span>权限码 *</span>
        <input v-model.trim="form.perms" placeholder="goods:add" />
      </label>
      <label class="wms-field"><span>排序</span><input v-model.number="form.sort" type="number" step="10" /></label>
      <label class="wms-field"><span>显示</span>
        <select v-model.number="form.visible" class="wms-select wms-block">
          <option :value="1">显示</option><option :value="0">隐藏</option>
        </select>
      </label>
    </WmsDialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import menuApi from '@/api/menu'
import { hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'
import { buildTree, flattenTree } from '@/utils/tree'
import WmsDialog from '@/components/WmsDialog.vue'

const menus = ref([])
const saving = ref(false)
const formVisible = ref(false)
const form = reactive({
  id: null, parentId: 0, menuName: '', menuType: 'C', path: '', perms: '', icon: '', sort: 10, visible: 1
})

const flat = computed(() => flattenTree(buildTree(menus.value)))
const parentOptions = computed(() => flat.value.filter((m) => m.menuType !== 'F'))

async function load() {
  try {
    menus.value = (await menuApi.list()) || []
  } catch (e) {
    menus.value = []
  }
}

onMounted(load)

function typeText(t) {
  return t === 'M' ? '目录' : t === 'C' ? '菜单' : '按钮'
}
function typeClass(t) {
  return t === 'M' ? 'wms-tag-off' : t === 'C' ? 'wms-tag-ok' : ''
}

function openAdd(parentId) {
  Object.assign(form, {
    id: null, parentId, menuName: '', menuType: parentId === 0 ? 'M' : 'C',
    path: '', perms: '', icon: '', sort: 10, visible: 1
  })
  formVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row })
  formVisible.value = true
}

async function save() {
  if (!form.menuName) return toast('名称必填')
  if (form.menuType === 'F' && !form.perms) return toast('按钮必须填权限码')
  saving.value = true
  try {
    if (form.id) {
      await menuApi.update({ ...form })
      toast('修改成功', 'success')
    } else {
      await menuApi.add({ ...form })
      toast('新增成功', 'success')
    }
    formVisible.value = false
    load()
  } catch (e) {
    // ignore
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  if (!confirm(`确认删除「${row.menuName}」及其子项？`)) return
  try {
    await menuApi.remove(row.id)
    toast('已删除', 'success')
    load()
  } catch (e) {
    // ignore
  }
}
</script>