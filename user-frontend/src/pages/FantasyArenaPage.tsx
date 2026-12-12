import { useEffect, useMemo, useState, type ReactNode } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { ArrowLeft, Check, ChevronDown, Plus } from 'lucide-react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { TeamPitch } from '@/components/fantasy/TeamPitch'
import { RequireAuth } from '@/components/RequireAuth'
import { fetchFeaturedMatches, fetchMatchPlayers } from '@/services/sportsService'
import {
  fetchContests,
  joinContest,
  lockFantasyTeam,
  saveFantasyTeam,
  validateFantasyTeam,
} from '@/services/fantasyService'

type CricketRole = 'WK' | 'BAT' | 'AR' | 'BOWL'
type FootballRole = 'GK' | 'DEF' | 'MID' | 'FWD'
type RoleTab = CricketRole | FootballRole
type ContestTab = 'ALL' | 'FREE' | 'SPONSORED'

const CRICKET_TABS: { role: CricketRole; label: string; hint: string }[] = [
  { role: 'WK', label: 'WK', hint: 'Select 1 - 4 Wicket-Keepers' },
  { role: 'BAT', label: 'BAT', hint: 'Select 3 - 6 Batters' },
  { role: 'AR', label: 'AR', hint: 'Select 1 - 4 All-Rounders' },
  { role: 'BOWL', label: 'BOWL', hint: 'Select 3 - 6 Bowlers' },
]

const FOOTBALL_TABS: { role: FootballRole; label: string; hint: string }[] = [
  { role: 'GK', label: 'GK', hint: 'Select 1 Goalkeeper' },
  { role: 'DEF', label: 'DEF', hint: 'Select 3 - 5 Defenders' },
  { role: 'MID', label: 'MID', hint: 'Select 3 - 5 Midfielders' },
  { role: 'FWD', label: 'FWD', hint: 'Select 1 - 3 Forwards' },
]

export function FantasyArenaPage() {
  return (
    <RequireAuth>
      <FantasyArenaInner />
    </RequireAuth>
  )
}

