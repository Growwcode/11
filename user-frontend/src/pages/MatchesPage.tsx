import { useMemo, useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { MatchCard } from '@/components/MatchCard'
import { SportsTabs } from '@/components/SportsTabs'
import { isCompleted, isLive, isUpcoming } from '@/lib/matchTime'
import { fetchMatches } from '@/services/sportsService'

type Tab = 'all' | 'upcoming' | 'live' | 'completed'

export function MatchesPage() {
  const [sportId, setSportId] = useState('')
  const [tab, setTab] = useState<Tab>('all')
  const matchesQuery = useQuery({
    queryKey: ['matches', sportId],
    queryFn: () => fetchMatches(sportId ? { sportId } : undefined),
  })

  const items = matchesQuery.data?.items ?? []
  const filtered = useMemo(() => {
    if (tab === 'live') return items.filter((m) => isLive(m.status))
    if (tab === 'completed') return items.filter((m) => isCompleted(m.status))
    if (tab === 'upcoming') return items.filter((m) => isUpcoming(m.status, m.startTime))
    return items
  }, [items, tab])

  return (
    <div className="min-h-screen bg-surface">
      <div className="border-b border-[#e5e7eb] bg-white">
        <div className="mx-auto max-w-6xl">
          <SportsTabs value={sportId} onChange={setSportId} />
        </div>
      </div>

      <div className="mx-auto max-w-6xl px-4 py-5">
        <div className="mb-4 flex flex-wrap items-end justify-between gap-3">
          <div>
            <h1 className="text-2xl font-extrabold text-navy">Fantasy Matches</h1>
            <p className="mt-1 text-sm text-slate-500">Pick a fixture, create your XI, join free sponsor contests.</p>
          </div>
          <div className="flex flex-wrap gap-2">
            {(
              [
                ['all', 'All Matches'],
                ['upcoming', 'Upcoming'],
                ['live', 'Live'],
                ['completed', 'Completed'],
              ] as const
            ).map(([key, label]) => (
              <button
                key={key}
                type="button"
                onClick={() => setTab(key)}
                className={`rounded-full px-3 py-1.5 text-xs font-bold ${
                  tab === key ? 'bg-brand text-white' : 'bg-white text-slate-600 ring-1 ring-[#e5e7eb]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>
        </div>

        {matchesQuery.isLoading && <p className="text-sm text-slate-500">Loading matches…</p>}
        {matchesQuery.isError && <p className="text-sm text-danger">Could not load matches.</p>}

        <div className="grid gap-4 md:grid-cols-2">
          {filtered.map((match) => (
            <MatchCard key={match.id} match={match} />
          ))}
        </div>

        {!matchesQuery.isLoading && filtered.length === 0 && (
          <div className="rounded-2xl bg-white px-4 py-10 text-center text-sm text-slate-500 shadow-sm">
            No matches for this filter.
          </div>
        )}
      </div>
    </div>
  )
}
