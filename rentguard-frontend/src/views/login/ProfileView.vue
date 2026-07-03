<template>
  <div class="profile-page">
    <el-card shadow="never" class="info-card">
      <template #header><span style="font-weight:600">个人信息</span></template>
      <el-form :model="user" label-width="80px" size="large">
        <el-form-item label="用户名"><el-input v-model="user.username" disabled /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="user.nickname" disabled /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="user.phone" disabled /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="user.email" disabled /></el-form-item>
        <el-form-item label="注册时间"><span>{{ formatDateTime(user.createTime) }}</span></el-form-item>
        <el-form-item label="最后登录"><span>{{ formatDateTime(user.lastLoginTime) }}</span></el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top:16px">
      <template #header><span style="font-weight:600">修改密码</span></template>
      <el-form :model="pwdForm" :rules="pwdRules" ref="pwdRef" label-width="100px" size="large">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmNewPassword">
          <el-input v-model="pwdForm.confirmNewPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleChangePwd">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import authApi from '@/api/auth'
import { formatDateTime } from '@/utils/format'

const router = useRouter()
const userStore = useUserStore()
const user = reactive({ username: '', nickname: '', phone: '', email: '', createTime: '', lastLoginTime: '' })
const pwdRef = ref(null)
const saving = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmNewPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, max: 20, message: '6-20位', trigger: 'blur' }],
  confirmNewPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }, {
    validator: (r, v, cb) => { if (v !== pwdForm.newPassword) cb(new Error('两次密码不一致')); else cb() }, trigger: 'blur'
  }]
}

onMounted(async () => {
  try {
    const res = await authApi.getCurrentUser()
    Object.assign(user, res.data)
  } catch (e) { }
})

async function handleChangePwd() {
  const valid = await pwdRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await authApi.changePassword(pwdForm)
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    router.push('/login')
  } catch (e) { } finally { saving.value = false }
}
</script>

<style scoped>
.profile-page {
  max-width: 600px;
  margin: 0 auto;
}

.info-card :deep(.el-form-item) {
  margin-bottom: 16px;
}
</style>
