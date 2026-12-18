import type { PropsDoTipo } from './comum'

const base =
  'flex min-h-11 w-full items-center gap-3 rounded-md border px-4 py-3 text-left text-base transition-colors'

export function MultiplaEscolha({ opcoes, resposta, travado, aoEscolher }: PropsDoTipo) {
  return (
    <div role="group" aria-label="Opções de resposta" className="grid gap-2 sm:grid-cols-2">
      {opcoes.map((opcao, indice) => {
        const marcada = resposta?.id === opcao.id
        return (
          <button
            key={opcao.id}
            type="button"
            aria-pressed={marcada}
            disabled={travado}
            onClick={() => aoEscolher({ id: opcao.id })}
            className={[
              base,
              marcada ? 'border-primary bg-surface-2' : 'border-border bg-surface hover:border-muted',
              travado ? 'cursor-not-allowed opacity-70' : 'cursor-pointer',
            ].join(' ')}
          >
            <span className="font-mono text-sm text-muted">({indice + 1})</span>{' '}
            <span className="text-text">{opcao.texto}</span>
          </button>
        )
      })}
    </div>
  )
}

export default MultiplaEscolha
