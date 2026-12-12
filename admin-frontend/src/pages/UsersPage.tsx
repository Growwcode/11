import { useQuery } from '@tanstack/react-query'
import { fetchUsers } from '@/services/authService'

export function UsersPage() {
  const usersQuery = useQuery({ queryKey: ['admin-users'], queryFn: fetchUsers })

  return (
    <div className="space-y-4">
      <div>
        <h2 className="text-2xl font-extrabold text-navy">Users</h2>
        <p className="mt-1 text-sm text-muted">
          Player accounts registered via mobile OTP. Suspension and audit tools expand in later phases.
        </p>
      </div>

      <div className="overflow-hidden rounded-2xl border border-[#e2e8f0] bg-white">
        <table className="min-w-full text-left text-sm">
          <thead className="bg-surface text-muted">
            <tr>
              <th className="px-4 py-3 font-medium">Name</th>
              <th className="px-4 py-3 font-medium">Mobile</th>
              <th className="px-4 py-3 font-medium">Email</th>
              <th className="px-4 py-3 font-medium">Status</th>
            </tr>
          </thead>
          <tbody>
            {usersQuery.isLoading && (
              <tr>
                <td className="px-4 py-6 text-muted" colSpan={4}>
                  Loading users…
                </td>
              </tr>
            )}
            {usersQuery.data?.items.length === 0 && (
              <tr>
                <td className="px-4 py-6 text-muted" colSpan={4}>
                  No users yet. Register from the PLAYNOVA user website.
                </td>
              </tr>
            )}
            {usersQuery.data?.items.map((user) => (
              <tr key={user.id} className="border-t border-[#eef2f7]">
                <td className="px-4 py-3 font-medium text-navy">{user.fullName || '—'}</td>
                <td className="px-4 py-3">{user.mobile}</td>
                <td className="px-4 py-3">{user.email || '—'}</td>
                <td className="px-4 py-3">
                  <span className="rounded-full bg-[#e8f8f0] px-2 py-1 text-xs font-semibold text-success">
                    {user.status}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
