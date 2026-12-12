import apiClient from './apiClient'
import type { ApiResponse } from '@/types/api'
import type { AuthPurpose, AuthResponse, UserPoints, UserProfile } from '@/features/auth/types'

export async function sendOtp(payload: {
  mobile: string
  purpose: AuthPurpose
  termsAccepted?: boolean
  privacyAccepted?: boolean
}) {
  const { data } = await apiClient.post<ApiResponse<{ mobile: string; purpose: string; expiresInSeconds: number }>>(
    '/auth/send-otp',
    payload,
  )
  return data.data
}

export async function verifyOtp(payload: {
  mobile: string
  otp: string
  purpose: AuthPurpose
  fullName?: string
  termsAccepted?: boolean
  privacyAccepted?: boolean
}) {
  const { data } = await apiClient.post<ApiResponse<AuthResponse>>('/auth/verify-otp', payload)
  return data.data
}

export async function fetchMe() {
  const { data } = await apiClient.get<ApiResponse<AuthResponse>>('/auth/me')
  return data.data
}

export async function logout() {
  await apiClient.post('/auth/logout')
}

export async function fetchProfile() {
  const { data } = await apiClient.get<ApiResponse<UserProfile>>('/users/me')
  return data.data
}

export async function updateProfile(payload: { fullName?: string; email?: string }) {
  const { data } = await apiClient.patch<ApiResponse<UserProfile>>('/users/me', payload)
  return data.data
}

export async function fetchPoints() {
  const { data } = await apiClient.get<ApiResponse<UserPoints>>('/users/me/points')
  return data.data
}
