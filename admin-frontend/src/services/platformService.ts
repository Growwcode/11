import apiClient from './apiClient'

export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  timestamp: string
}

export interface PlatformHealth {
  status: string
  service: string
  version: string
  environment: string
  mongodb: string
  redis: string
  timezone: string
}

export async function fetchPlatformHealth(): Promise<PlatformHealth> {
  const { data } = await apiClient.get<ApiResponse<PlatformHealth>>('/platform/health')
  return data.data
}
