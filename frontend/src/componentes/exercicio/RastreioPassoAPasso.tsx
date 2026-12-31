import { ChevronLeft, ChevronRight } from 'lucide-react'
import { useState } from 'react'
import type { PassoRastreio } from '../../api/tipos'
import BlocoDeCodigo from '../BlocoDeCodigo'

/**
 * Rastreio passo a passo (EVOLUCAO-3 E3-6): stepper que percorre o traço do
 * SAIDA_DO_CODIGO — destaca a linha executada no código, mostra a tabela de
 * variáveis com seus valores e a saída até agora. **Sem correção** (igual ao
 * `PlanejamentoDeEtapas`): é apoio de aprendizado; nada daqui vai a endpoint
 * ou entra em resposta.
 */
export function RastreioPassoAPasso({ codigo, passos }: { codigo: string; passos: PassoRastreio[] }) {
  const [indice, setIndice] = useState(0)
  const passo = passos[indice]
  const primeiro = indice === 0
  const ultimo = indice === passos.length - 1

  return (
    <section aria-label="Rastreio passo a passo" className="rounded-md border border-border bg-surface p-4">
      <h2 className="m-0 text-sm font-semibold uppercase text-muted">Rastreie o programa</h2>
      <p className="m-0 mt-1 text-sm text-muted">
        Avance linha por linha: a tabela mostra o valor de cada variável depois
        de a linha destacada ter executado.
      </p>

      <div className="mt-3">
        <BlocoDeCodigo codigo={codigo} rotulo="Código do programa" linhaDestacada={passo.linha} />
      </div>

      <div className="mt-3 flex items-center justify-between gap-2">
        <button
          type="button"
          aria-label="Passo anterior"
          disabled={primeiro}
          onClick={() => setIndice(indice - 1)}
          className="inline-flex min-h-9 items-center gap-1 rounded-md border border-border px-3 text-sm text-muted transition-colors hover:text-text disabled:cursor-not-allowed disabled:opacity-40"
        >
          <ChevronLeft className="size-4" aria-hidden="true" focusable="false" />
          Passo anterior
        </button>
        <span aria-live="polite" className="text-sm text-muted">
          Passo {indice + 1} de {passos.length}
        </span>
        <button
          type="button"
          aria-label="Próximo passo"
          disabled={ultimo}
          onClick={() => setIndice(indice + 1)}
          className="inline-flex min-h-9 items-center gap-1 rounded-md border border-border px-3 text-sm text-muted transition-colors hover:text-text disabled:cursor-not-allowed disabled:opacity-40"
        >
          Próximo passo
          <ChevronRight className="size-4" aria-hidden="true" focusable="false" />
        </button>
      </div>

      <p className="m-0 mt-3 text-sm text-text">{passo.explicacao}</p>

      {passo.estado.length > 0 ? (
        <table className="mt-2 w-full border-collapse text-sm">
          <thead>
            <tr className="text-left text-muted">
              <th scope="col" className="border border-border px-3 py-1.5 font-medium">Variável</th>
              <th scope="col" className="border border-border px-3 py-1.5 font-medium">Valor</th>
            </tr>
          </thead>
          <tbody>
            {passo.estado.map((item) => (
              <tr key={item.variavel}>
                <td className="border border-border px-3 py-1.5 text-text">{item.variavel}</td>
                <td className="border border-border px-3 py-1.5 font-mono text-text">{item.valor}</td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : (
        <p className="m-0 mt-2 text-sm text-muted">Ainda não há variáveis.</p>
      )}

      <h3 className="m-0 mt-3 text-xs font-semibold uppercase text-muted">Saída até agora</h3>
      <pre
        aria-label="Saída até agora"
        className="m-0 mt-1 overflow-x-auto rounded-md border border-border bg-code-bg p-3 font-mono text-sm text-text"
      >
        {passo.saidaAcumulada === '' ? '(nada impresso ainda)' : passo.saidaAcumulada}
      </pre>
    </section>
  )
}

export default RastreioPassoAPasso