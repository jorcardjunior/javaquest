import BlocoDeCodigo from '../BlocoDeCodigo'
import type { PropsDoTipo } from './comum'

const base =
  'flex min-h-11 w-full items-center gap-3 rounded-md border px-4 py-3 text-left transition-colors'

export function SaidaDoCodigo({ exercicio, opcoes, resposta, travado, aoEscolher }: PropsDoTipo) {
  return (
    <div className="flex flex-col gap-3">
      {exercicio.codigoFonte && (
        <BlocoDeCodigo codigo={exercicio.codigoFonte} rotulo="Código do programa" />
      )}

      <div role="group" aria-label="Saídas possíveis" className="grid gap-2 sm:grid-cols-2">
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
                base,
                marcada ? 'border-primary bg-surface-2' : 'border-border bg-surface hover:border-muted',
                travado ? 'cursor-not-allowed opacity-70' : 'cursor-pointer',
              ].join(' ')}
            >
              <span aria-hidden="true" className="font-mono text-sm text-muted">
                ({indice + 1})
              </span>
              <span className="whitespace-pre font-mono text-sm text-text">{opcao.texto}</span>
            </button>
          )
        })}
      </div>
    </div>
  )
}

export default SaidaDoCodigo
