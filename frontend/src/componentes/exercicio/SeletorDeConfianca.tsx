const NIVEIS = [
  { valor: 1, rotulo: 'Não sei' },
  { valor: 2, rotulo: 'Mais ou menos' },
  { valor: 3, rotulo: 'Sei' },
] as const

type Props = {
  /** Confiança escolhida (null = ainda não declarada). */
  valor: number | null
  aoMudar: (valor: number) => void
  desabilitado?: boolean
}

/**
 * "Que confiante você está?" — declarada antes do "Verificar" (EVOLUCAO-3
 * E3-2, doc 05 §4.2). A página usa esta escolha como portão do Verificar;
 * no teclado, os atalhos N (não sei), M (mais ou menos) e S (sei) cobrem o
 * fluxo só de teclado (atalhos das páginas de exercício/revisão).
 */
export function SeletorDeConfianca({ valor, aoMudar, desabilitado = false }: Props) {
  return (
    <fieldset className="m-0 rounded-md border border-border bg-surface p-3">
      <legend className="px-1 text-sm font-semibold text-text">
        Que confiante você está?
      </legend>
      <div className="mt-1 flex flex-wrap gap-2">
        {NIVEIS.map((nivel) => {
          const escolhido = valor === nivel.valor
          return (
            <button
              key={nivel.valor}
              type="button"
              aria-pressed={escolhido}
              disabled={desabilitado}
              onClick={() => aoMudar(nivel.valor)}
              className={[
                'min-h-11 rounded-md border px-4 text-sm font-semibold transition-colors',
                'disabled:cursor-not-allowed disabled:opacity-50',
                escolhido
                  ? 'border-primary bg-primary/10 text-primary'
                  : 'border-border bg-surface-2 text-text hover:border-muted',
              ].join(' ')}
            >
              {nivel.rotulo}
            </button>
          )
        })}
      </div>
    </fieldset>
  )
}

export default SeletorDeConfianca