function FantasyArenaInner() {
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const queryClient = useQueryClient()
  const matchesQuery = useQuery({ queryKey: ['featured-matches'], queryFn: fetchFeaturedMatches })
  const [matchId, setMatchId] = useState(params.get('matchId') ?? '')
  const [step, setStep] = useState<'team' | 'contests'>('team')
  const [showPreview, setShowPreview] = useState(false)
  const [contestTab, setContestTab] = useState<ContestTab>('ALL')
  const [sortCreditsDesc, setSortCreditsDesc] = useState(true)

  useEffect(() => {
    const fromUrl = params.get('matchId')
    if (fromUrl) setMatchId(fromUrl)
  }, [params])

  const selectedMatch = useMemo(
    () => matchesQuery.data?.find((m) => m.id === matchId) ?? matchesQuery.data?.[0],
    [matchId, matchesQuery.data],
  )
  const effectiveMatchId = selectedMatch?.id ?? ''
  const isFootball = selectedMatch?.sportCode === 'FOOTBALL'
  const roleTabs = isFootball ? FOOTBALL_TABS : CRICKET_TABS
  const [roleTab, setRoleTab] = useState<RoleTab>('WK')

  useEffect(() => {
    setRoleTab(isFootball ? 'GK' : 'WK')
  }, [isFootball, effectiveMatchId])

  const playersQuery = useQuery({
    queryKey: ['match-players', effectiveMatchId],
    queryFn: () => fetchMatchPlayers(effectiveMatchId),
    enabled: Boolean(effectiveMatchId),
  })
  const contestsQuery = useQuery({
    queryKey: ['contests', effectiveMatchId],
    queryFn: () => fetchContests(effectiveMatchId),
    enabled: Boolean(effectiveMatchId),
  })

  const [selected, setSelected] = useState<string[]>([])
  const [captainId, setCaptainId] = useState('')
  const [viceCaptainId, setViceCaptainId] = useState('')
  const [message, setMessage] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [savedTeamId, setSavedTeamId] = useState<string | null>(null)

  useEffect(() => {
    setSelected([])
    setCaptainId('')
    setViceCaptainId('')
    setSavedTeamId(null)
    setStep('team')
    setMessage(null)
    setError(null)
  }, [effectiveMatchId])

  const players = playersQuery.data ?? []
  const selectedPlayers = players.filter((p) => selected.includes(p.id))
  const totalCredits = selectedPlayers.reduce((sum, p) => sum + p.credits, 0)

  const roleCounts = useMemo(() => {
    const counts: Record<string, number> = {}
    for (const p of selectedPlayers) counts[p.role] = (counts[p.role] ?? 0) + 1
    return counts
  }, [selectedPlayers])

  const teamCodeFor = (realTeamId: string) => {
    if (!selectedMatch) return '—'
    if (selectedMatch.homeTeamId && realTeamId === selectedMatch.homeTeamId) return selectedMatch.homeTeamShortName
    if (selectedMatch.awayTeamId && realTeamId === selectedMatch.awayTeamId) return selectedMatch.awayTeamShortName
    // Fallback: hash split roughly half by id
    return realTeamId.slice(-1).charCodeAt(0) % 2 === 0
      ? selectedMatch.homeTeamShortName
      : selectedMatch.awayTeamShortName
  }

  const filtered = useMemo(() => {
    const list = players.filter((p) => p.role === roleTab)
    return [...list].sort((a, b) => (sortCreditsDesc ? b.credits - a.credits : a.credits - b.credits))
  }, [players, roleTab, sortCreditsDesc])

  const activeHint = roleTabs.find((t) => t.role === roleTab)?.hint ?? ''

  function togglePlayer(id: string) {
    setMessage(null)
    setError(null)
    setSelected((prev) => {
      if (prev.includes(id)) {
        if (captainId === id) setCaptainId('')
        if (viceCaptainId === id) setViceCaptainId('')
        return prev.filter((x) => x !== id)
      }
      if (prev.length >= 11) return prev
      return [...prev, id]
    })
  }

  function avatarFor(index: number) {
    return index % 2 === 0 ? '/images/player-avatar-1.jpg' : '/images/player-avatar-2.jpg'
  }

  const pitchPlayers = selectedPlayers.map((p, i) => ({
    id: p.id,
    fullName: p.fullName,
    role: p.role,
    credits: p.credits,
    avatar: avatarFor(players.findIndex((x) => x.id === p.id) >= 0 ? players.findIndex((x) => x.id === p.id) : i),
  }))

  const saveMutation = useMutation({
    mutationFn: async () => {
      if (!effectiveMatchId) throw new Error('Select a match')
      if (!captainId || !viceCaptainId) throw new Error('Pick Captain (tap on field) and Vice-Captain (right-click)')
      const validation = await validateFantasyTeam({
        matchId: effectiveMatchId,
        selectedPlayers: selected,
        captainId,
        viceCaptainId,
      })
      if (!validation.valid) throw new Error(validation.errors.join('; '))
      return saveFantasyTeam({
        matchId: effectiveMatchId,
        selectedPlayers: selected,
        captainId,
        viceCaptainId,
      })
    },
    onSuccess: (team) => {
      setSavedTeamId(team.id)
      setMessage('Team saved. Join a free contest.')
      setStep('contests')
      void queryClient.invalidateQueries({ queryKey: ['my-fantasy-teams'] })
    },
    onError: (err) => setError(extractError(err)),
  })

  const lockMutation = useMutation({
    mutationFn: async () => {
      if (!savedTeamId) throw new Error('Save team first')
      return lockFantasyTeam(savedTeamId)
    },
    onSuccess: () => setMessage('Team locked for this match.'),
    onError: (err) => setError(extractError(err)),
  })

  const joinMutation = useMutation({
    mutationFn: async (contestId: string) => {
      if (!savedTeamId) throw new Error('Save your fantasy team first')
      return joinContest(contestId, savedTeamId)
    },
    onSuccess: () => {
      setMessage('Joined free contest successfully.')
      void queryClient.invalidateQueries({ queryKey: ['contests', effectiveMatchId] })
    },
    onError: (err) => setError(extractError(err)),
  })

  const contests = (contestsQuery.data ?? []).filter((c) => {
    if (contestTab === 'FREE') return c.entryFee === 0
    if (contestTab === 'SPONSORED') return Boolean(c.rewardDescription) || c.name.toLowerCase().includes('sponsor')
    return true
  })

  const kickoff = selectedMatch
    ? new Date(selectedMatch.startTime).toLocaleString('en-IN', {
        timeZone: 'Asia/Kolkata',
        weekday: 'short',
        hour: 'numeric',
        minute: '2-digit',
      })
    : ''

  if (step === 'contests') {
    return (
      <div className="min-h-screen bg-surface pb-10">
        <HeaderBar
          title={`Contests – ${selectedMatch?.homeTeamShortName ?? ''} vs ${selectedMatch?.awayTeamShortName ?? ''}`}
          subtitle={kickoff}
          onBack={() => setStep('team')}
        />
        <div className="mx-auto max-w-6xl space-y-4 px-4 py-4">
          {!savedTeamId && (
            <p className="rounded-xl bg-amber-50 px-3 py-2 text-sm text-amber-800">Save your team before joining.</p>
          )}
          <div className="flex gap-2">
            {(['ALL', 'FREE', 'SPONSORED'] as ContestTab[]).map((t) => (
              <button
                key={t}
                type="button"
                onClick={() => setContestTab(t)}
                className={`rounded-full px-3 py-1.5 text-xs font-bold ${
                  contestTab === t ? 'bg-brand text-white' : 'bg-white text-slate-600 ring-1 ring-[#e5e7eb]'
                }`}
              >
                {t === 'ALL' ? 'All' : t === 'FREE' ? 'Free' : 'Sponsored'}
              </button>
            ))}
          </div>
          <div className="grid gap-3 md:grid-cols-2">
            {contests.map((contest) => {
              const left = Math.max(0, contest.participantLimit - contest.participantCount)
              const pct = contest.participantLimit
                ? Math.min(100, (contest.participantCount / contest.participantLimit) * 100)
                : 0
              return (
                <div key={contest.id} className="rounded-2xl bg-white p-4 shadow-sm ring-1 ring-[#e8edf5]">
                  <div className="flex items-start justify-between gap-3">
                    <div>
                      <p className="text-sm font-extrabold text-navy">{contest.name}</p>
                      <p className="mt-1 text-xs text-slate-500">
                        {contest.rewardDescription || 'Sponsor rewards · ranking points only'}
                      </p>
                    </div>
                    <span className="rounded border border-success/40 px-2 py-0.5 text-[10px] font-extrabold text-success">
                      FREE
                    </span>
                  </div>
                  <div className="mt-3">
                    <div className="mb-1 flex justify-between text-[11px] text-slate-500">
                      <span>{left.toLocaleString('en-IN')} spots left</span>
                      <span>
                        {contest.participantCount}/{contest.participantLimit}
                      </span>
                    </div>
                    <div className="h-1.5 overflow-hidden rounded-full bg-slate-100">
                      <div className="h-full rounded-full bg-brand" style={{ width: `${pct}%` }} />
                    </div>
                  </div>
                  <div className="mt-3 flex gap-2">
                    <button
                      type="button"
                      disabled={!savedTeamId || joinMutation.isPending}
                      onClick={() => joinMutation.mutate(contest.id)}
                      className="flex-1 rounded-lg bg-brand py-2.5 text-xs font-extrabold text-white disabled:opacity-50"
                    >
                      Join
                    </button>
                    <Link
                      to={`/contests/${contest.id}`}
                      className="inline-flex flex-1 items-center justify-center rounded-lg border border-[#e2e8f0] text-xs font-bold text-navy"
                    >
                      Leaderboard
                    </Link>
                  </div>
                </div>
              )
            })}
          </div>
          {savedTeamId && (
            <button
              type="button"
              disabled={lockMutation.isPending}
              onClick={() => lockMutation.mutate()}
              className="rounded-lg border border-[#e2e8f0] bg-white px-4 py-2 text-sm font-bold text-navy"
            >
              Lock team
            </button>
          )}
          {message && <p className="text-sm text-success">{message}</p>}
          {error && <p className="text-sm text-danger">{error}</p>}
        </div>
      </div>
    )
  }

  return (
    <div className="flex h-[100dvh] flex-col overflow-hidden bg-[#f4f6f8]">
      <HeaderBar
        title={`Create Team – ${selectedMatch?.homeTeamShortName ?? '…'} vs ${selectedMatch?.awayTeamShortName ?? '…'}`}
        subtitle={kickoff}
        onBack={() => navigate('/matches')}
        right={
          <button
            type="button"
            className="rounded-full border border-white/40 px-3 py-1 text-xs font-semibold text-white"
            onClick={() =>
              window.alert(
                'Rules: Pick 11 players within 100 credits. Max 7 from one real team. Choose Captain (2x) & Vice-Captain (1.5x). Entry fee is always ₹0.',
              )
            }
          >
            Rules
          </button>
        }
      />

      {/* Progress strip */}
      <div className="bg-[#111827] px-4 py-3 text-white">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center gap-3">
          <p className="text-sm font-bold">
            Players <span className="text-white">{selected.length}/11</span>
          </p>
          <div className="flex flex-1 items-center gap-1">
            {Array.from({ length: 11 }).map((_, i) => (
              <span
                key={i}
                className={`h-2 flex-1 rounded-sm ${i < selected.length ? 'bg-[#22c55e]' : 'bg-white/20'}`}
              />
            ))}
          </div>
          <div className="flex flex-wrap gap-3 text-xs font-semibold text-white/85">
            {roleTabs.map((t) => (
              <span key={t.role}>
                {t.label} <span className="text-white">{roleCounts[t.role] ?? 0}</span>
              </span>
            ))}
            <span className="text-white/60">Credits {totalCredits.toFixed(1)}/100</span>
          </div>
        </div>
        {matchesQuery.data && matchesQuery.data.length > 1 && (
          <div className="mx-auto mt-2 max-w-6xl">
            <select
              className="rounded-md border border-white/20 bg-white/10 px-2 py-1 text-xs text-white"
              value={effectiveMatchId}
              onChange={(e) => setMatchId(e.target.value)}
            >
              {matchesQuery.data.map((m) => (
                <option key={m.id} value={m.id} className="text-navy">
                  {m.homeTeamShortName} vs {m.awayTeamShortName}
                </option>
              ))}
            </select>
          </div>
        )}
      </div>

      <div className="mx-auto grid min-h-0 w-full max-w-6xl flex-1 gap-0 pb-[76px] lg:grid-cols-[1.15fr_0.85fr]">
        {/* Left: player picker */}
        <div className="flex min-h-0 flex-col overflow-hidden bg-white lg:border-r lg:border-[#e8edf5]">
          <div className="shrink-0 bg-white">
            <div className="flex border-b border-[#ececec]">
              {roleTabs.map((t) => {
                const active = roleTab === t.role
                const count = roleCounts[t.role] ?? 0
                return (
                  <button
                    key={t.role}
                    type="button"
                    onClick={() => setRoleTab(t.role)}
                    className={`relative flex-1 px-2 py-3 text-sm font-bold ${
                      active ? 'text-brand' : 'text-navy'
                    }`}
                  >
                    {t.label} ({count})
                    {active && <span className="absolute inset-x-0 bottom-0 h-[3px] bg-brand" />}
                  </button>
                )
              })}
            </div>
            <p className="border-b border-[#f1f5f9] px-4 py-2 text-xs font-medium text-slate-500">{activeHint}</p>
            <div className="flex items-center justify-between border-b border-[#f1f5f9] px-4 py-2 text-[11px] font-semibold text-slate-500">
              <span className="inline-flex items-center gap-1">
                <ChevronDown size={12} /> Players
              </span>
              <div className="flex gap-8">
                <span>Pts (Avg)</span>
                <button
                  type="button"
                  className="inline-flex items-center gap-1"
                  onClick={() => setSortCreditsDesc((v) => !v)}
                >
                  Credits <ChevronDown size={12} className={sortCreditsDesc ? '' : 'rotate-180'} />
                </button>
              </div>
            </div>
          </div>

          <div className="flex-1 overflow-y-auto pb-36">
            {playersQuery.isLoading && <p className="px-4 py-6 text-sm text-slate-500">Loading squad…</p>}
            {filtered.map((player) => {
              const idx = players.findIndex((p) => p.id === player.id)
              const isSelected = selected.includes(player.id)
              const teamCode = teamCodeFor(player.realTeamId)
              const avgPts = Math.round(player.credits * 8.2)
              return (
                <button
                  key={player.id}
                  type="button"
                  onClick={() => togglePlayer(player.id)}
                  className={`flex w-full items-center gap-3 border-b border-[#f3f4f6] px-4 py-3 text-left ${
                    isSelected ? 'bg-[#e8f9ee]' : 'bg-white hover:bg-slate-50'
                  }`}
                >
                  <img src={avatarFor(idx)} alt="" className="h-11 w-11 rounded-full object-cover" />
                  <div className="min-w-0 flex-1">
                    <p className="truncate text-sm font-bold text-navy">{player.fullName}</p>
                    <p className="text-[11px] text-slate-500">
                      {teamCode} • {player.role}
                    </p>
                  </div>
                  <p className="w-12 text-center text-sm font-semibold text-navy">{avgPts}</p>
                  <p className="w-14 text-center text-sm font-bold text-navy">{player.credits.toFixed(1)}</p>
                  <span
                    className={`flex h-8 w-8 shrink-0 items-center justify-center rounded-full ${
                      isSelected ? 'bg-[#22c55e] text-white' : 'border-2 border-[#cbd5e1] text-slate-400'
                    }`}
                  >
                    {isSelected ? <Check size={16} strokeWidth={3} /> : <Plus size={16} strokeWidth={2.5} />}
                  </span>
                </button>
              )
            })}
            {!playersQuery.isLoading && filtered.length === 0 && (
              <p className="px-4 py-8 text-center text-sm text-slate-500">No players in this role.</p>
            )}
          </div>
        </div>

        {/* Right: pitch */}
        <div className={`${showPreview ? 'fixed inset-0 z-40 bg-navy p-3 lg:static lg:bg-transparent lg:p-3' : 'hidden p-3 lg:block'}`}>
          {showPreview && (
            <button
              type="button"
              className="mb-2 rounded-lg bg-white/10 px-3 py-1.5 text-xs font-bold text-white lg:hidden"
              onClick={() => setShowPreview(false)}
            >
              Close preview
            </button>
          )}
          {selectedMatch && (
            <TeamPitch
              match={selectedMatch}
              players={pitchPlayers}
              captainId={captainId}
              viceCaptainId={viceCaptainId}
              onPickCaptain={(id) => {
                setCaptainId(id)
                if (viceCaptainId === id) setViceCaptainId('')
              }}
              onPickVice={(id) => {
                setViceCaptainId(id)
                if (captainId === id) setCaptainId('')
              }}
            />
          )}
        </div>
      </div>

      {/* Bottom actions */}
      <div className="fixed bottom-0 left-0 right-0 z-30 border-t border-[#e5e7eb] bg-white">
        <div className="mx-auto flex max-w-6xl gap-3 px-4 py-3">
          <button
            type="button"
            onClick={() => setShowPreview(true)}
            className="rounded-lg border-2 border-navy px-4 py-3 text-sm font-extrabold text-navy lg:hidden"
          >
            Team Preview
          </button>
          <button
            type="button"
            onClick={() => setShowPreview(true)}
            className="hidden rounded-lg border-2 border-navy px-5 py-3 text-sm font-extrabold text-navy lg:inline-flex"
          >
            Team Preview
          </button>
          <button
            type="button"
            disabled={selected.length !== 11 || saveMutation.isPending}
            onClick={() => {
              setError(null)
              if (!captainId || !viceCaptainId) {
                setShowPreview(true)
                setError('Tap a player on the field for Captain, right-click for Vice-Captain, then Continue.')
                return
              }
              saveMutation.mutate()
            }}
            className="flex-1 rounded-lg bg-brand py-3 text-sm font-extrabold text-white disabled:opacity-50"
          >
            {saveMutation.isPending ? 'Saving…' : 'Continue'}
          </button>
        </div>
        {(error || message) && (
          <p className={`px-4 pb-3 text-center text-xs ${error ? 'text-danger' : 'text-success'}`}>
            {error || message}
          </p>
        )}
      </div>
    </div>
  )
}

function HeaderBar({
  title,
  subtitle,
  onBack,
  right,
}: {
  title: string
  subtitle?: string
  onBack: () => void
  right?: ReactNode
}) {
  return (
    <header className="bg-[#0b1220] text-white">
      <div className="mx-auto flex max-w-6xl items-center gap-3 px-3 py-3">
        <button type="button" onClick={onBack} className="rounded-full p-1.5 hover:bg-white/10" aria-label="Back">
          <ArrowLeft size={20} />
        </button>
        <div className="min-w-0 flex-1">
          <h1 className="truncate text-sm font-extrabold sm:text-base">{title}</h1>
          {subtitle && <p className="text-[11px] text-white/65">{subtitle}</p>}
        </div>
        {right}
      </div>
    </header>
  )
}

function extractError(err: unknown) {
  if (isAxiosError(err)) return err.response?.data?.message ?? 'Request failed'
  if (err instanceof Error) return err.message
  return 'Something went wrong'
}
