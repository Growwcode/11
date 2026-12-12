export type AuthPurpose = 'LOGIN' | 'REGISTER' | 'RECOVERY'

export interface AuthPrincipal {
  id: string
  fullName?: string | null
  mobile?: string | null
  email?: string | null
  avatar?: string | null
  roles: string[]
  permissions: string[]
}

export interface AuthResponse {
  accessToken: string
  expiresIn: number
  tokenType: string
  principalType: string
  principal: AuthPrincipal
}

export interface UserProfile {
  id: string
  fullName: string
  mobile: string
  email?: string | null
  avatar?: string | null
  status: string
  emailVerified: boolean
  mobileVerified: boolean
  roles: string[]
  lastLoginAt?: string | null
  createdAt?: string | null
}

export interface UserPoints {
  fantasyPoints: number
  predictionPoints: number
  challengePoints: number
  achievementPoints: number
  totalPoints: number
  note: string
}
