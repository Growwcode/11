import { useQuery } from '@tanstack/react-query'
import { useParams } from 'react-router-dom'
import { Card } from '@/components/ui/Card'
import { fetchContestLeaderboard, fetchContests } from '@/services/fantasyService'

export function ContestLeaderboardPage() {
  const { id = '' } = useParams()
  const contestsQuery = useQuery({ queryKey: ['contests-all'], queryFn: () => fetchContests() })
  const leaderboardQuery = useQuery({
    queryKey: ['contest-leaderboard', id],
    queryFn: () => fetchContestLeaderboard(id),
    enabled: Boolean(id),
  })

  const contest = contestsQuery.data?.find((c) => c.id === id)

  return (
    <div className="space-y-3 px-3 py-4">
      <div className="rounded-xl bg-brand px-4 py-3 text-white">
        <h1 className="text-lg font-extrabold">{contest?.name ?? 'Leaderboard'}</h1>
        <p className="mt-1 text-[11px] text-white/80">Fantasy points only · non-redeemable</p>
      </div>
      <Card>
        {leaderboardQuery.isLoading && <p className="text-sm text-muted">Loading…</p>}
        <div className="divide-y divide-[#f0f0f0]">
          {leaderboardQuery.data?.map((row) => (
            <div key={row.userId} className="flex items-center justify-between py-2.5 text-sm">
              <div className="flex items-center gap-3">
                <span className="font-extrabold text-brand">#{row.rank}</span>
                <span className="font-medium text-navy">{row.userId}</span>
              </div>
              <span className="font-bold">{row.points.toFixed(1)} pts</span>
            </div>
          ))}
          {leaderboardQuery.data?.length === 0 && (
            <p className="text-sm text-muted">No entries yet. Join from Fantasy Arena.</p>
          )}
        </div>
      </Card>
    </div>
  )
}
