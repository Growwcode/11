import type { MatchSummary } from '@/services/sportsService'

export interface PitchPlayer {
  id: string
  fullName: string
  role: string
  credits: number
  avatar: string
}

interface TeamPitchProps {
  match: MatchSummary
  players: PitchPlayer[]
  captainId: string
  viceCaptainId: string
  onPickCaptain?: (id: string) => void
  onPickVice?: (id: string) => void
}

const CRICKET_ORDER = [
  { role: 'WK', label: 'WICKET-KEEPER' },
  { role: 'BAT', label: 'BATTERS' },
  { role: 'AR', label: 'ALL-ROUNDERS' },
  { role: 'BOWL', label: 'BOWLERS' },
] as const

const FOOTBALL_ORDER = [
  { role: 'GK', label: 'GOALKEEPER' },
  { role: 'DEF', label: 'DEFENDERS' },
  { role: 'MID', label: 'MIDFIELDERS' },
  { role: 'FWD', label: 'FORWARDS' },
] as const

function shortName(fullName: string) {
  const parts = fullName.trim().split(/\s+/)
  if (parts.length === 1) return parts[0]
  return `${parts[0][0]}. ${parts[parts.length - 1]}`
}

export function TeamPitch({
  match,
  players,
  captainId,
  viceCaptainId,
  onPickCaptain,
  onPickVice,
}: TeamPitchProps) {
  const order = match.sportCode === 'FOOTBALL' ? FOOTBALL_ORDER : CRICKET_ORDER

  return (
    <div className="relative h-full min-h-[520px] overflow-hidden rounded-2xl">
      <img
        src="/images/cricket-pitch-field.jpg"
        alt=""
        className="absolute inset-0 h-full w-full object-cover"
      />
      <div className="absolute inset-0 bg-[linear-gradient(180deg,rgba(0,0,0,0.25),transparent_18%,transparent_82%,rgba(0,0,0,0.35))]" />

      <div className="relative z-10 flex h-full flex-col px-3 pb-4 pt-3">
        <p className="mb-2 text-center text-xs font-bold tracking-wide text-white drop-shadow">
          {match.homeTeamShortName} vs {match.awayTeamShortName}
        </p>

        <div className="flex flex-1 flex-col justify-between gap-3 py-2">
          {order.map((row) => {
            const rowPlayers = players.filter((p) => p.role === row.role)
            return (
              <div key={row.role} className="flex flex-col items-center gap-1.5">
                <p className="text-[10px] font-bold uppercase tracking-[0.14em] text-white/85 drop-shadow">
                  {row.label}
                </p>
                <div className="flex flex-wrap items-start justify-center gap-2">
                  {rowPlayers.length === 0 ? (
                    <div className="h-16 w-14 rounded-lg border border-dashed border-white/35 bg-black/10" />
                  ) : (
                    rowPlayers.map((p) => {
                      const isC = p.id === captainId
                      const isVc = p.id === viceCaptainId
                      return (
                        <button
                          key={p.id}
                          type="button"
                          title="Tap to set Captain, long-press for VC"
                          onClick={() => onPickCaptain?.(p.id)}
                          onContextMenu={(e) => {
                            e.preventDefault()
                            onPickVice?.(p.id)
                          }}
                          className="relative flex w-[68px] flex-col items-center"
                        >
                          {(isC || isVc) && (
                            <span className="absolute -right-0.5 -top-0.5 z-10 rounded bg-brand px-1 text-[9px] font-extrabold text-white">
                              {isC ? 'C' : 'VC'}
                            </span>
                          )}
                          <img
                            src={p.avatar}
                            alt=""
                            className="h-10 w-10 rounded-full border-2 border-white object-cover shadow"
                          />
                          <div className="mt-1 w-full rounded bg-white px-1 py-0.5 text-center shadow">
                            <p className="truncate text-[9px] font-bold leading-tight text-navy">
                              {shortName(p.fullName)}
                            </p>
                            <p className="text-[8px] font-semibold text-slate-500">{p.credits.toFixed(1)} Cr</p>
                          </div>
                        </button>
                      )
                    })
                  )}
                </div>
              </div>
            )
          })}
        </div>
        <p className="mt-1 text-center text-[9px] text-white/70">Tap player = Captain · Right-click = VC</p>
      </div>
    </div>
  )
}
