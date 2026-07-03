<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-logo">🏠</div>
      <h2>RentGuard</h2>
      <p class="subtitle">租房信息与避坑管理平台</p>
      <el-form :model="form" :rules="rules" ref="formRef" size="large">
        <!-- 用户名 -->
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <!-- 密码 -->
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password
            @keyup.enter="handleLogin" />
        </el-form-item>
        <!-- 登录按钮 -->
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%" @click="handleLogin">登 录</el-button>
        </el-form-item>
      </el-form>
      <div class="footer-link">还没有账号？<router-link to="/register">立即注册</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user' // Pinia用户仓库
import authApi from '@/api/auth' // 封装登录请求接口

// 路由实例
const router = useRouter()
// 用户状态仓库
const userStore = useUserStore()
// 表单DOM实例
const formRef = ref(null)
// 按钮加载状态
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 处理登录请求
async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await authApi.login({ username: form.username, password: form.password })
    userStore.login(res.data.user, res.data.token)
    ElMessage.success('登录成功')
    router.push('/home')
  } catch (e) {
    // 错误由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<style lang="stylus" scoped>

.login-page
  height 100vh
  flex-center()
  gradient-bg()

// 登录卡片
.login-card
  width 400px
  background $bg-white
  border-radius $radius-lg    // 0.75rem
  padding 2.75rem 2.5rem      // 44px 40px
  box-shadow $shadow-heavy
  animation fadeInUp 0.5s ease

// 图标区
.login-logo
  text-align center
  font-size 3rem              // 48px
  margin-bottom $spacing-sm   // 0.5rem

// 标题
.login-card h2
  text-align center
  font-size $font-size-title  // 1.5rem
  color $text-primary
  margin-bottom 0.25rem
  font-weight 700

// 副标题
.subtitle
  text-align center
  font-size $font-size-sm     // 0.8125rem
  color $text-secondary
  margin-bottom 2rem          // 32px

// 页脚链接
.footer-link
  text-align center
  font-size $font-size-sm     // 0.8125rem
  color $text-secondary
  margin-top $spacing-sm

  a
    color $primary
    font-weight 500

// 入场动画
@keyframes fadeInUp
  from
    opacity 0
    transform translateY(1.25rem)  // 20px
  to
    opacity 1
    transform translateY(0)
</style>
