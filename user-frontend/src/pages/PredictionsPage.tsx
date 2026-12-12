import { useMemo, useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Button } from '@/components/ui/Button'
import { fetchFeaturedMatches } from '@/services/sportsService'

type Mode = 'match' | 'tournament'

export function PredictionsPage() {
  const [mode, setMode] = useState<Mode>('match')
  const [winner, setWinner] = useState('')
  const [margin, setMargin] = useState('')
  const [submitted, setSubmitted] = useState(false)
  const matchesQuery = useQuery({ queryKey: ['featured-matches'], queryFn: fetchFeaturedMatches })
  const match = matchesQuery.data?.[0]

  const margins = useMemo(
    () =>
      match?.sportCode === 'FOOTBALL'
        ? ['1 goal', '2 goals', '3+ goals']
        : ['1-10 runs', '11-30 runs', '31+ runs'],
    [match?.sportCode],
  )

  return (
    <div className="min-h-screen bg-surface">
      <div className="mx-auto max-w-3xl px-4 py-6">
        <h1 className="text-2xl font-extrabold text-navy">Match Predictions</h1>
        <p className="mt-1 text-sm text-slate-500">Earn accuracy points — never odds or stakes.</p>

        <div className="mt-4 flex gap-2 rounded-xl bg-white p-1 ring-1 ring-[#e5e7eb]">
          {(
            [
              ['match', 'Match Predictions'],
              ['tournament', 'Tournament Picks'],
            ] as const
          ).map(([key, label]) => (
            <button
              key={key}
              type="button"
              onClick={() => setMode(key)}
              className={`flex-1 rounded-lg px-3 py-2 text-xs font-bold ${
                mode === key ? 'bg-brand text-white' : 'text-slate-600'
              }`}
            >
              {label}
            </button>
          ))}
        </div>

        <div className="mt-4 rounded-2xl bg-white p-5 shadow-sm ring-1 ring-[#e8edf5]">
          {match ? (
            <>
              <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">{match.competitionName}</p>
              <h2 className="mt-1 text-lg font-extrabold text-navy">
                {match.homeTeamShortName} vs {match.awayTeamShortName}
              </h2>

              {mode === 'match' ? (
                <div className="mt-5 space-y-5">
                  <div>
                    <p className="mb-2 text-sm font-bold text-navy">Who will win the match?</p>
                    <div className="grid grid-cols-2 gap-2">
                      {[match.homeTeamShortName, match.awayTeamShortName].map((team) => (
                        <button
                          key={team}
                          type="button"
                          onClick={() => setWinner(team)}
                          className={`rounded-xl border px-3 py-3 text-sm font-bold ${
                            winner === team ? 'border-brand bg-[#fff1f2] text-brand' : 'border-[#e5e7eb] text-navy'
                          }`}
                        >
                          {team}
                        </button>
                      ))}
                    </div>
                  </div>

                  <div>
                    <p className="mb-2 text-sm font-bold text-navy">Margin of victory?</p>
                    <div className="grid gap-2">
                      {margins.map((m) => (
                        <button
                          key={m}
                          type="button"
                          onClick={() => setMargin(m)}
                          className={`rounded-xl border px-3 py-3 text-left text-sm font-semibold ${
                            margin === m ? 'border-brand bg-[#fff1f2] text-brand' : 'border-[#e5e7eb] text-navy'
                          }`}
                        >
                          {m}
                        </button>
                      ))}
                    </div>
                  </div>
                </div>
              ) : (
                <p className="mt-4 text-sm text-slate-500">
                  Tournament picks unlock in Phase 5 with full prediction APIs. Match predictions UI is ready now.
                </p>
              )}

              <Button
                className="mt-6 w-full"
                disabled={!winner || !margin || mode !== 'match'}
                onClick={() => setSubmitted(true)}
              >
                Submit Prediction
              </Button>
              {submitted && (
                <p className="mt-3 text-sm text-success">
                  Prediction saved locally for UX preview. Backend scoring lands in Phase 5.
                </p>
              )}
            </>
          ) : (
            <p className="text-sm text-slate-500">Loading fixtures…</p>
          )}
        </div>
      </div>
    </div>
  )
}
