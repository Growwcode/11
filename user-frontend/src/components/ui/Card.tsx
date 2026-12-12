import type { ReactNode } from 'react'

interface CardProps {
  children: ReactNode
  className?: string
}

export function Card({ children, className = '' }: CardProps) {
  return (
    <div className={`rounded-xl border border-[#ebebeb] bg-white p-4 shadow-[0_2px_8px_rgba(0,0,0,0.05)] ${className}`}>
      {children}
    </div>
  )
}
