import type { ButtonHTMLAttributes, ReactNode } from 'react'

export type VarianteDoBotao = 'primario' | 'secundario' | 'fantasma' | 'perigo'

type Props = ButtonHTMLAttributes<HTMLButtonElement> & {
  variante?: VarianteDoBotao
  carregando?: boolean
  children: ReactNode
}

const VARIANTES: Record<VarianteDoBotao, string> = {
  primario: 'bg-primary text-on-primary hover:brightness-110 active:brightness-95',
  secundario: 'bg-surface-2 text-text border border-border hover:border-muted',
  fantasma: 'text-muted hover:text-text hover:bg-surface-2',
  perigo: 'bg-danger text-on-primary hover:brightness-110 active:brightness-95',
}

export function Botao({
  variante = 'primario',
  carregando = false,
  disabled,
  children,
  className = '',
  type = 'button',
  ...demais
}: Props) {
  const travado = disabled || carregando

  return (
    <button
      type={type}
      disabled={travado}
      aria-busy={carregando || undefined}
      className={[
        'inline-flex min-h-11 items-center justify-center gap-2 rounded-md px-5 py-2',
        'text-base font-semibold transition-colors',
        'disabled:cursor-not-allowed disabled:opacity-50',
        VARIANTES[variante],
        className,
      ]
        .filter(Boolean)
        .join(' ')}
      {...demais}
    >
      {carregando && <Carregando />}
      {children}
    </button>
  )
}

function Carregando() {
  return (
    <svg
      className="size-4 animate-spin"
      viewBox="0 0 24 24"
      fill="none"
      aria-hidden="true"
      focusable="false"
    >
      <circle cx="12" cy="12" r="10" stroke="currentColor" strokeOpacity="0.3" strokeWidth="4" />
      <path
        d="M22 12a10 10 0 0 0-10-10"
        stroke="currentColor"
        strokeWidth="4"
        strokeLinecap="round"
      />
    </svg>
  )
}

export default Botao
