<template>
  <div class="register-page">
    <div class="register-card">
      <div class="register-logo">📝</div>
      <h2>创建账号</h2>
      <p class="subtitle">加入 RentGuard，管理你的租房信息</p>
      <el-form :model="form" :rules="rules" ref="formRef" size="large" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="4-20位字母或数字" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="6-20位密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="选填，默认为用户名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="选填" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="选填" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%" @click="handleRegister">注 册</el-button>
        </el-form-item>
      </el-form>
      <div class="footer-link">已有账号？<router-link to="/login">去登录</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import authApi from '@/api/auth'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '', confirmPassword: '', nickname: '', phone: '', email: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }, { min: 4, max: 20, message: '4-20位', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, max: 20, message: '6-20位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, {
    validator: (rule, value, callback) => { if (value !== form.password) callback(new Error('两次密码不一致')); else callback(); }, trigger: 'blur'
  }]
}

// 处理注册请求
async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await authApi.register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) { } finally { loading.value = false }
}
</script>

<style lang="stylus" scoped>

.register-page
  min-height 100vh
  flex-center()
  gradient-bg()
  padding 2.5rem 0  // 40px

// 注册卡片
.register-card
  width 480px
  background $bg-white
  border-radius $radius-lg    // 0.75rem
  padding 2.75rem 2.5rem      // 44px 40px
  box-shadow $shadow-heavy
  animation fadeInUp 0.5s ease

// 图标
.register-logo
  text-align center
  font-size 2.75rem          // 44px
  margin-bottom $spacing-sm  // 0.5rem

// 标题
.register-card h2
  text-align center
  font-size 1.375rem         // 22px
  color $text-primary
  margin-bottom 0.25rem
  font-weight 700

// 副标题
.subtitle
  text-align center
  font-size $font-size-sm    // 0.8125rem
  color $text-secondary
  margin-bottom 2rem         // 32px

// 页脚链接
.footer-link
  text-align center
  font-size $font-size-sm
  color $text-secondary
  margin-top $spacing-sm

  a
    color $primary
    font-weight 500

// 入场动画
@keyframes fadeInUp
  from
    opacity 0
    transform translateY(1.25rem)
  to
    opacity 1
    transform translateY(0)
</style>
