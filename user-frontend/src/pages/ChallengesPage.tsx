import { Link } from 'react-router-dom'
import { Gift, Shirt, Target, Trophy } from 'lucide-react'

const challenges = [
  {
    title: 'Create 1 Fantasy Team',
    progress: '0/1',
    points: 50,
    icon: Shirt,
    to: '/matches',
  },
  {
    title: 'Make 3 Match Predictions',
    progress: '0/3',
    points: 30,
    icon: Target,
    to: '/predictions',
  },
  {
    title: 'Play in a Sponsored Contest',
    progress: '0/1',
    points: 40,
    icon: Trophy,
    to: '/fantasy',
  },
  {
    title: 'Visit a Sponsor Page',
    progress: '0/1',
    points: 20,
    icon: Gift,
    to: '/rewards',
  },
]

export function ChallengesPage() {
  return (
    <div className="min-h-screen bg-surface">
      <div className="mx-auto max-w-3xl px-4 py-6">
        <h1 className="text-2xl font-extrabold text-navy">Daily Challenges</h1>
        <p className="mt-1 text-sm text-slate-500">Complete tasks for bonus ranking points — non-redeemable.</p>

        <div className="mt-5 space-y-3">
          {challenges.map((c) => (
            <Link
              key={c.title}
              to={c.to}
              className="flex items-center gap-3 rounded-2xl bg-white p-4 shadow-sm ring-1 ring-[#e8edf5] transition hover:-translate-y-0.5"
            >
              <div className="flex h-11 w-11 items-center justify-center rounded-full bg-[#fff1f2] text-brand">
                <c.icon size={18} />
              </div>
              <div className="min-w-0 flex-1">
                <p className="text-sm font-extrabold text-navy">{c.title}</p>
                <p className="text-xs text-slate-500">{c.progress}</p>
              </div>
              <span className="rounded-full bg-navy px-2.5 py-1 text-[11px] font-extrabold text-white">
                +{c.points} pts
              </span>
            </Link>
          ))}
        </div>
      </div>
    </div>
  )
}
