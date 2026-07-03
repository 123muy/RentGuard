<template>
  <el-container class="main-layout">
    <!-- 侧边栏导航 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo" @click="$router.push('/home')">
        <span class="logo-icon">🏠</span>
        <span v-show="!isCollapse" class="logo-text">RentGuard</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>

        <el-sub-menu index="house-group">
          <template #title>
            <el-icon><House /></el-icon>
            <span>房源管理</span>
          </template>
          <el-menu-item index="/house">房源列表</el-menu-item>
          <el-menu-item index="/house/add">新增房源</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/ocr">
          <el-icon><Camera /></el-icon>
          <span>OCR识别</span>
        </el-menu-item>

        <el-menu-item index="/note">
          <el-icon><Notebook /></el-icon>
          <span>看房笔记</span>
        </el-menu-item>

        <el-menu-item index="/file">
          <el-icon><FolderOpened /></el-icon>
          <span>文件中心</span>
        </el-menu-item>

        <el-menu-item index="/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>

        <el-menu-item index="/log">
          <el-icon><Clock /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 右侧内容区 -->
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" :size="22">
            <Fold v-if="!isCollapse" /><Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- WebSocket 连接状态指示 -->
          <el-tooltip :content="wsConnected ? '实时通知已连接' : '实时通知未连接'" placement="bottom">
            <span class="ws-dot" :class="{ online: wsConnected }"></span>
          </el-tooltip>

          <!-- 用户信息下拉菜单 -->
          <el-dropdown trigger="click" @command="handleUserCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.avatar" />
              <span class="username">{{ userStore.nickname || userStore.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'
import { useWebSocket } from '@/composables/useWebSocket'
import {
  HomeFilled, House, Camera, Notebook, FolderOpened,
  DataAnalysis, Clock, Fold, Expand, ArrowDown
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)
const { connected: wsConnected } = useWebSocket()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/house')) return '/house'
  return path
})

// 处理用户下拉菜单命令
function handleUserCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style lang="stylus" scoped>
// === 主布局样式（Stylus + REM单位）===

.main-layout
  height 100vh

// === 侧边栏 ===
.sidebar
  background $bg-sidebar
  overflow-x hidden
  transition width 0.3s ease
  box-shadow 0.125rem 0 0.5rem rgba(0, 0, 0, 0.08)  // 2px 0 8px

.logo
  height 3.75rem   // 60px
  flex-center()
  gap $spacing-sm  // 0.5rem
  cursor pointer
  color #fff
  font-size 1.125rem  // 18px
  font-weight 700
  border-bottom 1px solid rgba(255, 255, 255, 0.1)
  user-select none

.logo-icon
  font-size 1.375rem  // 22px
  flex-shrink 0

.logo-text
  white-space nowrap

.el-menu
  border-right none

// === 顶部导航栏 ===
.header
  background $bg-white
  flex-row()
  justify-content space-between
  border-bottom 1px solid $border-light
  padding 0 1.25rem  // 0 20px
  height 3.75rem      // 60px
  box-shadow $shadow-light

.header-left
  flex-row()
  gap $spacing-md  // 1rem

.collapse-btn
  cursor pointer
  color $text-regular
  transition $transition-base
  &:hover
    color $primary

.header-right
  flex-row()
  gap $spacing-md  // 1rem

// WebSocket 状态指示灯
.ws-dot
  width 0.5rem   // 8px
  height 0.5rem
  border-radius $radius-round
  display inline-block
  background $text-placeholder
  transition $transition-base

  &.online
    background $success
    box-shadow 0 0 0.375rem rgba($success, 0.6)  // 0 0 6px

// 用户信息区域
.user-info
  flex-row()
  gap $spacing-sm   // 0.5rem
  cursor pointer
  padding 0.25rem $spacing-sm
  border-radius $radius-sm
  transition $transition-base

  &:hover
    background $border-extra-light

.username
  font-size $font-size-base  // 0.875rem
  color $text-primary

// === 主内容区 ===
.el-main
  background $bg-base
  padding 1.25rem  // 20px
  overflow-y auto
  min-height 0
</style>
