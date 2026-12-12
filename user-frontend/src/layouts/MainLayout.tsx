import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { Trophy, User } from 'lucide-react'
import { useAuthStore } from '@/store/authStore'

const topNav = [
  { to: '/', label: 'Home', end: true },
  { to: '/matches', label: 'Fantasy' },
  { to: '/predictions', label: 'Predictions' },
  { to: '/challenges', label: 'Challenges' },
  { to: '/rewards', label: 'Rewards' },
]

export function MainLayout() {
  const accessToken = useAuthStore((s) => s.accessToken)
  const navigate = useNavigate()
  const location = useLocation()
  const isLanding = location.pathname === '/'
  const hideChrome = location.pathname.startsWith('/fantasy')

  return (
    <div className={`min-h-screen ${isLanding ? 'bg-navy text-white' : 'bg-surface text-ink'}`}>
      {!hideChrome && (
      <header
        className={`sticky top-0 z-40 border-b ${
          isLanding ? 'border-white/10 bg-navy/90 backdrop-blur' : 'border-[#e5e7eb] bg-white/95 backdrop-blur'
        }`}
      >
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between gap-3 px-4">
          <Link to="/" className="flex items-center gap-2">
            <span className="flex h-8 w-8 items-center justify-center rounded-full bg-brand text-white">
              <Trophy size={15} />
            </span>
            <span className={`text-sm font-extrabold tracking-[0.14em] ${isLanding ? 'text-white' : 'text-navy'}`}>
              PLAYNOVA
            </span>
          </Link>

          <nav className="hidden items-center gap-5 md:flex">
            {topNav.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) =>
                  `text-sm font-semibold transition ${
                    isActive
                      ? 'text-brand'
                      : isLanding
                        ? 'text-white/70 hover:text-white'
                        : 'text-slate-500 hover:text-navy'
                  }`
                }
              >
                {item.label}
              </NavLink>
            ))}
          </nav>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => navigate(accessToken ? '/dashboard' : '/auth')}
              className={`flex h-8 w-8 items-center justify-center rounded-full ${
                isLanding ? 'bg-white/10 text-white' : 'bg-slate-100 text-navy'
              }`}
              aria-label="Profile"
            >
              <User size={15} />
            </button>
            {!accessToken && (
              <button
                type="button"
                onClick={() => navigate('/auth')}
                className="hidden rounded-lg bg-brand px-3 py-1.5 text-xs font-bold text-white sm:inline-flex"
              >
                Play Now
              </button>
            )}
          </div>
        </div>

        <div className="flex gap-1 overflow-x-auto border-t border-black/5 px-2 py-1 md:hidden scrollbar-none">
          {topNav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) =>
                `shrink-0 rounded-full px-3 py-1.5 text-xs font-bold ${
                  isActive
                    ? 'bg-brand text-white'
                    : isLanding
                      ? 'text-white/70'
                      : 'bg-slate-100 text-slate-600'
                }`
              }
            >
              {item.label}
            </NavLink>
          ))}
        </div>
      </header>
      )}

      <main>
        <Outlet />
      </main>
    </div>
  )
}
