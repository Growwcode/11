import { Navigate, useRoutes } from 'react-router-dom'
import { AdminLayout } from '@/layouts/AdminLayout'
import { DashboardPage } from '@/pages/DashboardPage'
import { ModulePage } from '@/pages/ModulePage'
import { LoginPage } from '@/pages/LoginPage'
import { UsersPage } from '@/pages/UsersPage'
import { SportsPage } from '@/pages/SportsPage'
import { MatchesPage } from '@/pages/MatchesPage'
import { PlayersPage } from '@/pages/PlayersPage'
import { ContestsPage } from '@/pages/ContestsPage'
import { RequireAuth } from '@/components/RequireAuth'

export function AppRoutes() {
  return useRoutes([
    { path: '/login', element: <LoginPage /> },
    {
      path: '/',
      element: (
        <RequireAuth>
          <AdminLayout />
        </RequireAuth>
      ),
      children: [
        { index: true, element: <DashboardPage /> },
        { path: 'users', element: <UsersPage /> },
        { path: 'sports', element: <SportsPage /> },
        { path: 'matches', element: <MatchesPage /> },
        { path: 'players', element: <PlayersPage /> },
        { path: 'contests', element: <ContestsPage /> },
        { path: 'predictions', element: <ModulePage title="Predictions" description="Question builder, lock deadlines, evaluation, and audited corrections." /> },
        { path: 'challenges', element: <ModulePage title="Daily Challenges" description="Quiz builder, schedules, sponsors, streaks, and attempt limits." /> },
        { path: 'sponsors', element: <ModulePage title="Sponsors" description="Onboard sponsors, contracts, funding verification, and campaigns." /> },
        { path: 'rewards', element: <ModulePage title="Rewards" description="Inventory, eligibility, claims, fulfilment, and sponsor reports." /> },
        { path: 'reports', element: <ModulePage title="Reports" description="Engagement, contest, sponsor, and audit exports with permission checks." /> },
        { path: 'settings', element: <ModulePage title="Settings" description="Platform configuration, compliance toggles, and cash-prize kill switch." /> },
      ],
    },
    { path: '*', element: <Navigate to="/" replace /> },
  ])
}
