<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>角色管理</h2>
        <div class="wms-toolbar-actions">
          <button v-if="hasPerm('role:add')" class="wms-btn wms-btn-primary" @click="openAdd">+ 新增角色</button>
        </div>
      </div>

      <table class="wms-table">
        <thead><tr><th>ID</th><th>角色名称</th><th>角色编码</th><th>备注</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="row in roles" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.roleName }}</td>
            <td><code>{{ row.roleCode }}</code></td>
            <td>{{ row.remark || '-' }}</td>
            <td class="wms-ops">
              <button v-if="hasPerm('role:auth')" class="wms-btn wms-btn-link" @click="openAuth(row)">分配权限</button>
              <button v-if="hasPerm('role:edit')" class="wms-btn wms-btn-link" @click="openEdit(row)">修改</button>
              <button v-if="hasPerm('role:delete')" class="wms-btn wms-btn-link" @click="remove(row)">删除</button>
            </td>
          </tr>
          <tr v-if="roles.length === 0"><td colspan="5" class="wms-empty">暂无角色</td></tr>
        </tbody>
      </table>
    </div>

    <WmsDialog v-model="formVisible" :title="form.id ? '修改角色' : '新增角色'" :loading="saving" @confirm="save">
      <label class="wms-field"><span>角色名称 *</span><input v-model.trim="form.roleName" /></label>
      <label class="wms-field"><span>角色编码 *</span>
        <input v-model.trim="form.roleCode" :disabled="!!form.id" placeholder="admin / keeper / buyer / seller" />
      </label>
      <label class="wms-field"><span>备注</span><input v-model.trim="form.remark" /></label>
    </WmsDialog>

    <WmsDialog v-model="authVisible" title="分配菜单权限" width="620px" :loading="saving" @confirm="doAuth">
      <p class="wms-muted">角色：{{ current.roleName }}（勾选目录/菜单/按钮，按钮即权限码）</p>
      <div class="wms-tree-box">
        <label v-for="node in flatMenus" :key="node.id" class="wms-check" :style="{ paddingLeft: node.depth * 18 + 'px' }">
          <input type="checkbox" :value="node.id" v-model="checkedMenuIds" />
          {{ node.menuName }}
          <code v-if="node.perms">{{ node.perms }}</code>
        </label>
      </div>
    </WmsDialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, computed } from 'vue'
import roleApi from '@/api/role'
import menuApi from '@/api/menu'
import { hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'
import { buildTree, flattenTree } from '@/utils/tree'
import WmsDialog from '@/components/WmsDialog.vue'

const roles = ref([])
const menus = ref([])
const saving = ref(false)
const formVisible = ref(false)
const authVisible = ref(false)
const current = reactive({ id: null, roleName: '' })
const checkedMenuIds = ref([])
const form = reactive({ id: null, roleName: '', roleCode: '', remark: '' })

const flatMenus = computed(() => flattenTree(buildTree(menus.value)))

async function load() {
  try {
    roles.value = (await roleApi.list({ pageNum: 1, pageSize: 100 })).list || []
  } catch (e) {
    roles.value = []
  }
}

async function loadMenus() {
  if (menus.value.length) return
  try {
    menus.value = (await menuApi.list()) || []
  } catch (e) {
    menus.value = []
  }
}

onMounted(async () => {
  await load()
  await loadMenus()
})

function openAdd() {
  Object.assign(form, { id: null, roleName: '', roleCode: '', remark: '' })
  formVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { id: row.id, roleName: row.roleName, roleCode: row.roleCode, remark: row.remark })
  formVisible.value = true
}

async function save() {
  if (!form.roleName || !form.roleCode) return toast('角色名称和编码必填')
  saving.value = true
  try {
    if (form.id) {
      await roleApi.update({ ...form })
      toast('修改成功', 'success')
    } else {
      await roleApi.add({ ...form })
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

function openAuth(row) {
  Object.assign(current, { id: row.id, roleName: row.roleName })
  checkedMenuIds.value = Array.isArray(row.menuIds) ? [...row.menuIds] : []
  authVisible.value = true
}

async function doAuth() {
  saving.value = true
  try {
    await roleApi.auth(current.id, checkedMenuIds.value)
    toast('权限已保存', 'success')
    authVisible.value = false
  } catch (e) {
    // ignore
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  if (!confirm(`确认删除角色 ${row.roleName}？`)) return
  try {
    await roleApi.remove(row.id)
    toast('已删除', 'success')
    load()
  } catch (e) {
    // ignore
  }
}
</script>