import apiClient from './apiClient'
import type { ApiResponse } from '@/types/api'

export interface FantasyTeam {
  id: string
  userId: string
  matchId: string
  sportId: string
  selectedPlayers: string[]
  captainId: string
  viceCaptainId: string
  totalCredits: number
  validationStatus: string
  lockedAt?: string | null
  points: number
}

export interface Contest {
  id: string
  matchId: string
  name: string
  type: string
  participantLimit: number
  participantCount: number
  entryFee: number
  deadline: string
  status: string
  rewardDescription?: string
  rules?: string
}

export interface ValidationResult {
  valid: boolean
  totalCredits: number
  remainingCredits: number
  errors: string[]
}

export interface LeaderboardRow {
  rank: number
  userId: string
  points: number
}

export async function saveFantasyTeam(payload: {
  matchId: string
  selectedPlayers: string[]
  captainId: string
  viceCaptainId: string
}) {
  const { data } = await apiClient.post<ApiResponse<FantasyTeam>>('/fantasy/teams', payload)
  return data.data
}

export async function validateFantasyTeam(payload: {
  matchId: string
  selectedPlayers: string[]
  captainId: string
  viceCaptainId: string
}) {
  const { data } = await apiClient.post<ApiResponse<ValidationResult>>('/fantasy/teams/validate', payload)
  return data.data
}

export async function lockFantasyTeam(id: string) {
  const { data } = await apiClient.post<ApiResponse<FantasyTeam>>(`/fantasy/teams/${id}/lock`)
  return data.data
}

export async function fetchMyFantasyTeams() {
  const { data } = await apiClient.get<ApiResponse<FantasyTeam[]>>('/fantasy/teams')
  return data.data
}

export async function fetchContests(matchId?: string) {
  const { data } = await apiClient.get<ApiResponse<Contest[]>>('/contests', {
    params: matchId ? { matchId } : undefined,
  })
  return data.data
}

export async function joinContest(contestId: string, fantasyTeamId: string) {
  const { data } = await apiClient.post<ApiResponse<unknown>>(`/contests/${contestId}/join`, { fantasyTeamId })
  return data
}

export async function fetchContestLeaderboard(contestId: string) {
  const { data } = await apiClient.get<ApiResponse<LeaderboardRow[]>>(`/contests/${contestId}/leaderboard`)
  return data.data
}

export async function fetchFantasyLeaderboard() {
  const { data } = await apiClient.get<ApiResponse<LeaderboardRow[]>>('/leaderboards/fantasy')
  return data.data
}
