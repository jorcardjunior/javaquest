import type { ReactNode } from 'react'

export type TomDoChip = 'neutro' | 'primario' | 'success' | 'danger' | 'warning' | 'info'

type Props = {
  children: ReactNode
  tom?: TomDoChip
  icone?: ReactNode
}

const TOMS: Record<TomDoChip, string> = {
  neutro: 'border-border bg-surface-2 text-muted',
  primario: 'border-primary/40 bg-surface-2 text-primary',
  success: 'border-success/40 bg-surface-2 text-success',
  danger: 'border-danger/40 bg-surface-2 text-danger',
  warning: 'border-warning/40 bg-surface-2 text-warning',
  info: 'border-info/40 bg-surface-2 text-info',
}

export function Chip({ children, tom = 'neutro', icone }: Props) {
  return (
    <span
      className={`inline-flex min-h-8 items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-sm font-medium ${TOMS[tom]}`}
    >
      {icone}
      {children}
    </span>
  )
}

export default Chip
