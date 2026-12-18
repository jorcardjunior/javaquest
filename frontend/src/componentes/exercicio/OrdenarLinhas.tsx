import { ChevronDown, ChevronUp, GripVertical } from 'lucide-react'
import { useRef } from 'react'
import type { PropsDoTipo } from './comum'

const MARCADOR = '//__LINHAS__'

export function OrdenarLinhas({
  exercicio,
  resposta,
  travado,
  aoEscolher,
}: PropsDoTipo) {
  const linhas = exercicio.linhas ?? []
  const identidade = linhas.map((_, indice) => indice)
  const ordem = resposta?.ordem?.length === linhas.length ? resposta.ordem : identidade
  const arrastado = useRef<number | null>(null)

  const moldura = (exercicio.codigoFonte ?? '').replace(/\n+$/, '').split('\n')
  const indiceMarca = moldura.findIndex((linha) => linha.includes(MARCADOR))
  const topo = indiceMarca >= 0 ? moldura.slice(0, indiceMarca) : moldura
  const rodape = indiceMarca >= 0 ? moldura.slice(indiceMarca + 1) : []

  function reordenar(de: number, para: number) {
    if (travado || para < 0 || para >= ordem.length || de === para) return
    const novo = [...ordem]
    const [item] = novo.splice(de, 1)
    novo.splice(para, 0, item)
    aoEscolher({ ordem: novo })
  }

  function soltar(em: number) {
    const de = arrastado.current
    arrastado.current = null
    if (de !== null) reordenar(de, em)
  }

  return (
    <div className="overflow-hidden rounded-md border border-border bg-code-bg p-4 font-mono text-sm">
      {topo.map((linha, indice) => (
        <div key={`topo-${indice}`} className="whitespace-pre text-text">
          {linha || ' '}
        </div>
      ))}

      <ol aria-label="Linhas em ordem" className="m-0 flex list-none flex-col gap-2 p-0">
        {ordem.map((indiceLinha, posicao) => (
          <li
            key={indiceLinha}
            draggable={!travado}
            onDragStart={() => {
              arrastado.current = posicao
            }}
            onDragOver={(evento) => evento.preventDefault()}
            onDrop={() => soltar(posicao)}
            className={[
              'flex items-center gap-2 rounded-md border bg-surface px-3 py-2',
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
            <span className="min-w-0 flex-1 whitespace-pre text-text">{linhas[indiceLinha]}</span>
            <button
              type="button"
              aria-label={`Subir linha ${posicao + 1}`}
              disabled={travado || posicao === 0}
              onClick={() => reordenar(posicao, posicao - 1)}
              className="inline-flex size-9 shrink-0 items-center justify-center rounded-md border border-border text-muted transition-colors hover:text-text disabled:cursor-not-allowed disabled:opacity-40"
            >
              <ChevronUp className="size-4" aria-hidden="true" focusable="false" />
            </button>
            <button
              type="button"
              aria-label={`Descer linha ${posicao + 1}`}
              disabled={travado || posicao === ordem.length - 1}
              onClick={() => reordenar(posicao, posicao + 1)}
              className="inline-flex size-9 shrink-0 items-center justify-center rounded-md border border-border text-muted transition-colors hover:text-text disabled:cursor-not-allowed disabled:opacity-40"
            >
              <ChevronDown className="size-4" aria-hidden="true" focusable="false" />
            </button>
          </li>
        ))}
      </ol>

      {rodape.map((linha, indice) => (
        <div key={`rodape-${indice}`} className="whitespace-pre text-text">
          {linha || ' '}
        </div>
      ))}
    </div>
  )
}

export default OrdenarLinhas
