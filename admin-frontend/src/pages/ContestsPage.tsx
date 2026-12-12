import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { approveContest, createContest, fetchAdminContests, publishContest } from '@/services/contestService'
import { fetchAdminMatches } from '@/services/sportsService'

export function ContestsPage() {
  const queryClient = useQueryClient()
  const contestsQuery = useQuery({ queryKey: ['admin-contests'], queryFn: fetchAdminContests })
  const matchesQuery = useQuery({ queryKey: ['admin-matches'], queryFn: fetchAdminMatches })
  const [matchId, setMatchId] = useState('')
  const [name, setName] = useState('Free Mega Contest')
  const [type, setType] = useState('MEGA')
  const [limit, setLimit] = useState(1000)
  const [error, setError] = useState<string | null>(null)

  const refresh = () => void queryClient.invalidateQueries({ queryKey: ['admin-contests'] })

  const createMutation = useMutation({
    mutationFn: () =>
      createContest({
        matchId: matchId || matchesQuery.data?.items[0]?.id || '',
        name,
        type,
        participantLimit: limit,
        rewardDescription: 'Sponsor-funded promotional rewards only',
        rules: 'Free entry. No deposits. Points are non-redeemable.',
      }),
    onSuccess: () => {
      setError(null)
      refresh()
    },
    onError: () => setError('Could not create contest'),
  })

  const approveMutation = useMutation({ mutationFn: approveContest, onSuccess: refresh })
  const publishMutation = useMutation({ mutationFn: publishContest, onSuccess: refresh })

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-extrabold text-navy">Contests</h2>
        <p className="mt-1 text-sm text-muted">
          Free fantasy contests only. Entry fee is forced to zero. Head-to-Head stays blocked pending legal approval.
        </p>
      </div>

      <div className="rounded-2xl border border-[#e2e8f0] bg-white p-5">
        <h3 className="font-bold text-navy">Create free contest</h3>
        <div className="mt-4 grid gap-3 md:grid-cols-2">
          <select
            className="rounded-lg border border-[#d7deea] px-3 py-2 text-sm"
            value={matchId || matchesQuery.data?.items[0]?.id || ''}
            onChange={(e) => setMatchId(e.target.value)}
          >
            {matchesQuery.data?.items.map((match) => (
              <option key={match.id} value={match.id}>
                {match.homeTeamShortName} vs {match.awayTeamShortName}
              </option>
            ))}
          </select>
          <input
            className="rounded-lg border border-[#d7deea] px-3 py-2 text-sm"
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="Contest name"
          />
          <select
            className="rounded-lg border border-[#d7deea] px-3 py-2 text-sm"
            value={type}
            onChange={(e) => setType(e.target.value)}
          >
            <option value="MEGA">Mega Contest</option>
            <option value="SMALL_LEAGUE">Small League</option>
            <option value="SPONSORED">Sponsored Contest</option>
            <option value="SPECIAL_TOURNAMENT">Special Tournament</option>
          </select>
          <input
            type="number"
            className="rounded-lg border border-[#d7deea] px-3 py-2 text-sm"
            value={limit}
            onChange={(e) => setLimit(Number(e.target.value))}
            min={2}
          />
        </div>
        <button
          type="button"
          className="mt-4 rounded-lg bg-electric px-4 py-2 text-sm font-semibold text-white"
          onClick={() => createMutation.mutate()}
        >
          Create (₹0 entry)
        </button>
        {error && <p className="mt-2 text-sm text-danger">{error}</p>}
      </div>

      <div className="overflow-x-auto rounded-2xl border border-[#e2e8f0] bg-white">
        <table className="min-w-full text-left text-sm">
          <thead className="bg-surface text-muted">
            <tr>
              <th className="px-4 py-3 font-medium">Contest</th>
              <th className="px-4 py-3 font-medium">Type</th>
              <th className="px-4 py-3 font-medium">Players</th>
              <th className="px-4 py-3 font-medium">Fee</th>
              <th className="px-4 py-3 font-medium">Status</th>
              <th className="px-4 py-3 font-medium">Actions</th>
            </tr>
          </thead>
          <tbody>
            {contestsQuery.data?.map((contest) => (
              <tr key={contest.id} className="border-t border-[#eef2f7]">
                <td className="px-4 py-3 font-medium text-navy">{contest.name}</td>
                <td className="px-4 py-3">{contest.type}</td>
                <td className="px-4 py-3">
                  {contest.participantCount}/{contest.participantLimit}
                </td>
                <td className="px-4 py-3">₹{contest.entryFee}</td>
                <td className="px-4 py-3">
                  <p>{contest.status}</p>
                  <p className="text-xs text-muted">{contest.legalApprovalStatus}</p>
                </td>
                <td className="px-4 py-3">
                  <div className="flex flex-wrap gap-2">
                    <button
                      type="button"
                      className="rounded-md border border-[#d7deea] px-2 py-1 text-xs font-semibold"
                      onClick={() => approveMutation.mutate(contest.id)}
                    >
                      Approve
                    </button>
                    <button
                      type="button"
                      className="rounded-md border border-[#d7deea] px-2 py-1 text-xs font-semibold"
                      onClick={() => publishMutation.mutate(contest.id)}
                    >
                      Publish
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
