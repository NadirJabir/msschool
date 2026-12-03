export interface ApiError extends Error {
  status: number
}

export const SCHOOL_RECORDS_CHANGED_EVENT = 'school-records-changed'

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/+$/, '')
let accessToken: string | null = sessionStorage.getItem('mechara-access-token')
let refreshToken: string | null = sessionStorage.getItem('mechara-refresh-token')
type RefreshResult = 'refreshed' | 'invalid' | 'unavailable'
let refreshInFlight: Promise<RefreshResult> | null = null

export function saveTokens(access: string, refresh: string): void {
  accessToken = access
  refreshToken = refresh
  sessionStorage.setItem('mechara-access-token', access)
  sessionStorage.setItem('mechara-refresh-token', refresh)
}

export function clearTokens(): void {
  accessToken = null
  refreshToken = null
  sessionStorage.removeItem('mechara-access-token')
  sessionStorage.removeItem('mechara-refresh-token')
}

export function hasStoredTokens(): boolean {
  return Boolean(accessToken && refreshToken)
}

function apiError(message: string, status: number): ApiError {
  const error = new Error(message) as ApiError
  error.status = status
  return error
}

async function backendErrorMessage(response: Response): Promise<string | null> {
  try {
    const body: unknown = await response.json()
    if (typeof body !== 'object' || body === null || Array.isArray(body)) return null
    const message = 'error' in body ? body.error : 'message' in body ? body.message : null
    return typeof message === 'string' && message.trim() ? message.trim() : null
  } catch {
    return null
  }
}

async function renewAccessToken(): Promise<RefreshResult> {
  if (!refreshToken) return 'invalid'
  if (!API_BASE_URL) return 'unavailable'
  if (!refreshInFlight) {
    refreshInFlight = (async () => {
      try {
        const response = await fetch(`${API_BASE_URL}/api/v1/auth/refresh`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
          body: JSON.stringify({ refreshToken }),
        })
        if (response.status === 401) return 'invalid'
        if (!response.ok) return 'unavailable'
        const tokens: { accessToken: string; refreshToken: string } = await response.json()
        if (typeof tokens.accessToken !== 'string' || typeof tokens.refreshToken !== 'string'
          || !tokens.accessToken || !tokens.refreshToken) return 'unavailable'
        saveTokens(tokens.accessToken, tokens.refreshToken)
        return 'refreshed'
      } catch {
        return 'unavailable'
      } finally {
        refreshInFlight = null
      }
    })()
  }
  return refreshInFlight
}

export async function apiRequest<T>(path: string, options: RequestInit = {}): Promise<T> {
  if (!API_BASE_URL) throw apiError('The service is not configured.', 0)
  const headers = new Headers(options.headers)
  headers.set('Accept', 'application/json')
  if (options.body && !(options.body instanceof FormData)) headers.set('Content-Type', 'application/json')
  if (accessToken) headers.set('Authorization', `Bearer ${accessToken}`)

  const send = () => fetch(`${API_BASE_URL}${path}`, { ...options, headers })
  let response: Response
  try {
    response = await send()
  } catch {
    throw apiError('Unable to reach the school service. Check your connection and retry.', 0)
  }
  const isPublicAuthEndpoint = path === '/api/v1/auth/login' || path === '/api/v1/auth/refresh'
  if (response.status === 401 && !isPublicAuthEndpoint) {
    const refreshResult = await renewAccessToken()
    if (refreshResult === 'refreshed') {
      try {
        if (accessToken) headers.set('Authorization', `Bearer ${accessToken}`)
        response = await send()
      } catch {
        throw apiError('Unable to reach the school service. Check your connection and retry.', 0)
      }
    } else if (refreshResult === 'invalid') {
      clearTokens()
      window.dispatchEvent(new Event('session-expired'))
    } else {
      throw apiError('Unable to verify your session. Check your connection and retry.', 0)
    }
  }

  if (!response.ok) {
    const status = response.status
    const message = await backendErrorMessage(response) ?? (status === 401 ? 'Authentication required.'
      : status === 403 ? 'You do not have permission to perform this action.'
        : status >= 500 ? 'The school service is temporarily unavailable.'
          : 'The request could not be completed.')
    throw apiError(message, status)
  }
  const method = (options.method ?? 'GET').toUpperCase()
  if (path.startsWith('/api/v1/admin/') && ['POST', 'PUT', 'PATCH', 'DELETE'].includes(method)) {
    window.dispatchEvent(new Event(SCHOOL_RECORDS_CHANGED_EVENT))
  }
  if (response.status === 204) return undefined as T
  try {
    const body = await response.text()
    if (!body) return undefined as T
    return JSON.parse(body) as T
  } catch {
    throw apiError('The school service returned an invalid response.', response.status)
  }
}

export function jsonBody(value: unknown): string {
  return JSON.stringify(value)
}
