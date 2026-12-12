import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { fetchAdminSports, syncSport } from '@/services/sportsService'

export function SportsPage() {
  const queryClient = useQueryClient()
  const sportsQuery = useQuery({ queryKey: ['admin-sports'], queryFn: fetchAdminSports })
  const syncMutation = useMutation({
    mutationFn: syncSport,
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['admin-sports'] })
      void queryClient.invalidateQueries({ queryKey: ['admin-matches'] })
      void queryClient.invalidateQueries({ queryKey: ['admin-players'] })
    },
  })

  return (
    <div className="space-y-4">
      <div>
        <h2 className="text-2xl font-extrabold text-navy">Sports</h2>
        <p className="mt-1 text-sm text-muted">
          Enable sports and sync fixture/player data from the configured provider adapter.
        </p>
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        {sportsQuery.data?.map((sport) => (
          <div key={sport.id} className="rounded-2xl border border-[#e2e8f0] bg-white p-5">
            <div className="flex items-start justify-between gap-3">
              <div>
                <h3 className="text-lg font-bold text-navy">{sport.name}</h3>
                <p className="text-xs font-semibold uppercase tracking-wide text-electric">{sport.code}</p>
              </div>
              <span className={`rounded-full px-2 py-1 text-xs font-semibold ${sport.enabled ? 'bg-[#e8f8f0] text-success' : 'bg-[#fdecee] text-danger'}`}>
                {sport.enabled ? 'Enabled' : 'Disabled'}
              </span>
            </div>
            <p className="mt-3 text-sm text-muted">{sport.description}</p>
            <p className="mt-3 text-xs text-muted">Roles: {sport.playerRoles.join(', ')}</p>
            <button
              type="button"
              className="mt-4 rounded-lg bg-electric px-3 py-2 text-sm font-semibold text-white hover:bg-[#2b67db] disabled:opacity-60"
              disabled={syncMutation.isPending}
              onClick={() => syncMutation.mutate(sport.code)}
            >
              {syncMutation.isPending ? 'Syncing…' : 'Sync provider data'}
            </button>
          </div>
        ))}
      </div>

      {syncMutation.isSuccess && (
        <p className="text-sm text-success">
          Sync completed via {(syncMutation.data?.provider as string) ?? 'provider'}.
        </p>
      )}
      {syncMutation.isError && <p className="text-sm text-danger">Sync failed. Check admin permissions and API logs.</p>}
    </div>
  )
}
