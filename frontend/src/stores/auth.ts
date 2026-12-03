import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '../api/authApi'
import { clearTokens, saveTokens } from '../api/client'
import type { Role } from '../api/types'

export const useAuthStore = defineStore('auth', () => {
  const authenticated = ref(Boolean(sessionStorage.getItem('mechara-access-token')))
  const username = ref(sessionStorage.getItem('mechara-username') ?? '')
  const userNumber = ref(sessionStorage.getItem('mechara-user-number') ?? '')
  const knownRoles: Role[] = ['SUPER_ADMIN', 'REGISTRAR', 'TEACHER', 'STUDENT', 'PARENT']
  const role = ref<Role | null>(null)
  const identityLoaded = ref(false)
  const identityError = ref(false)
  const loading = ref(false)
  const roles = computed(() => role.value ? [role.value] : [])

  async function login(name: string, password: string): Promise<void> {
    loading.value = true
    try {
      const session = await authApi.login(name, password)
      saveTokens(session.accessToken, session.refreshToken)
      username.value = name
      userNumber.value = session.userNumber
      sessionStorage.setItem('mechara-username', name)
      sessionStorage.setItem('mechara-user-number', session.userNumber)
      authenticated.value = true
      role.value = session.role && knownRoles.includes(session.role) ? session.role : null
      identityLoaded.value = true
      identityError.value = false
    } finally {
      loading.value = false
    }
  }

  function hasRole(allowed: readonly Role[]): boolean {
    return role.value !== null && allowed.includes(role.value)
  }

  async function loadIdentity(force = false): Promise<boolean> {
    if (!authenticated.value) return false
    if (identityLoaded.value && !force) return !identityError.value
    identityError.value = false
    try {
      const identity = await authApi.me()
      username.value = identity.username
      userNumber.value = identity.userNumber
      role.value = knownRoles.includes(identity.role as Role) ? identity.role as Role : null
      sessionStorage.setItem('mechara-username', identity.username)
      sessionStorage.setItem('mechara-user-number', identity.userNumber)
      return true
    } catch {
      identityError.value = true
      return false
    } finally {
      identityLoaded.value = true
    }
  }

  function logout(): void {
    clearTokens()
    sessionStorage.removeItem('mechara-username')
    sessionStorage.removeItem('mechara-user-number')
    authenticated.value = false
    username.value = ''
    userNumber.value = ''
    role.value = null
    identityLoaded.value = true
    identityError.value = false
  }

  return { authenticated, username, userNumber, role, roles, loading, identityLoaded, identityError, login, logout, hasRole, loadIdentity }
})
