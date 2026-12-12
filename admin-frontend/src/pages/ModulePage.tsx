interface ModulePageProps {
  title: string
  description: string
}

export function ModulePage({ title, description }: ModulePageProps) {
  return (
    <div className="rounded-2xl border border-[#e2e8f0] bg-white p-6">
      <h2 className="text-2xl font-extrabold text-navy">{title}</h2>
      <p className="mt-2 max-w-2xl text-sm text-muted">{description}</p>
    </div>
  )
}
