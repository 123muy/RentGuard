import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 用户状态管理（Pinia Store）
 * 管理用户登录状态、Token、用户信息
 */
export const useUserStore = defineStore('user', () => {
  // ========== 状态 ==========
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(Number(localStorage.getItem('userId')) || null)
  const username = ref(localStorage.getItem('username') || '')
  const nickname = ref(localStorage.getItem('nickname') || '')
  const avatar = ref(localStorage.getItem('avatar') || '')

  // ========== 计算属性 ==========
  const isLoggedIn = computed(() => !!token.value)

  // ========== 方法 ==========

  /**
   * 登录：保存用户信息和 Token
   */
  function login(userData, authToken) {
    token.value = authToken
    userId.value = userData.id
    username.value = userData.username
    nickname.value = userData.nickname || userData.username
    avatar.value = userData.avatar || ''

    localStorage.setItem('token', authToken)
    localStorage.setItem('userId', String(userData.id))
    localStorage.setItem('username', userData.username)
    localStorage.setItem('nickname', nickname.value)
    localStorage.setItem('avatar', avatar.value)
  }

  /**
   * 退出登录：清除所有状态
   */
  function logout() {
    token.value = ''
    userId.value = null
    username.value = ''
    nickname.value = ''
    avatar.value = ''

    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('nickname')
    localStorage.removeItem('avatar')
  }

  return { token, userId, username, nickname, avatar, isLoggedIn, login, logout }
})
