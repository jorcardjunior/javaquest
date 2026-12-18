import type { PropsDoTipo } from './comum'

export function VerdadeiroFalso({ opcoes, resposta, travado, aoEscolher }: PropsDoTipo) {
  return (
    <div role="group" aria-label="Verdadeiro ou falso" className="grid grid-cols-2 gap-3">
      {opcoes.map((opcao, indice) => {
        const marcada = resposta?.id === opcao.id
        return (
          <button
            key={opcao.id}
            type="button"
            aria-label={`(${indice + 1}) ${opcao.texto}`}
            aria-pressed={marcada}
            disabled={travado}
            onClick={() => aoEscolher({ id: opcao.id })}
            className={[
              'flex min-h-16 flex-col items-center justify-center gap-1 rounded-md border px-4 py-4',
              'text-lg font-semibold transition-colors',
              marcada ? 'border-primary bg-surface-2 text-text' : 'border-border bg-surface text-muted hover:border-muted hover:text-text',
              travado ? 'cursor-not-allowed opacity-70' : 'cursor-pointer',
            ].join(' ')}
          >
            <span aria-hidden="true" className="font-mono text-sm font-normal text-muted">
              ({indice + 1})
            </span>
            <span>{opcao.texto}</span>
          </button>
        )
      })}
    </div>
  )
}

export default VerdadeiroFalso
