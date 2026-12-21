<template>
  <div class="wms-page">
    <div class="wms-card">
      <h2>个人中心</h2>
      <p class="wms-muted">账号：{{ info.username }} ／ 角色：{{ roleText }}</p>

      <h3 style="margin-top: 16px">基本资料</h3>
      <div class="wms-form-grid">
        <label class="wms-field"><span>姓名</span><input v-model.trim="form.realName" /></label>
        <label class="wms-field"><span>手机号</span><input v-model.trim="form.phone" /></label>
      </div>
      <button class="wms-btn wms-btn-primary" :disabled="savingInfo" @click="saveInfo">
        {{ savingInfo ? '保存中…' : '保存资料' }}
      </button>
    </div>

    <div class="wms-card">
      <h3>修改密码</h3>
      <div class="wms-form-grid">
        <label class="wms-field"><span>原密码 *</span><input v-model="pwd.oldPassword" type="password" /></label>
        <label class="wms-field"><span>新密码 *</span><input v-model="pwd.newPassword" type="password" placeholder="至少 6 位" /></label>
        <label class="wms-field"><span>确认新密码 *</span><input v-model="pwd.confirm" type="password" /></label>
      </div>
      <button class="wms-btn wms-btn-primary" :disabled="savingPwd" @click="savePwd">
        {{ savingPwd ? '提交中…' : '修改密码' }}
      </button>
      <p class="wms-muted">修改成功后需要重新登录。</p>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import profileApi from '@/api/profile'
import { getUser, setUser, clearUser } from '@/utils/auth'
import { ROLE_TEXT } from '@/utils/const'
import { toast } from '@/utils/toast'

const router = useRouter()
const info = reactive({ username: '', realName: '', phone: '', roleCodes: [], perms: [] })
const form = reactive({ realName: '', phone: '' })
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const savingInfo = ref(false)
const savingPwd = ref(false)

const roleText = computed(() => (info.roleCodes || []).map((c) => ROLE_TEXT[c] || c).join(' / '))

onMounted(async () => {
  try {
    Object.assign(info, await profileApi.info())
    form.realName = info.realName
    form.phone = info.phone
  } catch (e) {
    // 拦截器已提示
  }
})

async function saveInfo() {
  savingInfo.value = true
  try {
    await profileApi.update({ realName: form.realName, phone: form.phone })
    toast('资料已更新', 'success')
    // 同步本地快照，顶栏名字立即变
    const u = getUser() || {}
    setUser({ ...u, realName: form.realName, phone: form.phone })
    info.realName = form.realName
    info.phone = form.phone
  } catch (e) {
    // ignore
  } finally {
    savingInfo.value = false
  }
}

async function savePwd() {
  if (!pwd.oldPassword) return toast('请输入原密码')
  if (!pwd.newPassword || pwd.newPassword.length < 6) return toast('新密码至少 6 位')
  if (pwd.newPassword !== pwd.confirm) return toast('两次输入的新密码不一致')
  savingPwd.value = true
  try {
    await profileApi.password({ oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
    toast('密码已修改，请重新登录', 'success')
    clearUser()
    setTimeout(() => router.push('/login'), 1200)
  } catch (e) {
    // ignore
  } finally {
    savingPwd.value = false
  }
}
</script>