import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { fetchPoints, fetchProfile, logout } from '@/services/authService'
import { useAuthStore } from '@/store/authStore'

export function DashboardPage() {
  const user = useAuthStore((s) => s.user)
  const clearSession = useAuthStore((s) => s.clearSession)
  const navigate = useNavigate()
  const profileQuery = useQuery({ queryKey: ['profile'], queryFn: fetchProfile })
  const pointsQuery = useQuery({ queryKey: ['points'], queryFn: fetchPoints })

  async function onLogout() {
    try {
      await logout()
    } catch {
      // ignore
    }
    clearSession()
    navigate('/')
  }

  return (
    <div className="space-y-3 px-3 py-4">
      <div className="rounded-xl bg-brand px-4 py-4 text-white">
        <p className="text-[11px] font-medium text-white/80">My profile</p>
        <h1 className="mt-1 text-xl font-extrabold">
          {user?.fullName || profileQuery.data?.fullName || 'Player'}
        </h1>
        <p className="mt-1 text-xs text-white/75">{user?.mobile || profileQuery.data?.mobile}</p>
      </div>

      <div className="grid grid-cols-2 gap-2">
        {[
          ['Fantasy', pointsQuery.data?.fantasyPoints ?? 0],
          ['Predictions', pointsQuery.data?.predictionPoints ?? 0],
          ['Challenges', pointsQuery.data?.challengePoints ?? 0],
          ['Total', pointsQuery.data?.totalPoints ?? 0],
        ].map(([label, value]) => (
          <Card key={label as string} className="p-3">
            <p className="text-[11px] text-muted">{label}</p>
            <p className="mt-1 text-xl font-extrabold text-navy">{value}</p>
          </Card>
        ))}
      </div>

      <Card>
        <h2 className="text-sm font-extrabold text-navy">Account</h2>
        {profileQuery.isLoading && <p className="mt-2 text-xs text-muted">Loading…</p>}
        {profileQuery.data && (
          <dl className="mt-3 space-y-2 text-sm">
            <div className="flex justify-between gap-3">
              <dt className="text-muted">Status</dt>
              <dd className="font-semibold text-success">{profileQuery.data.status}</dd>
            </div>
            <div className="flex justify-between gap-3">
              <dt className="text-muted">Email</dt>
              <dd className="font-semibold">{profileQuery.data.email || 'Not set'}</dd>
            </div>
          </dl>
        )}
        {pointsQuery.data?.note && (
          <p className="mt-3 text-[11px] text-muted">{pointsQuery.data.note}</p>
        )}
        <Button variant="secondary" className="mt-4 w-full" onClick={() => void onLogout()}>
          Logout
        </Button>
      </Card>
    </div>
  )
}
