import type { PropsDoTipo } from './comum'

export function Lacuna({ exercicio, opcoes, resposta, travado, aoEscolher }: PropsDoTipo) {
  const linhas = (exercicio.codigoFonte ?? '').replace(/\n+$/, '').split('\n')
  const escolhida = opcoes.find((opcao) => opcao.id === resposta?.id)

  return (
    <div className="flex flex-col gap-3">
      <figure className="m-0 overflow-hidden rounded-md border border-border bg-code-bg">
        <pre
          aria-label="Código com lacuna"
          tabIndex={0}
          className="m-0 overflow-x-auto p-4 text-sm leading-6 text-text"
        >
          <code className="font-mono">
            {linhas.map((linha, indice) => {
              const marca = linha.indexOf('___')
              return (
                <span key={indice + 1} className="flex">
                  <span
                    aria-hidden="true"
                    className="mr-4 w-6 shrink-0 select-none text-right text-muted"
                  >
                    {indice + 1}
                  </span>
                  <span className="whitespace-pre">
                    {marca >= 0 ? (
                      <>
                        {linha.slice(0, marca)}
                        <span
                          className={
                            escolhida
                              ? 'rounded border border-info bg-info/10 px-1 text-text'
                              : 'rounded border border-dashed border-warning bg-warning/10 px-1 text-warning'
                          }
                        >
                          {escolhida ? escolhida.texto : '___'}
                        </span>
                        {linha.slice(marca + 3)}
                      </>
                    ) : (
                      linha || ' '
                    )}
                  </span>
                </span>
              )
            })}
          </code>
        </pre>
      </figure>

      <div role="group" aria-label="Peças da lacuna" className="flex flex-wrap gap-2">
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
                'inline-flex min-h-11 min-w-11 items-center justify-center rounded-md border px-4',
                'font-mono text-base transition-colors',
                marcada ? 'border-primary bg-surface-2 text-text' : 'border-border bg-surface text-muted hover:border-muted hover:text-text',
                travado ? 'cursor-not-allowed opacity-70' : 'cursor-pointer',
              ].join(' ')}
            >
              {opcao.texto}
            </button>
          )
        })}
      </div>
    </div>
  )
}

export default Lacuna
