import { apiRequest, jsonBody } from './client'
import type { TokenResponse } from './types'

export interface AuthenticatedUser {
  id: number
  userNumber: string
  username: string
  role: string
}

export const authApi = {
  login: (username: string, password: string) => apiRequest<TokenResponse>('/api/v1/auth/login', {
    method: 'POST',
    body: jsonBody({ username, password }),
  }),
  me: () => apiRequest<AuthenticatedUser>('/api/v1/auth/me'),
}
