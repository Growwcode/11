import { Navigate, useRoutes } from 'react-router-dom'
import { MainLayout } from '@/layouts/MainLayout'
import { HomePage } from '@/pages/HomePage'
import { PlaceholderPage } from '@/pages/PlaceholderPage'
import { AuthPage } from '@/pages/AuthPage'
import { DashboardPage } from '@/pages/DashboardPage'
import { MatchesPage } from '@/pages/MatchesPage'
import { MatchDetailPage } from '@/pages/MatchDetailPage'
import { FantasyArenaPage } from '@/pages/FantasyArenaPage'
import { ContestLeaderboardPage } from '@/pages/ContestLeaderboardPage'
import { PredictionsPage } from '@/pages/PredictionsPage'
import { ChallengesPage } from '@/pages/ChallengesPage'
import { LeaderboardPage } from '@/pages/LeaderboardPage'
import { RewardsPage } from '@/pages/RewardsPage'
import { RequireAuth } from '@/components/RequireAuth'

export function AppRoutes() {
  return useRoutes([
    {
      path: '/',
      element: <MainLayout />,
      children: [
        { index: true, element: <HomePage /> },
        { path: 'auth', element: <AuthPage /> },
        { path: 'matches', element: <MatchesPage /> },
        { path: 'matches/:id', element: <MatchDetailPage /> },
        {
          path: 'dashboard',
          element: (
            <RequireAuth>
              <DashboardPage />
            </RequireAuth>
          ),
        },
        { path: 'fantasy', element: <FantasyArenaPage /> },
        { path: 'contests/:id', element: <ContestLeaderboardPage /> },
        { path: 'predictions', element: <PredictionsPage /> },
        { path: 'challenges', element: <ChallengesPage /> },
        { path: 'leaderboard', element: <LeaderboardPage /> },
        { path: 'rewards', element: <RewardsPage /> },
        {
          path: 'legal/terms',
          element: (
            <PlaceholderPage
              title="Terms & Conditions"
              description="Legal copy and consent flows will be wired with counsel-approved content."
            />
          ),
        },
        {
          path: 'legal/privacy',
          element: (
            <PlaceholderPage
              title="Privacy Policy"
              description="Data protection and retention policies will be published here."
            />
          ),
        },
        {
          path: 'support',
          element: (
            <PlaceholderPage
              title="Support"
              description="Grievance and support contact channels will be configured by administrators."
            />
          ),
        },
      ],
    },
    { path: '*', element: <Navigate to="/" replace /> },
  ])
}
