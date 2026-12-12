import { Navigate } from 'react-router-dom'
import { useAuthStore } from '@/store/authStore'

export function RequireAuth({ children }: { children: React.ReactNode }) {
  const accessToken = useAuthStore((s) => s.accessToken)
  const hydrated = useAuthStore((s) => s.hydrated)

  if (!hydrated) {
    return <div className="p-8 text-sm text-muted">Checking admin session…</div>
  }

  if (!accessToken) {
    return <Navigate to="/login" replace />
  }

  return children
}
