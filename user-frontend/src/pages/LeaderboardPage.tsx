import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { fetchContestLeaderboard, fetchContests } from '@/services/fantasyService'

type Scope = 'match' | 'weekly' | 'overall'

const demoRows = [
  { rank: 1, name: 'Vikram_11', points: 842, reward: 'Sponsor reward' },
  { rank: 2, name: 'AnanyaFC', points: 801, reward: 'Sponsor reward' },
  { rank: 3, name: 'RohitRocks', points: 776, reward: 'Merch drop' },
  { rank: 4, name: 'You', points: 640, reward: '—' },
]

export function LeaderboardPage() {
  const [scope, setScope] = useState<Scope>('match')
  const contestsQuery = useQuery({ queryKey: ['contests-all'], queryFn: () => fetchContests() })
  const firstContestId = contestsQuery.data?.[0]?.id
  const lbQuery = useQuery({
    queryKey: ['contest-leaderboard', firstContestId],
    queryFn: () => fetchContestLeaderboard(firstContestId!),
    enabled: Boolean(firstContestId) && scope === 'match',
  })

  const rows =
    scope === 'match' && (lbQuery.data?.length ?? 0) > 0
      ? lbQuery.data!.map((r) => ({
          rank: r.rank,
          name: r.userId.slice(0, 10),
          points: r.points,
          reward: 'Points only',
        }))
      : demoRows

  return (
    <div className="min-h-screen bg-surface">
      <div className="mx-auto max-w-3xl px-4 py-6">
        <h1 className="text-2xl font-extrabold text-navy">Leaderboard</h1>
        <p className="mt-1 text-sm text-slate-500">Match, weekly & overall ranks. Rewards are sponsor-funded.</p>

        <div className="mt-4 flex gap-2">
          {(
            [
              ['match', 'Match'],
              ['weekly', 'Weekly'],
              ['overall', 'Overall'],
            ] as const
          ).map(([key, label]) => (
            <button
              key={key}
              type="button"
              onClick={() => setScope(key)}
              className={`rounded-full px-3 py-1.5 text-xs font-bold ${
                scope === key ? 'bg-brand text-white' : 'bg-white text-slate-600 ring-1 ring-[#e5e7eb]'
              }`}
            >
              {label}
            </button>
          ))}
        </div>

        <div className="mt-4 overflow-hidden rounded-2xl bg-white shadow-sm ring-1 ring-[#e8edf5]">
          <div className="grid grid-cols-[48px_1fr_72px_1fr] gap-2 border-b border-[#f1f5f9] px-4 py-2 text-[11px] font-bold uppercase tracking-wide text-slate-400">
            <span>#</span>
            <span>User</span>
            <span>Pts</span>
            <span>Reward</span>
          </div>
          {rows.map((row) => (
            <div
              key={`${row.rank}-${row.name}`}
              className="grid grid-cols-[48px_1fr_72px_1fr] items-center gap-2 border-b border-[#f8fafc] px-4 py-3 text-sm last:border-0"
            >
              <span className="font-extrabold text-brand">#{row.rank}</span>
              <div className="flex items-center gap-2">
                <img
                  src={row.rank % 2 === 0 ? '/images/player-avatar-2.jpg' : '/images/player-avatar-1.jpg'}
                  alt=""
                  className="h-8 w-8 rounded-full object-cover"
                />
                <span className="truncate font-semibold text-navy">{row.name}</span>
              </div>
              <span className="font-bold text-navy">{row.points}</span>
              <span className="truncate text-xs text-slate-500">{row.reward}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
