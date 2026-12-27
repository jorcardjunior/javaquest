import { Check, Lock, Swords } from 'lucide-react'

export type EstadoDoNo = 'bloqueado' | 'disponivel' | 'em_andamento' | 'concluido'
export type NivelDaTrilha = 'n1' | 'n2' | 'n3' | 'n4' | 'n5'

const CORES: Record<NivelDaTrilha, { fundo: string; anel: string }> = {
  n1: { fundo: 'bg-n1', anel: 'stroke-n1' },
  n2: { fundo: 'bg-n2', anel: 'stroke-n2' },
  n3: { fundo: 'bg-n3', anel: 'stroke-n3' },
  n4: { fundo: 'bg-n4', anel: 'stroke-n4' },
  n5: { fundo: 'bg-n5', anel: 'stroke-n5' },
}

const LEGENDAS: Record<EstadoDoNo, string> = {
  bloqueado: 'bloqueado',
  disponivel: 'disponivel',
  em_andamento: 'em andamento',
  concluido: 'concluido',
}

const ESCUDO = 'polygon(50% 0%, 100% 25%, 100% 70%, 50% 100%, 0% 70%, 0% 25%)'
const RAIO = 24
const CIRCUNFERENCIA = 2 * Math.PI * RAIO

type Props = {
  codigo: string
  estado: EstadoDoNo
  nivel: NivelDaTrilha
  boss?: boolean
  progresso?: number
  aoClicar?: () => void
}

export function NoDaTrilha({
  codigo,
  estado,
  nivel,
  boss = false,
  progresso = 0,
  aoClicar,
}: Props) {
  const cores = CORES[nivel]
  const legendaDoNo = boss ? 'Chefe do mundo' : codigo
  // WCAG 2.5.3 (label-content-name-mismatch): o nome acessível precisa conter o texto
  // visível completo, na mesma ordem. No "em andamento" o texto visível é o percentual
  // ("60%") seguido do código ("M04"), então o rótulo começa por eles; nos demais
  // estados o texto visível é só o código (ou "Chefe do mundo").
  const rotulo =
    estado === 'em_andamento'
      ? `${Math.trunc(progresso)}% ${legendaDoNo}, ${LEGENDAS[estado]}`
      : `${legendaDoNo}, ${LEGENDAS[estado]}`

  const forma = boss
    ? 'size-14 shrink-0'
    : 'size-14 shrink-0 rounded-full'

  const aparencia =
    estado === 'bloqueado'
      ? 'border-border bg-surface text-muted'
      : estado === 'disponivel'
        ? `border-transparent text-on-primary ${cores.fundo} pulso-uma-vez`
        : estado === 'concluido'
          ? `border-transparent text-on-primary ${cores.fundo}`
          : 'border-border bg-surface text-text'

  return (
    <button
      type="button"
      onClick={aoClicar}
      aria-label={rotulo}
      className="flex min-h-11 items-center gap-3 rounded-md text-left transition-colors hover:bg-surface-2"
    >
      <span
        className={`relative flex items-center justify-center border-2 font-semibold transition-transform active:scale-95 ${forma} ${aparencia}`}
        style={boss ? { clipPath: ESCUDO } : undefined}
      >
        {estado === 'em_andamento' && !boss && (
          <svg
            className="absolute inset-0 -rotate-90"
            viewBox="0 0 56 56"
            aria-hidden="true"
            focusable="false"
          >
            <circle
              cx="28"
              cy="28"
              r={RAIO}
              fill="none"
              strokeWidth="4"
              className="stroke-border"
            />
            <circle
              cx="28"
              cy="28"
              r={RAIO}
              fill="none"
              strokeWidth="4"
              strokeLinecap="round"
              className={cores.anel}
              strokeDasharray={CIRCUNFERENCIA}
              strokeDashoffset={CIRCUNFERENCIA * (1 - Math.min(Math.max(progresso, 0), 100) / 100)}
            />
          </svg>
        )}
        <span className="relative text-sm font-semibold">
          {estado === 'bloqueado' ? (
            <Lock className="size-5" aria-hidden="true" focusable="false" />
          ) : estado === 'concluido' ? (
            <Check className="size-5" aria-hidden="true" focusable="false" />
          ) : boss ? (
            <Swords className="size-5" aria-hidden="true" focusable="false" />
          ) : estado === 'em_andamento' ? (
            `${Math.trunc(progresso)}%`
          ) : null}
        </span>
      </span>
      <span className="text-sm font-medium text-muted">
        {boss ? 'Chefe do mundo' : codigo}
      </span>
    </button>
  )
}

export default NoDaTrilha
