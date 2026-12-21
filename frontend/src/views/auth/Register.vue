<template>
  <div class="wms-login-page">
    <div class="wms-login-card">
      <div class="wms-login-head">
        <h1>注册账号</h1>
        <p>默认角色：仓库管理员（keeper）</p>
      </div>

      <form @submit.prevent="submit">
        <label class="wms-field">
          <span>用户名</span>
          <input v-model.trim="form.username" placeholder="字母/数字/下划线，3-20 位" />
        </label>
        <label class="wms-field">
          <span>密码</span>
          <input v-model="form.password" type="password" placeholder="至少 6 位" />
        </label>
        <label class="wms-field">
          <span>真实姓名</span>
          <input v-model.trim="form.realName" placeholder="选填" />
        </label>
        <label class="wms-field">
          <span>手机号</span>
          <input v-model.trim="form.phone" placeholder="选填" />
        </label>

        <p v-if="error" class="wms-form-error">{{ error }}</p>
        <p v-if="okMsg" class="wms-form-ok">{{ okMsg }}</p>

        <button class="wms-btn wms-btn-primary wms-btn-block" :disabled="loading">
          {{ loading ? '提交中…' : '注 册' }}
        </button>
      </form>

      <div class="wms-login-foot">
        <router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import authApi from '@/api/auth'

const router = useRouter()
const loading = ref(false)
const error = ref('')
const okMsg = ref('')
const form = reactive({ username: '', password: '', realName: '', phone: '' })

async function submit() {
  error.value = ''
  okMsg.value = ''
  if (form.username.length < 3) {
    error.value = '用户名至少 3 位'
    return
  }
  if (form.password.length < 6) {
    error.value = '密码至少 6 位'
    return
  }
  loading.value = true
  try {
    await authApi.register({ ...form })
    okMsg.value = '注册成功，2 秒后跳转登录页…'
    setTimeout(() => router.push('/login'), 2000)
  } catch (e) {
    error.value = e.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>