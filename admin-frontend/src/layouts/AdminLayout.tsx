import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import {
  LayoutDashboard,
  Users,
  Trophy,
  CalendarDays,
  UserRound,
  Target,
  Sparkles,
  Building2,
  Gift,
  BarChart3,
  Settings,
  Shield,
} from 'lucide-react'
import { logout } from '@/services/authService'
import { useAuthStore } from '@/store/authStore'

const links = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/users', label: 'Users', icon: Users },
  { to: '/sports', label: 'Sports', icon: Trophy },
  { to: '/matches', label: 'Matches', icon: CalendarDays },
  { to: '/players', label: 'Players', icon: UserRound },
  { to: '/contests', label: 'Contests', icon: Shield },
  { to: '/predictions', label: 'Predictions', icon: Target },
  { to: '/challenges', label: 'Challenges', icon: Sparkles },
  { to: '/sponsors', label: 'Sponsors', icon: Building2 },
  { to: '/rewards', label: 'Rewards', icon: Gift },
  { to: '/reports', label: 'Reports', icon: BarChart3 },
  { to: '/settings', label: 'Settings', icon: Settings },
]

export function AdminLayout() {
  const admin = useAuthStore((s) => s.admin)
  const clearSession = useAuthStore((s) => s.clearSession)
  const navigate = useNavigate()

  async function onLogout() {
    try {
      await logout()
    } catch {
      // ignore
    }
    clearSession()
    navigate('/login')
  }

  return (
    <div className="flex min-h-screen bg-surface">
      <aside className="hidden w-64 shrink-0 border-r border-[#e2e8f0] bg-navy text-white lg:flex lg:flex-col">
        <div className="border-b border-white/10 px-5 py-5">
          <p className="font-heading text-lg font-extrabold tracking-wide">PLAYNOVA</p>
          <p className="text-xs text-white/60">Admin Console</p>
        </div>
        <nav className="flex-1 space-y-1 overflow-y-auto px-3 py-4">
          {links.map((link) => (
            <NavLink
              key={link.to}
              to={link.to}
              end={link.to === '/'}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${
                  isActive ? 'bg-electric text-white' : 'text-white/70 hover:bg-white/10 hover:text-white'
                }`
              }
            >
              <link.icon size={16} />
              {link.label}
            </NavLink>
          ))}
        </nav>
        <div className="border-t border-white/10 p-4">
          <p className="truncate text-sm font-medium">{admin?.fullName || admin?.email}</p>
          <p className="truncate text-xs text-white/50">{admin?.roles?.join(', ')}</p>
          <button
            type="button"
            onClick={() => void onLogout()}
            className="mt-3 text-xs font-semibold text-gold hover:underline"
          >
            Logout
          </button>
        </div>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="flex h-16 items-center justify-between border-b border-[#e2e8f0] bg-white px-4 md:px-6">
          <div>
            <h1 className="font-heading text-lg font-bold text-navy">Operations</h1>
            <p className="text-xs text-muted">RBAC enforced · cash prizes disabled · legal gates on</p>
          </div>
          <div className="rounded-full bg-[#eef3fb] px-3 py-1 text-xs font-semibold text-electric">
            Phase 2 Auth
          </div>
        </header>
        <main className="flex-1 p-4 md:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
