import apiClient from './apiClient'
import type { ApiResponse } from './platformService'
import type { AdminPrincipal } from '@/store/authStore'

export interface AuthResponse {
  accessToken: string
  expiresIn: number
  tokenType: string
  principalType: string
  principal: AdminPrincipal & {
    mobile?: string | null
    avatar?: string | null
  }
}

export async function adminLogin(email: string, password: string) {
  const { data } = await apiClient.post<ApiResponse<AuthResponse>>('/auth/admin/login', { email, password })
  return data.data
}

export async function fetchMe() {
  const { data } = await apiClient.get<ApiResponse<AuthResponse>>('/auth/me')
  return data.data
}

export async function logout() {
  await apiClient.post('/auth/logout')
}

export async function fetchUsers() {
  const { data } = await apiClient.get<ApiResponse<{
    items: Array<{ id: string; fullName: string; mobile: string; email: string; status: string }>
    totalElements: number
  }>>('/admin/users')
  return data.data
}
