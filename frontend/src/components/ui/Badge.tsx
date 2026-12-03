import type { ReactNode } from 'react'
import './Badge.css'

type Variant = 'neutral' | 'info' | 'success' | 'warning' | 'danger'

interface BadgeProps {
  variant?: Variant
  children: ReactNode
}

export function Badge({ variant = 'neutral', children }: BadgeProps) {
  return <span className={`badge badge--${variant}`}>{children}</span>
}
