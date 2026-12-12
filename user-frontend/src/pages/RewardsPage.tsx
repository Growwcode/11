import { Button } from '@/components/ui/Button'

const rewards = [
  {
    title: 'Premium Headphones',
    from: 'From Sponsored Contest',
    image: '/images/reward-headphones.jpg',
  },
  {
    title: 'Shopping Gift Card',
    from: 'From Daily Challenge',
    image: '/images/reward-giftcard.jpg',
  },
]

export function RewardsPage() {
  return (
    <div className="min-h-screen bg-surface">
      <div className="mx-auto max-w-3xl space-y-4 px-4 py-6">
        <h1 className="text-2xl font-extrabold text-navy">Rewards & Sponsors</h1>
        <p className="text-sm text-slate-500">
          Claim sponsor-funded merchandise & experiences. Cash redemption of points stays disabled until legal approval.
        </p>

        <div className="overflow-hidden rounded-2xl bg-gradient-to-r from-navy to-[#1e293b] p-5 text-white shadow-lg">
          <div className="flex items-center gap-4">
            <img src="/images/trophy-gold.jpg" alt="Trophy" className="h-20 w-20 rounded-xl object-cover" />
            <div className="flex-1">
              <p className="text-xs font-bold uppercase tracking-wide text-gold">You&apos;ve won!</p>
              <h2 className="mt-1 text-xl font-extrabold">Sponsor Reward Unlocked</h2>
              <p className="mt-1 text-xs text-white/70">Eligibility gated · admin approval required</p>
              <Button className="mt-3 bg-brand">Claim Now</Button>
            </div>
          </div>
        </div>

        <div className="space-y-3">
          {rewards.map((r) => (
            <div
              key={r.title}
              className="flex items-center gap-3 rounded-2xl bg-white p-3 shadow-sm ring-1 ring-[#e8edf5]"
            >
              <img src={r.image} alt={r.title} className="h-16 w-16 rounded-xl object-cover" />
              <div className="min-w-0 flex-1">
                <p className="text-sm font-extrabold text-navy">{r.title}</p>
                <p className="text-xs text-slate-500">{r.from}</p>
              </div>
              <Button variant="secondary" className="text-xs">
                Claim
              </Button>
            </div>
          ))}
        </div>

        <div className="rounded-2xl bg-white p-4 shadow-sm ring-1 ring-[#e8edf5]">
          <p className="mb-2 text-xs font-bold uppercase tracking-wide text-slate-400">Our sponsors</p>
          <img src="/images/sponsor-strip.jpg" alt="Sponsors" className="h-12 w-full object-contain" />
        </div>
      </div>
    </div>
  )
}
