import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { approveMatch, fetchAdminMatches, publishMatch, updateMatchStatus } from '@/services/sportsService'

export function MatchesPage() {
  const queryClient = useQueryClient()
  const matchesQuery = useQuery({ queryKey: ['admin-matches'], queryFn: fetchAdminMatches })

  const refresh = () => void queryClient.invalidateQueries({ queryKey: ['admin-matches'] })

  const approveMutation = useMutation({ mutationFn: approveMatch, onSuccess: refresh })
  const publishMutation = useMutation({ mutationFn: publishMatch, onSuccess: refresh })
  const statusMutation = useMutation({
    mutationFn: ({ id, status }: { id: string; status: string }) => updateMatchStatus(id, status),
    onSuccess: refresh,
  })

  return (
    <div className="space-y-4">
      <div>
        <h2 className="text-2xl font-extrabold text-navy">Matches</h2>
        <p className="mt-1 text-sm text-muted">
          Manage schedule, legal approval, publish state, and match status. Completed results are version-guarded.
        </p>
      </div>

      <div className="overflow-x-auto rounded-2xl border border-[#e2e8f0] bg-white">
        <table className="min-w-full text-left text-sm">
          <thead className="bg-surface text-muted">
            <tr>
              <th className="px-4 py-3 font-medium">Fixture</th>
              <th className="px-4 py-3 font-medium">When</th>
              <th className="px-4 py-3 font-medium">Status</th>
              <th className="px-4 py-3 font-medium">Legal</th>
              <th className="px-4 py-3 font-medium">Actions</th>
            </tr>
          </thead>
          <tbody>
            {matchesQuery.isLoading && (
              <tr>
                <td className="px-4 py-6 text-muted" colSpan={5}>Loading matches…</td>
              </tr>
            )}
            {matchesQuery.data?.items.map((match) => (
              <tr key={match.id} className="border-t border-[#eef2f7]">
                <td className="px-4 py-3">
                  <p className="font-semibold text-navy">
                    {match.homeTeamShortName} vs {match.awayTeamShortName}
                  </p>
                  <p className="text-xs text-muted">
                    {match.sportCode} · {match.competitionName}
                  </p>
                </td>
                <td className="px-4 py-3 text-muted">
                  {new Date(match.startTime).toLocaleString('en-IN', { timeZone: 'Asia/Kolkata' })}
                </td>
                <td className="px-4 py-3">{match.status}</td>
                <td className="px-4 py-3">
                  <span className="text-xs font-semibold">{match.legalApprovalStatus}</span>
                  <p className="text-xs text-muted">{match.published ? 'Published' : 'Unpublished'}</p>
                </td>
                <td className="px-4 py-3">
                  <div className="flex flex-wrap gap-2">
                    <button
                      type="button"
                      className="rounded-md border border-[#d7deea] px-2 py-1 text-xs font-semibold"
                      onClick={() => approveMutation.mutate(match.id)}
                    >
                      Approve
                    </button>
                    <button
                      type="button"
                      className="rounded-md border border-[#d7deea] px-2 py-1 text-xs font-semibold"
                      onClick={() => publishMutation.mutate(match.id)}
                    >
                      Publish
                    </button>
                    <button
                      type="button"
                      className="rounded-md border border-[#d7deea] px-2 py-1 text-xs font-semibold"
                      onClick={() => statusMutation.mutate({ id: match.id, status: 'LIVE' })}
                    >
                      Set LIVE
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
