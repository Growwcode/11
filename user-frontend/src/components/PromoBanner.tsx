import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

const slides = [
  {
    title: 'Invite friends. Climb together.',
    subtitle: 'Share PLAYNOVA and unlock sponsor reward eligibility — never cash deposits.',
    cta: 'View rewards',
    to: '/rewards',
    gradient: 'from-[#1a1a2e] via-[#16213e] to-[#0f3460]',
  },
  {
    title: 'Free Fantasy Arena',
    subtitle: 'Build your XI · Captain 2× · Join ₹0 sponsor contests.',
    cta: 'Play fantasy',
    to: '/fantasy',
    gradient: 'from-[#3d0000] via-[#8b0000] to-[#e11d2e]',
  },
  {
    title: 'Predict. Challenge. Win badges.',
    subtitle: 'Non-redeemable points only. Pure sports competition.',
    cta: 'Daily challenge',
    to: '/challenges',
    gradient: 'from-[#0b3d2e] via-[#145a32] to-[#1e8449]',
  },
]

export function PromoBanner() {
  const [index, setIndex] = useState(0)

  useEffect(() => {
    const id = window.setInterval(() => setIndex((i) => (i + 1) % slides.length), 4500)
    return () => window.clearInterval(id)
  }, [])

  const slide = slides[index]

  return (
    <div className="px-3">
      <Link
        to={slide.to}
        className={`pn-banner-shine relative block overflow-hidden rounded-xl bg-gradient-to-r ${slide.gradient} px-4 py-4 text-white shadow-md`}
      >
        <div className="relative z-10 max-w-[85%]">
          <p className="text-sm font-extrabold leading-snug">{slide.title}</p>
          <p className="mt-1 text-[11px] leading-relaxed text-white/75">{slide.subtitle}</p>
          <span className="mt-3 inline-block rounded bg-white/15 px-2.5 py-1 text-[10px] font-bold uppercase tracking-wide">
            {slide.cta}
          </span>
        </div>
        <div className="pointer-events-none absolute -right-4 -top-4 h-28 w-28 rounded-full bg-white/10" />
        <div className="pointer-events-none absolute -bottom-6 right-8 h-20 w-20 rounded-full bg-white/5" />
      </Link>
      <div className="mt-2 flex justify-center gap-1.5">
        {slides.map((_, i) => (
          <button
            key={i}
            type="button"
            aria-label={`Slide ${i + 1}`}
            onClick={() => setIndex(i)}
            className={`h-1.5 rounded-full transition-all ${i === index ? 'w-4 bg-brand' : 'w-1.5 bg-[#cfcfcf]'}`}
          />
        ))}
      </div>
    </div>
  )
}
