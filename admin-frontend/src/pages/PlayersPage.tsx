import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { fetchAdminPlayers, fetchAdminSports } from '@/services/sportsService'

export function PlayersPage() {
  const sportsQuery = useQuery({ queryKey: ['admin-sports'], queryFn: fetchAdminSports })
  const [sportId, setSportId] = useState('')
  const effectiveSportId = sportId || sportsQuery.data?.[0]?.id || ''
  const playersQuery = useQuery({
    queryKey: ['admin-players', effectiveSportId],
    queryFn: () => fetchAdminPlayers(effectiveSportId),
    enabled: Boolean(effectiveSportId),
  })

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h2 className="text-2xl font-extrabold text-navy">Players</h2>
          <p className="mt-1 text-sm text-muted">Credits, roles, and availability for fantasy squad selection.</p>
        </div>
        <select
          className="rounded-lg border border-[#d7deea] bg-white px-3 py-2 text-sm"
          value={effectiveSportId}
          onChange={(e) => setSportId(e.target.value)}
        >
          {sportsQuery.data?.map((sport) => (
            <option key={sport.id} value={sport.id}>
              {sport.name}
            </option>
          ))}
        </select>
      </div>

      <div className="overflow-hidden rounded-2xl border border-[#e2e8f0] bg-white">
        <table className="min-w-full text-left text-sm">
          <thead className="bg-surface text-muted">
            <tr>
              <th className="px-4 py-3 font-medium">Player</th>
              <th className="px-4 py-3 font-medium">Role</th>
              <th className="px-4 py-3 font-medium">Credits</th>
              <th className="px-4 py-3 font-medium">Availability</th>
            </tr>
          </thead>
          <tbody>
            {playersQuery.isLoading && (
              <tr>
                <td className="px-4 py-6 text-muted" colSpan={4}>Loading players…</td>
              </tr>
            )}
            {playersQuery.data?.items.map((player) => (
              <tr key={player.id} className="border-t border-[#eef2f7]">
                <td className="px-4 py-3 font-medium text-navy">{player.fullName}</td>
                <td className="px-4 py-3">{player.role}</td>
                <td className="px-4 py-3">{player.credits}</td>
                <td className="px-4 py-3">{player.available ? 'Available' : 'Unavailable'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
