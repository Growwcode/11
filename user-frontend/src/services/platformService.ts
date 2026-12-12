import apiClient from './apiClient'
import type { ApiResponse, PlatformHealth } from '@/types/api'

export async function fetchPlatformHealth(): Promise<PlatformHealth> {
  const { data } = await apiClient.get<ApiResponse<PlatformHealth>>('/platform/health')
  return data.data
}
