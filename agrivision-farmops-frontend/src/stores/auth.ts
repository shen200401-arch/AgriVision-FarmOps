import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getProfileApi, loginApi, logoutApi } from '@/api/auth'
import type { CurrentUser, LoginRequest } from '@/types/api'
import { getToken, removeToken, setToken } from '@/utils/storage'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(getToken())
  const userInfo = ref<CurrentUser | null>(null)

  function setAuthData(accessToken: string, user: CurrentUser) {
    token.value = accessToken
    userInfo.value = user
    setToken(accessToken)
  }

  async function login(payload: LoginRequest) {
    const result = await loginApi(payload)
    setAuthData(result.data.token, result.data.user)
    return result
  }

  async function fetchProfile() {
    const result = await getProfileApi()
    userInfo.value = result.data
    return result
  }

  async function logout() {
    try {
      if (token.value) {
        await logoutApi()
      }
    } finally {
      token.value = ''
      userInfo.value = null
      removeToken()
    }
  }

  function resetAuth() {
    token.value = ''
    userInfo.value = null
    removeToken()
  }

  return {
    token,
    userInfo,
    login,
    fetchProfile,
    logout,
    resetAuth,
    setAuthData,
  }
})
