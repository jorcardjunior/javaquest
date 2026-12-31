import { ChevronDown, ChevronUp, GripVertical } from 'lucide-react'
import { useRef, useState } from 'react'
import { embaralhar } from './comum'

/**
 * "Planeje o algoritmo" (EVOLUCAO-3 E3-4): as etapas do algoritmo chegam
 * embaralhadas (a ordem do conteúdo é a de redação do autor) para o aluno
 * ordenar ANTES de escrever o código — a mesma interação do `OrdenarLinhas`
 * (arrastar + subir/descer). **Sem correção**: o plano do aluno vale em
 * qualquer ordem (DECISOES E3-4); nada daqui vai a endpoint ou gabarito.
 */
export function PlanejamentoDeEtapas({
  etapas,
  travado,
}: {
  etapas: string[]
  travado: boolean
}) {
  const [ordem, setOrdem] = useState<number[]>(() => ordemEmbaralhada(etapas.length))
  const arrastado = useRef<number | null>(null)

  function reordenar(de: number, para: number) {
    if (travado || para < 0 || para >= ordem.length || de === para) return
    const novo = [...ordem]
    const [item] = novo.splice(de, 1)
    novo.splice(para, 0, item)
    setOrdem(novo)
  }

  function soltar(em: number) {
    const de = arrastado.current
    arrastado.current = null
    if (de !== null) reordenar(de, em)
  }

  return (
    <div className="rounded-md border border-border bg-surface p-4">
      <h2 className="m-0 text-sm font-semibold uppercase text-muted">Planeje o algoritmo</h2>
      <p className="m-0 mt-1 text-sm text-muted">
        Arraste as etapas para a ordem que você vai seguir — não existe ordem
        certa; este é o seu plano antes de escrever o código.
      </p>
      <ol
        aria-label="Etapas do seu plano"
        className="m-0 mt-2 flex list-none flex-col gap-2 p-0"
      >
        {ordem.map((indiceEtapa, posicao) => (
          <li
            key={indiceEtapa}
            draggable={!travado}
            onDragStart={() => {
              arrastado.current = posicao
            }}
            onDragOver={(evento) => evento.preventDefault()}
            onDrop={() => soltar(posicao)}
            className={[
              'flex items-center gap-2 rounded-md border bg-bg px-3 py-2',
              travado ? 'border-border opacity-70' : 'border-border hover:border-muted',
            ].join(' ')}
          >
            <GripVertical
              className="size-4 shrink-0 text-muted"
              aria-hidden="true"
              focusable="false"
            />
            <span aria-hidden="true" className="w-4 shrink-0 text-right text-muted">
              {posicao + 1}
            </span>
            <span className="min-w-0 flex-1 text-text">{etapas[indiceEtapa]}</span>
            <button
              type="button"
              aria-label={`Subir etapa ${posicao + 1}`}
              disabled={travado || posicao === 0}
              onClick={() => reordenar(posicao, posicao - 1)}
              className="inline-flex size-9 shrink-0 items-center justify-center rounded-md border border-border text-muted transition-colors hover:text-text disabled:cursor-not-allowed disabled:opacity-40"
            >
              <ChevronUp className="size-4" aria-hidden="true" focusable="false" />
            </button>
            <button
              type="button"
              aria-label={`Descer etapa ${posicao + 1}`}
              disabled={travado || posicao === ordem.length - 1}
              onClick={() => reordenar(posicao, posicao + 1)}
              className="inline-flex size-9 shrink-0 items-center justify-center rounded-md border border-border text-muted transition-colors hover:text-text disabled:cursor-not-allowed disabled:opacity-40"
            >
              <ChevronDown className="size-4" aria-hidden="true" focusable="false" />
            </button>
          </li>
        ))}
      </ol>
    </div>
  )
}

/**
 * Índices embaralhados até sair da ordem de redação (com 2 etapas, a única
 * ordem diferente é a troca; o laço termina com probabilidade 1).
 */
function ordemEmbaralhada(quantidade: number): number[] {
  const identidade = Array.from({ length: quantidade }, (_, indice) => indice)
  let ordem = embaralhar(identidade)
  if (quantidade > 1) {
    while (ordem.every((valor, posicao) => valor === posicao)) {
      ordem = embaralhar(identidade)
    }
  }
  return ordem
}

export default PlanejamentoDeEtapas
