import { Bell } from 'lucide-react'
import { Link } from 'react-router-dom'
import { useNow } from '@/hooks/useNow'
import type { MatchSummary } from '@/services/sportsService'
import { formatCountdown, isCompleted, isLive, teamInitials } from '@/lib/matchTime'

interface MatchCardProps {
  match: MatchSummary
}

function crestSrc(shortName: string) {
  const key = shortName.toUpperCase()
  if (['MI', 'MCFC', 'RCB', 'BFC'].includes(key)) return '/images/team-crest-blue.jpg'
  return '/images/team-crest-red.jpg'
}

export function MatchCard({ match }: MatchCardProps) {
  const now = useNow()
  const live = isLive(match.status)
  const done = isCompleted(match.status)

  return (
    <div className="pn-rise overflow-hidden rounded-2xl border border-[#e8edf5] bg-white shadow-[0_8px_24px_rgba(15,23,42,0.06)]">
      <div className="flex items-center justify-between border-b border-[#f1f5f9] px-4 py-2">
        <p className="truncate text-[11px] font-semibold text-slate-500">
          {match.competitionName} · {match.sportCode}
        </p>
        <button type="button" className="text-slate-400" aria-label="Remind me">
          <Bell size={14} />
        </button>
      </div>

      <div className="grid grid-cols-[1fr_auto_1fr] items-center gap-2 px-4 py-4">
        <div className="flex flex-col items-center gap-1.5">
          <img
            src={crestSrc(match.homeTeamShortName)}
            alt={match.homeTeamShortName}
            className="h-12 w-12 rounded-full object-cover ring-2 ring-white shadow"
          />
          <p className="text-xs font-extrabold text-navy">{teamInitials(match.homeTeamShortName, match.homeTeamName)}</p>
          <p className="line-clamp-1 text-center text-[10px] text-slate-500">{match.homeTeamName}</p>
        </div>

        <div className="min-w-[88px] text-center">
          {done ? (
            <p className="text-xs font-bold text-success">COMPLETED</p>
          ) : live ? (
            <p className="text-xs font-bold text-brand">LIVE</p>
          ) : (
            <p className="text-sm font-extrabold text-brand">{formatCountdown(match.startTime, now)}</p>
          )}
          <p className="mt-1 text-[10px] text-slate-500">
            {new Date(match.startTime).toLocaleString('en-IN', {
              timeZone: 'Asia/Kolkata',
              day: 'numeric',
              month: 'short',
              hour: '2-digit',
              minute: '2-digit',
            })}
          </p>
        </div>

        <div className="flex flex-col items-center gap-1.5">
          <img
            src={crestSrc(match.awayTeamShortName)}
            alt={match.awayTeamShortName}
            className="h-12 w-12 rounded-full object-cover ring-2 ring-white shadow"
          />
          <p className="text-xs font-extrabold text-navy">{teamInitials(match.awayTeamShortName, match.awayTeamName)}</p>
          <p className="line-clamp-1 text-center text-[10px] text-slate-500">{match.awayTeamName}</p>
        </div>
      </div>

      <div className="flex flex-wrap items-center justify-between gap-2 border-t border-[#f1f5f9] bg-[#f8fafc] px-4 py-3">
        <div>
          <p className="text-[11px] font-bold text-navy">Fantasy · Sponsor Rewards</p>
          <p className="text-[10px] text-slate-500">FREE entry · ₹0 · no deposits</p>
        </div>
        <Link
          to={`/fantasy?matchId=${match.id}`}
          className="rounded-lg bg-brand px-3.5 py-2 text-xs font-extrabold text-white"
        >
          Create Team
        </Link>
      </div>
    </div>
  )
}
