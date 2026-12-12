import { useMemo } from 'react'
import { useQuery } from '@tanstack/react-query'
import { fetchSports } from '@/services/sportsService'

interface SportsTabsProps {
  value: string
  onChange: (sportIdOrCode: string) => void
}

function SportIcon({ code, active }: { code: string; active: boolean }) {
  const tone = active ? 'text-brand' : 'text-slate-400'
  if (code === 'CRICKET') {
    return (
      <svg viewBox="0 0 24 24" className={`h-5 w-5 ${tone}`} fill="none" stroke="currentColor" strokeWidth="1.8">
        <circle cx="12" cy="12" r="8" />
        <path d="M8 9.5c1.2-.8 2.6-1.2 4-1.2s2.8.4 4 1.2M8 14.5c1.2.8 2.6 1.2 4 1.2s2.8-.4 4-1.2" />
      </svg>
    )
  }
  if (code === 'FOOTBALL') {
    return (
      <svg viewBox="0 0 24 24" className={`h-5 w-5 ${tone}`} fill="none" stroke="currentColor" strokeWidth="1.8">
        <circle cx="12" cy="12" r="8" />
        <path d="M12 7.2l2.1 1.5-.8 2.5H10.7l-.8-2.5L12 7.2z" />
        <path d="M12 7.2V4M14.1 8.7l3.2-1.6M15.3 11.2l3.5 1.1M10.7 11.2 7.2 12.3M9.9 8.7 6.7 7.1" />
      </svg>
    )
  }
  return (
    <svg viewBox="0 0 24 24" className={`h-5 w-5 ${tone}`} fill="none" stroke="currentColor" strokeWidth="1.8">
      <path d="M4 12h16M12 4v16" />
    </svg>
  )
}

export function SportsTabs({ value, onChange }: SportsTabsProps) {
  const sportsQuery = useQuery({ queryKey: ['sports'], queryFn: fetchSports })

  const tabs = useMemo(() => {
    const fromApi = (sportsQuery.data ?? [])
      .filter((s) => s.enabled)
      .map((s) => ({ id: s.id, code: s.code, name: s.name }))
    return [{ id: '', code: 'ALL', name: 'All' }, ...fromApi]
  }, [sportsQuery.data])

  return (
    <div className="flex gap-1 overflow-x-auto px-2 scrollbar-none">
      {tabs.map((tab) => {
        const active = value === tab.id
        return (
          <button
            key={tab.id || tab.code}
            type="button"
            onClick={() => onChange(tab.id)}
            className={`relative flex min-w-[76px] flex-col items-center gap-1 px-3 py-2.5 transition ${
              active ? 'text-brand' : 'text-slate-500'
            }`}
          >
            <SportIcon code={tab.code} active={active} />
            <span className="text-[11px] font-semibold">{tab.name}</span>
            {active && <span className="absolute inset-x-4 bottom-0 h-0.5 rounded-full bg-brand" />}
          </button>
        )
      })}
    </div>
  )
}
