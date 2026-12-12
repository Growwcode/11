import { useQuery } from '@tanstack/react-query'
import { Activity, Database, Server } from 'lucide-react'
import { fetchPlatformHealth } from '@/services/platformService'

export function DashboardPage() {
  const healthQuery = useQuery({
    queryKey: ['admin-platform-health'],
    queryFn: fetchPlatformHealth,
  })

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-extrabold text-navy">Dashboard</h2>
        <p className="mt-1 text-sm text-muted">
          Analytics widgets for users, contests, sponsors, and rewards will connect in Phase 8.
        </p>
      </div>

      <div className="grid gap-4 md:grid-cols-3">
        <div className="rounded-2xl border border-[#e2e8f0] bg-white p-5">
          <div className="mb-3 flex items-center gap-2 text-navy">
            <Server size={18} className="text-electric" />
            <h3 className="font-semibold">API</h3>
          </div>
          {healthQuery.isLoading && <p className="text-sm text-muted">Checking…</p>}
          {healthQuery.isError && <p className="text-sm text-danger">Backend offline</p>}
          {healthQuery.data && (
            <p className="text-sm">
              <span className="font-semibold text-success">{healthQuery.data.status}</span>
              <span className="text-muted"> · {healthQuery.data.version}</span>
            </p>
          )}
        </div>

        <div className="rounded-2xl border border-[#e2e8f0] bg-white p-5">
          <div className="mb-3 flex items-center gap-2 text-navy">
            <Database size={18} className="text-electric" />
            <h3 className="font-semibold">MongoDB</h3>
          </div>
          <p className="text-sm font-semibold">
            {healthQuery.data?.mongodb ?? '—'}
          </p>
        </div>

        <div className="rounded-2xl border border-[#e2e8f0] bg-white p-5">
          <div className="mb-3 flex items-center gap-2 text-navy">
            <Activity size={18} className="text-electric" />
            <h3 className="font-semibold">Redis</h3>
          </div>
          <p className="text-sm font-semibold">
            {healthQuery.data?.redis ?? '—'}
          </p>
        </div>
      </div>

      <div className="rounded-2xl border border-[#e2e8f0] bg-white p-5">
        <h3 className="font-heading text-lg font-bold text-navy">Admin modules ready for wiring</h3>
        <p className="mt-2 text-sm text-muted">
          Users, sports, matches, contests, predictions, challenges, sponsors, campaigns, rewards,
          reports, notifications, and settings routes are scaffolded. RBAC and CRUD land from Phase 2 onward.
        </p>
      </div>
    </div>
  )
}
