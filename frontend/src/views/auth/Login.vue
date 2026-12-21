<template>
  <div class="wms-login-page">
    <div class="wms-login-card">
      <div class="wms-login-head">
        <h1>仓库管理系统</h1>
        <p>Warehouse Management System</p>
      </div>

      <form @submit.prevent="submit">
        <label class="wms-field">
          <span>用户名</span>
          <input v-model.trim="form.username" autocomplete="username" placeholder="admin" />
        </label>
        <label class="wms-field">
          <span>密码</span>
          <input v-model="form.password" type="password" autocomplete="current-password" placeholder="123456" />
        </label>

        <p v-if="error" class="wms-form-error">{{ error }}</p>

        <button class="wms-btn wms-btn-primary wms-btn-block" :disabled="loading">
          {{ loading ? '登录中…' : '登 录' }}
        </button>
      </form>

      <div class="wms-login-foot">
        <router-link to="/register">注册新账号</router-link>
        <span>测试账号：admin / keeper / buyer / seller，密码 123456</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import authApi from '@/api/auth'
import { setUser } from '@/utils/auth'

const router = useRouter()
const loading = ref(false)
const error = ref('')
const form = reactive({ username: 'admin', password: '123456' })

async function submit() {
  error.value = ''
  if (!form.username || !form.password) {
    error.value = '请输入用户名和密码'
    return
  }
  loading.value = true
  try {
    const data = await authApi.login({ username: form.username, password: form.password })
    setUser(data)
    router.push('/')
  } catch (e) {
    error.value = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>