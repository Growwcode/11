import apiClient from './apiClient'
import type { ApiResponse } from './platformService'

export interface Sport {
  id: string
  code: string
  name: string
  description?: string
  enabled: boolean
  playerRoles: string[]
}

export interface MatchItem {
  id: string
  sportCode: string
  competitionName: string
  homeTeamName: string
  awayTeamName: string
  homeTeamShortName: string
  awayTeamShortName: string
  startTime: string
  venue?: string
  status: string
  legalApprovalStatus: string
  published: boolean
}

export async function fetchAdminSports() {
  const { data } = await apiClient.get<ApiResponse<Sport[]>>('/admin/sports')
  return data.data
}

export async function fetchAdminMatches() {
  const { data } = await apiClient.get<ApiResponse<{ items: MatchItem[]; totalElements: number }>>('/admin/matches')
  return data.data
}

export async function fetchAdminPlayers(sportId: string) {
  const { data } = await apiClient.get<ApiResponse<{
    items: Array<{ id: string; fullName: string; role: string; credits: number; available: boolean }>
    totalElements: number
  }>>('/admin/players', { params: { sportId, size: 100 } })
  return data.data
}

export async function syncSport(code: string) {
  const { data } = await apiClient.post<ApiResponse<Record<string, unknown>>>(`/admin/sports/${code}/sync`)
  return data.data
}

export async function approveMatch(id: string) {
  const { data } = await apiClient.post<ApiResponse<MatchItem>>(`/admin/matches/${id}/approve`)
  return data.data
}

export async function publishMatch(id: string) {
  const { data } = await apiClient.post<ApiResponse<MatchItem>>(`/admin/matches/${id}/publish`)
  return data.data
}

export async function updateMatchStatus(id: string, status: string) {
  const { data } = await apiClient.put<ApiResponse<MatchItem>>(`/admin/matches/${id}/status`, { status })
  return data.data
}
