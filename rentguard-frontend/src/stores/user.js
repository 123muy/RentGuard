import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 用户状态管理（Pinia Store）
 * 管理用户登录状态、Token、用户信息
 */
export const useUserStore = defineStore('user', () => {
  // ========== 响应式状态（内存中的全局数据） ==========
  // token：从本地存储读取，没有则为空字符串
  const token = ref(localStorage.getItem('token') || '')
  // 用户ID：localStorage存的是字符串，转数字，无数据为null
  const userId = ref(Number(localStorage.getItem('userId')) || null)
  const username = ref(localStorage.getItem('username') || '')
  const nickname = ref(localStorage.getItem('nickname') || '')
  const avatar = ref(localStorage.getItem('avatar') || '')

  // ========== 计算属性：判断是否已登录 ==========
  const isLoggedIn = computed(() => !!token.value)

  // ========== 业务方法 actions ==========

  /**
   * 登录存储：接收后端返回的user对象 + token，更新内存+本地存储
   * @param {Object} userData 后端返回的用户信息 user
   * @param {String} authToken 后端下发的JWT令牌
   */
  function login(userData, authToken) {
    // 1. 更新Pinia内存响应式变量（全局页面可实时读取）
    token.value = authToken
    userId.value = userData.id
    username.value = userData.username
    nickname.value = userData.nickname || userData.username
    avatar.value = userData.avatar || ''

    // 2. 同步写入 localStorage 持久化（刷新页面不丢失）
    localStorage.setItem('token', authToken)
    localStorage.setItem('userId', String(userData.id))
    localStorage.setItem('username', userData.username)
    localStorage.setItem('nickname', nickname.value)
    localStorage.setItem('avatar', avatar.value)
  }

  /**
   * 退出登录：清空内存所有用户状态 + 删除本地持久化数据
   */
  function logout() {
    // 清空内存响应式数据
    token.value = ''
    userId.value = null
    username.value = ''
    nickname.value = ''
    avatar.value = ''

    // 删除localStorage中所有用户缓存
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('nickname')
    localStorage.removeItem('avatar')
  }

  // 对外导出所有状态、计算属性、方法，页面可直接使用
  return { token, userId, username, nickname, avatar, isLoggedIn, login, logout }
})