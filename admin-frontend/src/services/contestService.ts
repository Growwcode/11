import apiClient from './apiClient'
import type { ApiResponse } from './platformService'

export interface Contest {
  id: string
  matchId: string
  name: string
  type: string
  participantLimit: number
  participantCount: number
  entryFee: number
  status: string
  legalApprovalStatus: string
  rewardDescription?: string
}

export async function fetchAdminContests() {
  const { data } = await apiClient.get<ApiResponse<Contest[]>>('/admin/contests')
  return data.data
}

export async function createContest(payload: {
  matchId: string
  name: string
  type: string
  participantLimit: number
  rewardDescription?: string
  rules?: string
}) {
  const { data } = await apiClient.post<ApiResponse<Contest>>('/admin/contests', payload)
  return data.data
}

export async function approveContest(id: string) {
  const { data } = await apiClient.post<ApiResponse<Contest>>(`/admin/contests/${id}/approve`)
  return data.data
}

export async function publishContest(id: string) {
  const { data } = await apiClient.post<ApiResponse<Contest>>(`/admin/contests/${id}/publish`)
  return data.data
}
