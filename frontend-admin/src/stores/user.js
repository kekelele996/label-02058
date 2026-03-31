import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo } from '@/api/auth'

// 简单的token解析（不验证签名，仅用于检查过期时间）
function parseJwt(token) {
  try {
    const base64Url = token.split('.')[1]
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
    return JSON.parse(jsonPayload)
  } catch (e) {
    return null
  }
}

// 检查token是否过期
function isTokenExpired(token) {
  if (!token) return true
  const payload = parseJwt(token)
  if (!payload || !payload.exp) return true
  // 提前5分钟认为过期，避免边界情况
  return Date.now() >= (payload.exp * 1000 - 5 * 60 * 1000)
}

export const useUserStore = defineStore('user', () => {
  const token = ref(sessionStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(sessionStorage.getItem('userInfo') || '{}'))

  // 检查token有效性（不在computed中产生副作用）
  const isLoggedIn = computed(() => {
    if (!token.value) return false
    if (isTokenExpired(token.value)) {
      return false
    }
    return true
  })

  // 清除过期token（在路由守卫中调用，避免computed副作用）
  function clearIfExpired() {
    if (token.value && isTokenExpired(token.value)) {
      logout()
      return true
    }
    return false
  }
  
  const roleCode = computed(() => userInfo.value.roleCode || '')
  const isAdmin = computed(() => roleCode.value === 'ADMIN')

  // 已知角色列表
  const knownRoles = ['ADMIN', 'STUDENT', 'TEACHER', 'REPAIR', 'DORM_ADMIN', 'ASSET_ADMIN']
  const isValidRole = computed(() => knownRoles.includes(roleCode.value))

  async function login(username, password) {
    const res = await loginApi({ username, password })
    token.value = res.data.token
    userInfo.value = res.data
    // 使用sessionStorage替代localStorage，关闭浏览器后自动清除
    sessionStorage.setItem('token', res.data.token)
    sessionStorage.setItem('userInfo', JSON.stringify(res.data))
    return res.data
  }

  async function fetchUserInfo() {
    const res = await getUserInfo()
    userInfo.value = { ...userInfo.value, ...res.data }
    sessionStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    return res.data
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userInfo')
  }

  function hasRole(...roles) {
    return roles.includes(roleCode.value)
  }

  // 检查token是否即将过期（15分钟内）
  function isTokenExpiringSoon() {
    if (!token.value) return false
    const payload = parseJwt(token.value)
    if (!payload || !payload.exp) return false
    return Date.now() >= (payload.exp * 1000 - 15 * 60 * 1000)
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    roleCode,
    isAdmin,
    isValidRole,
    login,
    fetchUserInfo,
    logout,
    hasRole,
    isTokenExpiringSoon,
    clearIfExpired
  }
})
