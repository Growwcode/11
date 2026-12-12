import { Link, useNavigate } from 'react-router-dom'
import { Gift, Sparkles, Target, Trophy } from 'lucide-react'

const features = [
  { title: 'Fantasy Teams', desc: 'Build your XI & pick C/VC', icon: Trophy },
  { title: 'Predictions', desc: 'Call winners & margins', icon: Target },
  { title: 'Daily Challenges', desc: 'Streaks & bonus points', icon: Sparkles },
  { title: 'Win Rewards', desc: 'Sponsor products & prizes', icon: Gift },
]

export function HomePage() {
  const navigate = useNavigate()

  return (
    <div className="bg-navy text-white">
      <section className="relative overflow-hidden">
        <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(circle_at_20%_20%,rgba(225,29,46,0.28),transparent_40%),radial-gradient(circle_at_80%_10%,rgba(59,130,246,0.18),transparent_35%)]" />
        <div className="relative mx-auto grid max-w-6xl items-center gap-8 px-4 pb-10 pt-10 md:grid-cols-2 md:pb-16 md:pt-14">
          <div className="pn-rise order-2 md:order-1">
            <p className="mb-3 text-xs font-bold uppercase tracking-[0.22em] text-brand">Sponsor-funded · Free to play</p>
            <h1 className="text-3xl font-extrabold leading-tight md:text-5xl">
              Play Sports. Make Teams. Predict. Complete Challenges. Win Rewards!
            </h1>
            <p className="mt-4 max-w-xl text-sm text-white/70 md:text-base">
              A sponsor-funded fantasy & predictions platform for sports fans across India. No deposits. No betting.
              Pure competition.
            </p>
            <button
              type="button"
              onClick={() => navigate('/matches')}
              className="pn-shine relative mt-7 overflow-hidden rounded-xl bg-brand px-6 py-3 text-sm font-extrabold text-white shadow-[0_10px_30px_rgba(225,29,46,0.35)]"
            >
              Play Now — It&apos;s Free!
            </button>
          </div>

          <div className="pn-rise order-1 md:order-2" style={{ animationDelay: '80ms' }}>
            <img
              src="/images/hero-athletes.jpg"
              alt="PLAYNOVA athletes"
              className="mx-auto w-full max-w-xl rounded-2xl object-cover shadow-[0_20px_60px_rgba(0,0,0,0.45)] ring-1 ring-white/10"
            />
          </div>
        </div>
      </section>

      <section className="border-t border-white/10 bg-navy-2">
        <div className="mx-auto grid max-w-6xl gap-4 px-4 py-10 sm:grid-cols-2 lg:grid-cols-4">
          {features.map((f, i) => (
            <div
              key={f.title}
              className="pn-rise rounded-2xl border border-white/10 bg-panel p-5"
              style={{ animationDelay: `${i * 60}ms` }}
            >
              <div className="mb-3 flex h-11 w-11 items-center justify-center rounded-full bg-brand/20 text-brand">
                <f.icon size={20} />
              </div>
              <h3 className="text-base font-extrabold">{f.title}</h3>
              <p className="mt-1 text-xs text-white/60">{f.desc}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="bg-white py-6">
        <div className="mx-auto max-w-6xl px-4">
          <p className="mb-3 text-center text-[11px] font-bold uppercase tracking-[0.2em] text-slate-400">
            Powered by sponsors
          </p>
          <img
            src="/images/sponsor-strip.jpg"
            alt="Sponsor partners"
            className="mx-auto h-14 w-full max-w-4xl object-contain opacity-90"
          />
        </div>
      </section>

      <section className="bg-navy px-4 py-10">
        <div className="mx-auto flex max-w-6xl flex-col items-start justify-between gap-4 rounded-2xl border border-white/10 bg-gradient-to-r from-panel to-navy-2 p-6 md:flex-row md:items-center">
          <div>
            <h2 className="text-xl font-extrabold">Ready to build your first XI?</h2>
            <p className="mt-1 text-sm text-white/65">Join free sponsor contests. Points are for ranking only.</p>
          </div>
          <Link
            to="/matches"
            className="rounded-xl bg-brand px-5 py-3 text-sm font-extrabold text-white"
          >
            Browse matches
          </Link>
        </div>
      </section>
    </div>
  )
}
