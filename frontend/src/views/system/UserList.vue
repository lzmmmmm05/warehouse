<template>
  <div class="wms-page">
    <div class="wms-card">
      <div class="wms-toolbar">
        <h2>用户管理</h2>
        <div class="wms-toolbar-actions">
          <input v-model.trim="keyword" class="wms-input" placeholder="搜索用户名/姓名" @keyup.enter="search" />
          <button class="wms-btn wms-btn-plain" @click="search">查询</button>
          <button v-if="hasPerm('user:add')" class="wms-btn wms-btn-primary" @click="openAdd">+ 新增用户</button>
        </div>
      </div>

      <table class="wms-table">
        <thead>
          <tr>
            <th>ID</th><th>用户名</th><th>姓名</th><th>手机号</th><th>状态</th><th>创建时间</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.username }}</td>
            <td>{{ row.realName || '-' }}</td>
            <td>{{ row.phone || '-' }}</td>
            <td>
              <span class="wms-tag" :class="row.status === 1 ? 'wms-tag-ok' : 'wms-tag-off'">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td>{{ row.createTime || '-' }}</td>
            <td class="wms-ops">
              <button v-if="hasPerm('user:edit')" class="wms-btn wms-btn-link" @click="openEdit(row)">修改</button>
              <button v-if="hasPerm('user:reset')" class="wms-btn wms-btn-link" @click="openReset(row)">重置密码</button>
              <button v-if="hasPerm('user:role')" class="wms-btn wms-btn-link" @click="openRole(row)">分配角色</button>
              <button v-if="hasPerm('user:delete')" class="wms-btn wms-btn-link" @click="remove(row)">删除</button>
            </td>
          </tr>
          <tr v-if="list.length === 0"><td colspan="7" class="wms-empty">暂无数据</td></tr>
        </tbody>
      </table>

      <WmsPager :total="total" :page-num="query.pageNum" :page-size="query.pageSize" @change="onPage" />
    </div>

    <!-- 新增 / 修改 -->
    <WmsDialog v-model="formVisible" :title="form.id ? '修改用户' : '新增用户'" :loading="saving" @confirm="save">
      <label class="wms-field"><span>用户名 *</span>
        <input v-model.trim="form.username" :disabled="!!form.id" placeholder="字母/数字/下划线" />
      </label>
      <label class="wms-field"><span>姓名</span><input v-model.trim="form.realName" /></label>
      <label class="wms-field"><span>手机号</span><input v-model.trim="form.phone" /></label>
      <label v-if="!form.id" class="wms-field"><span>初始密码 *</span><input v-model="form.password" type="password" placeholder="至少 6 位" /></label>
      <label class="wms-field"><span>状态</span>
        <select v-model.number="form.status" class="wms-select wms-block">
          <option :value="1">启用</option><option :value="0">禁用</option>
        </select>
      </label>
    </WmsDialog>

    <!-- 重置密码 -->
    <WmsDialog v-model="resetVisible" title="重置密码" :loading="saving" @confirm="doReset">
      <p class="wms-muted">用户：{{ current.username }}</p>
      <label class="wms-field"><span>新密码 *</span><input v-model="resetPassword" type="password" placeholder="至少 6 位" /></label>
    </WmsDialog>

    <!-- 分配角色 -->
    <WmsDialog v-model="roleVisible" title="分配角色" :loading="saving" @confirm="doAssignRole">
      <p class="wms-muted">用户：{{ current.username }}</p>
      <label v-for="r in roles" :key="r.id" class="wms-check">
        <input type="checkbox" :value="r.id" v-model="checkedRoleIds" /> {{ r.roleName }}（{{ r.roleCode }}）
      </label>
    </WmsDialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import userApi from '@/api/user'
import roleApi from '@/api/role'
import { hasPerm } from '@/utils/auth'
import { toast } from '@/utils/toast'
import WmsPager from '@/components/WmsPager.vue'
import WmsDialog from '@/components/WmsDialog.vue'
import useCrud from '@/composables/useCrud'

const { list, total, query, load, search, onPage } = useCrud(userApi)
const keyword = query.keyword
const current = reactive({ id: null, username: '' })

const formVisible = ref(false)
const saving = ref(false)
const form = reactive({ id: null, username: '', realName: '', phone: '', password: '', status: 1 })

const resetVisible = ref(false)
const resetPassword = ref('')
const roleVisible = ref(false)
const roles = ref([])
const checkedRoleIds = ref([])

onMounted(load)

function openAdd() {
  Object.assign(form, { id: null, username: '', realName: '', phone: '', password: '', status: 1 })
  formVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { id: row.id, username: row.username, realName: row.realName, phone: row.phone, password: '', status: row.status })
  formVisible.value = true
}

async function save() {
  if (!form.id && (!form.username || !form.password)) return toast('用户名和初始密码必填')
  saving.value = true
  try {
    if (form.id) {
      await userApi.update({ id: form.id, realName: form.realName, phone: form.phone, status: form.status })
      toast('修改成功', 'success')
    } else {
      await userApi.add({ ...form })
      toast('新增成功', 'success')
    }
    formVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

function openReset(row) {
  Object.assign(current, { id: row.id, username: row.username })
  resetPassword.value = ''
  resetVisible.value = true
}

async function doReset() {
  if (!resetPassword.value || resetPassword.value.length < 6) return toast('新密码至少 6 位')
  saving.value = true
  try {
    await userApi.resetPwd(current.id, resetPassword.value)
    toast('密码已重置', 'success')
    resetVisible.value = false
  } catch (e) {
    // ignore
  } finally {
    saving.value = false
  }
}

async function openRole(row) {
  Object.assign(current, { id: row.id, username: row.username })
  if (roles.value.length === 0) {
    try {
      roles.value = (await roleApi.all()) || []
    } catch (e) {
      roles.value = []
    }
  }
  checkedRoleIds.value = Array.isArray(row.roleIds) ? [...row.roleIds] : []
  roleVisible.value = true
}

async function doAssignRole() {
  saving.value = true
  try {
    await userApi.assignRole(current.id, checkedRoleIds.value)
    toast('角色已更新', 'success')
    roleVisible.value = false
    load()
  } catch (e) {
    // ignore
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  if (!confirm(`确认删除用户 ${row.username}？`)) return
  try {
    await userApi.remove(row.id)
    toast('已删除', 'success')
    load()
  } catch (e) {
    // ignore
  }
}
</script>