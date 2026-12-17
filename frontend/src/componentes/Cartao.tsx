import type { HTMLAttributes, ReactNode } from 'react'

type Props = HTMLAttributes<HTMLElement> & {
  children: ReactNode
  clicavel?: boolean
}

export function Cartao({ children, clicavel = false, className = '', ...demais }: Props) {
  const base = [
    'rounded-md border border-border bg-surface p-4 text-text',
    clicavel && 'cursor-pointer transition-colors hover:bg-surface-2',
    className,
  ]
    .filter(Boolean)
    .join(' ')

  if (clicavel) {
    return (
      <button type="button" className={`${base} text-left`} {...demais}>
        {children}
      </button>
    )
  }

  return (
    <div className={base} {...demais}>
      {children}
    </div>
  )
}

export default Cartao
