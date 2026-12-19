import { Trophy } from 'lucide-react'
import { useEffect } from 'react'

type Props = {
  titulos: string[]
  aoEsvaziar: () => void
}

/**
 * Toast de conquista no topo (doc 04, seção 4.8). Sem animação de entrada:
 * já respeita `prefers-reduced-motion` por construção.
 */
export function ToastDeConquista({ titulos, aoEsvaziar }: Props) {
  useEffect(() => {
    if (titulos.length === 0) return
    const tempo = window.setTimeout(aoEsvaziar, 4000)
    return () => window.clearTimeout(tempo)
  }, [titulos, aoEsvaziar])

  if (titulos.length === 0) return null

  return (
    <div
      aria-live="polite"
      className="fixed left-1/2 top-4 z-50 flex w-[min(90vw,24rem)] -translate-x-1/2 flex-col gap-2"
    >
      {titulos.map((titulo) => (
        <div
          key={titulo}
          className="flex items-center gap-2 rounded-md border border-warning/40 bg-surface px-4 py-3 shadow-float"
        >
          <Trophy
            className="size-5 shrink-0 text-warning"
            aria-hidden="true"
            focusable="false"
          />
          <span className="text-sm font-semibold text-text">Conquista: {titulo}</span>
        </div>
      ))}
    </div>
  )
}

export default ToastDeConquista
