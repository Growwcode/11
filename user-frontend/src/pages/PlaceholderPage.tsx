import { Card } from '@/components/ui/Card'

interface PlaceholderPageProps {
  title: string
  description: string
}

export function PlaceholderPage({ title, description }: PlaceholderPageProps) {
  return (
    <div className="px-3 py-6">
      <Card>
        <h1 className="text-xl font-extrabold text-navy">{title}</h1>
        <p className="mt-2 text-sm leading-relaxed text-muted">{description}</p>
        <p className="mt-4 text-xs font-semibold text-brand">Coming in a later phase.</p>
      </Card>
    </div>
  )
}
