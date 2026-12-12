import { create } from 'zustand'
import type { AuthPrincipal } from '@/features/auth/types'

interface AuthState {
  user: AuthPrincipal | null
  accessToken: string | null
  hydrated: boolean
  setSession: (user: AuthPrincipal, accessToken: string) => void
  clearSession: () => void
  setHydrated: (value: boolean) => void
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  accessToken: localStorage.getItem('playnova_access_token'),
  hydrated: false,
  setSession: (user, accessToken) => {
    localStorage.setItem('playnova_access_token', accessToken)
    set({ user, accessToken })
  },
  clearSession: () => {
    localStorage.removeItem('playnova_access_token')
    set({ user: null, accessToken: null })
  },
  setHydrated: (value) => set({ hydrated: value }),
}))
