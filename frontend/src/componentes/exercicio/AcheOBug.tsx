import type { PropsDoTipo } from './comum'

/** Número da linha a partir do rótulo da opção ("Linha 4" → 4). */
function numeroDaOpcao(texto: string): number | null {
  const encontrado = texto.match(/\d+/)
  return encontrado ? Number(encontrado[0]) : null
}

export function AcheOBug({
  exercicio,
  opcoes,
  resposta,
  resultado,
  travado,
  aoEscolher,
}: PropsDoTipo) {
  const linhas = (exercicio.codigoFonte ?? '').replace(/\n+$/, '').split('\n')
  const linhaCerta = travado && resultado?.linhaDoBug ? Number(resultado.linhaDoBug) : null

  function escolherLinha(numero: number) {
    if (travado) return
    const opcao = opcoes.find((opcao) => numeroDaOpcao(opcao.texto) === numero)
    if (opcao) aoEscolher({ id: opcao.id })
  }

  return (
    <div className="flex flex-col gap-3">
      <figure className="m-0 overflow-hidden rounded-md border border-border bg-code-bg">
        <pre
          aria-label="Código com possível erro"
          tabIndex={0}
          className="m-0 overflow-x-auto p-4 text-sm leading-6 text-text"
        >
          <code className="font-mono">
            {linhas.map((linha, indice) => {
              const numero = indice + 1
              const opcaoDaLinha = opcoes.find(
                (opcao) => numeroDaOpcao(opcao.texto) === numero,
              )
              const escolhida = Boolean(opcaoDaLinha && resposta?.id === opcaoDaLinha.id)
              const certa = linhaCerta === numero
              const errada = travado && escolhida && resultado && !resultado.correto

              return (
                <button
                  key={numero}
                  type="button"
                  aria-label={`Linha ${numero}`}
                  aria-pressed={escolhida}
                  disabled={travado || !opcaoDaLinha}
                  onClick={() => escolherLinha(numero)}
                  className={[
                    'flex w-full items-start gap-4 border-l-2 px-2 text-left transition-colors',
                    certa
                      ? 'border-success bg-success/10'
                      : errada
                        ? 'border-danger bg-danger/10'
                        : escolhida
                          ? 'border-warning bg-warning/10'
                          : 'border-transparent hover:bg-surface-2',
                    travado || !opcaoDaLinha ? 'cursor-not-allowed' : 'cursor-pointer',
                  ].join(' ')}
                >
                  <span
                    aria-hidden="true"
                    className="w-5 shrink-0 select-none text-right text-muted"
                  >
                    {numero}
                  </span>
                  <span className="whitespace-pre">{linha || ' '}</span>
                </button>
              )
            })}
          </code>
        </pre>
      </figure>

      <div role="group" aria-label="Linhas como atalho" className="flex flex-wrap gap-2">
        {opcoes.map((opcao, indice) => {
          const marcada = resposta?.id === opcao.id
          const numero = numeroDaOpcao(opcao.texto)
          const certa = travado && numero !== null && linhaCerta === numero
          const errada = travado && marcada && resultado && !resultado.correto
          return (
            <button
              key={opcao.id}
              type="button"
              aria-label={`(${indice + 1}) ${opcao.texto}`}
              aria-pressed={marcada}
              disabled={travado}
              onClick={() => aoEscolher({ id: opcao.id })}
              className={[
                'inline-flex min-h-11 items-center rounded-md border px-4 text-base transition-colors',
                certa
                  ? 'border-success bg-success/10 text-text'
                  : errada
                    ? 'border-danger bg-danger/10 text-text'
                    : marcada
                      ? 'border-primary bg-surface-2 text-text'
                      : 'border-border bg-surface text-muted hover:border-muted hover:text-text',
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

export default AcheOBug
