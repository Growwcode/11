import { Navigate, useLocation } from 'react-router-dom'
import { useAuthStore } from '@/store/authStore'

export function RequireAuth({ children }: { children: React.ReactNode }) {
  const accessToken = useAuthStore((s) => s.accessToken)
  const hydrated = useAuthStore((s) => s.hydrated)
  const location = useLocation()

  if (!hydrated) {
    return (
      <div className="mx-auto max-w-6xl px-4 py-16 text-sm text-muted">
        Checking session…
      </div>
    )
  }

  if (!accessToken) {
    return <Navigate to="/auth" replace state={{ from: location.pathname }} />
  }

  return children
}
