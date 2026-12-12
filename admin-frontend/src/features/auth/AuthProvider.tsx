import { useEffect, type ReactNode } from 'react'
import { fetchMe } from '@/services/authService'
import { useAuthStore } from '@/store/authStore'

export function AuthProvider({ children }: { children: ReactNode }) {
  const accessToken = useAuthStore((s) => s.accessToken)
  const setSession = useAuthStore((s) => s.setSession)
  const clearSession = useAuthStore((s) => s.clearSession)
  const setHydrated = useAuthStore((s) => s.setHydrated)

  useEffect(() => {
    let cancelled = false

    async function hydrate() {
      if (!accessToken) {
        setHydrated(true)
        return
      }
      try {
        const me = await fetchMe()
        if (!cancelled) {
          if (me.principalType !== 'ADMIN') {
            clearSession()
          } else {
            setSession(me.principal, accessToken)
          }
        }
      } catch {
        if (!cancelled) clearSession()
      } finally {
        if (!cancelled) setHydrated(true)
      }
    }

    void hydrate()
    return () => {
      cancelled = true
    }
  }, [accessToken, clearSession, setHydrated, setSession])

  return children
}
