import { useQuery } from '@tanstack/react-query'
import { Link, useParams } from 'react-router-dom'
import { formatCountdown, isCompleted, isLive, teamInitials } from '@/lib/matchTime'
import { fetchMatch, fetchMatchPlayers } from '@/services/sportsService'

export function MatchDetailPage() {
  const { id = '' } = useParams()
  const matchQuery = useQuery({
    queryKey: ['match', id],
    queryFn: () => fetchMatch(id),
    enabled: Boolean(id),
  })
  const playersQuery = useQuery({
    queryKey: ['match-players', id],
    queryFn: () => fetchMatchPlayers(id),
    enabled: Boolean(id),
  })

  if (matchQuery.isLoading) {
    return <div className="px-4 py-10 text-sm text-slate-500">Loading match…</div>
  }

  if (matchQuery.isError || !matchQuery.data) {
    return <div className="px-4 py-10 text-sm text-danger">Match not found.</div>
  }

  const match = matchQuery.data
  const live = isLive(match.status)
  const done = isCompleted(match.status)

  return (
    <div className="min-h-screen bg-surface pb-8">
      <div className="bg-navy px-4 pb-8 pt-6 text-white">
        <div className="mx-auto max-w-3xl">
          <p className="text-[11px] font-medium text-white/70">{match.competitionName}</p>
          <div className="mt-5 flex items-center justify-between gap-3">
            <div className="flex flex-1 flex-col items-center gap-2">
              <img src="/images/team-crest-blue.jpg" alt="" className="h-14 w-14 rounded-full object-cover" />
              <p className="text-center text-xs font-bold">{match.homeTeamName}</p>
              <p className="text-[10px] text-white/60">{teamInitials(match.homeTeamShortName, match.homeTeamName)}</p>
            </div>
            <div className="text-center">
              {done ? (
                <p className="text-xs font-bold text-emerald-300">COMPLETED</p>
              ) : live ? (
                <p className="text-xs font-bold text-brand">LIVE</p>
              ) : (
                <p className="text-lg font-extrabold text-brand">{formatCountdown(match.startTime)}</p>
              )}
              <p className="mt-1 text-[10px] text-white/60">
                {new Date(match.startTime).toLocaleString('en-IN', { timeZone: 'Asia/Kolkata' })}
              </p>
            </div>
            <div className="flex flex-1 flex-col items-center gap-2">
              <img src="/images/team-crest-red.jpg" alt="" className="h-14 w-14 rounded-full object-cover" />
              <p className="text-center text-xs font-bold">{match.awayTeamName}</p>
              <p className="text-[10px] text-white/60">{teamInitials(match.awayTeamShortName, match.awayTeamName)}</p>
            </div>
          </div>
        </div>
      </div>

      <div className="mx-auto -mt-4 max-w-3xl space-y-3 px-4">
        <div className="rounded-2xl bg-white p-4 shadow-sm ring-1 ring-[#e8edf5]">
          <div className="flex items-center justify-between gap-3">
            <div>
              <p className="text-sm font-extrabold text-navy">Fantasy Arena</p>
              <p className="mt-0.5 text-[11px] text-slate-500">₹0 entry · sponsor-funded contests</p>
            </div>
            <Link to={`/fantasy?matchId=${match.id}`} className="rounded-lg bg-brand px-3 py-2 text-xs font-bold text-white">
              Create Team
            </Link>
          </div>
        </div>

        <div className="rounded-2xl bg-white p-4 shadow-sm ring-1 ring-[#e8edf5]">
          <h2 className="text-sm font-extrabold text-navy">Squad</h2>
          {playersQuery.isLoading && <p className="mt-2 text-xs text-slate-500">Loading players…</p>}
          <div className="mt-3 divide-y divide-[#f1f5f9]">
            {playersQuery.data?.map((player, idx) => (
              <div key={player.id} className="flex items-center gap-3 py-2.5 text-sm">
                <img
                  src={idx % 2 === 0 ? '/images/player-avatar-1.jpg' : '/images/player-avatar-2.jpg'}
                  alt=""
                  className="h-9 w-9 rounded-full object-cover"
                />
                <div className="min-w-0 flex-1">
                  <p className="font-semibold text-navy">{player.fullName}</p>
                  <p className="text-[11px] text-slate-500">{player.role}</p>
                </div>
                <p className="text-xs font-bold text-brand">{player.credits} cr</p>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
