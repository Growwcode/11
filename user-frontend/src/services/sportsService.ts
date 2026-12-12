import apiClient from './apiClient'
import type { ApiResponse } from '@/types/api'

export interface Sport {
  id: string
  code: string
  name: string
  description?: string
  enabled: boolean
  playerRoles: string[]
}

export interface MatchSummary {
  id: string
  sportId: string
  sportCode: string
  sportName: string
  competitionName: string
  homeTeamId?: string
  homeTeamName: string
  homeTeamShortName: string
  awayTeamId?: string
  awayTeamName: string
  awayTeamShortName: string
  startTime: string
  venue?: string
  status: string
  published: boolean
}

export interface MatchPage {
  items: MatchSummary[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export async function fetchSports() {
  const { data } = await apiClient.get<ApiResponse<Sport[]>>('/sports')
  return data.data
}

export async function fetchFeaturedMatches() {
  const { data } = await apiClient.get<ApiResponse<MatchSummary[]>>('/matches/featured')
  return data.data
}

export async function fetchMatches(params?: { sportId?: string; status?: string }) {
  const { data } = await apiClient.get<ApiResponse<MatchPage>>('/matches', { params })
  return data.data
}

export async function fetchMatch(id: string) {
  const { data } = await apiClient.get<ApiResponse<MatchSummary & {
    fantasyConfig?: Record<string, unknown>
    squadPlayerIds?: string[]
    score?: Record<string, unknown>
  }>>(`/matches/${id}`)
  return data.data
}

export async function fetchMatchPlayers(id: string) {
  const { data } = await apiClient.get<ApiResponse<Array<{
    id: string
    fullName: string
    role: string
    credits: number
    realTeamId: string
    available: boolean
  }>>>(`/matches/${id}/players`)
  return data.data
}
