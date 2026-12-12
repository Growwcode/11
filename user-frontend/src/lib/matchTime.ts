export function formatCountdown(startTime: string, nowMs = Date.now()): string {
  const diff = new Date(startTime).getTime() - nowMs
  if (diff <= 0) return 'Starting'
  const totalMin = Math.floor(diff / 60000)
  const days = Math.floor(totalMin / (60 * 24))
  const hours = Math.floor((totalMin % (60 * 24)) / 60)
  const mins = totalMin % 60
  if (days > 0) return `${days}d ${hours}h`
  if (hours > 0) return `${hours}h ${mins}m`
  return `${mins}m`
}

export function isUpcoming(status: string, startTime: string) {
  const s = status.toUpperCase()
  if (s === 'COMPLETED' || s === 'CANCELLED') return false
  if (s === 'LIVE' || s === 'IN_PROGRESS') return false
  return new Date(startTime).getTime() > Date.now() - 5 * 60_000
}

export function isLive(status: string) {
  const s = status.toUpperCase()
  return s === 'LIVE' || s === 'IN_PROGRESS'
}

export function isCompleted(status: string) {
  return status.toUpperCase() === 'COMPLETED'
}

export function teamInitials(shortName: string, fallback: string) {
  const value = (shortName || fallback || '?').trim()
  return value.slice(0, 3).toUpperCase()
}
