import { create } from 'zustand'

export interface AdminPrincipal {
  id: string
  fullName?: string | null
  email?: string | null
  roles: string[]
  permissions: string[]
}

interface AuthState {
  admin: AdminPrincipal | null
  accessToken: string | null
  hydrated: boolean
  setSession: (admin: AdminPrincipal, accessToken: string) => void
  clearSession: () => void
  setHydrated: (value: boolean) => void
}

export const useAuthStore = create<AuthState>((set) => ({
  admin: null,
  accessToken: localStorage.getItem('playnova_admin_access_token'),
  hydrated: false,
  setSession: (admin, accessToken) => {
    localStorage.setItem('playnova_admin_access_token', accessToken)
    set({ admin, accessToken })
  },
  clearSession: () => {
    localStorage.removeItem('playnova_admin_access_token')
    set({ admin: null, accessToken: null })
  },
  setHydrated: (value) => set({ hydrated: value }),
}))
