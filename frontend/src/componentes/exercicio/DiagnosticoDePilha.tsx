import type { PropsDoTipo } from './comum'

/**
 * DIAGNOSTICO (EVOLUCAO-3 E3-5): o código COM BUG e a pilha de execução real
 * lado a lado — ler o traço contra o código é a habilidade treinada (doc 03
 * §5). As opções A–D são **causas**; a correção é a da múltipla escolha
 * (`resposta.id == respostaCorreta` — doc 05 §6). O feedback pós-resposta
 * vem do PainelDeFeedback, como na múltipla escolha.
 */
export function DiagnosticoDePilha({
  exercicio,
  opcoes,
  resposta,
  travado,
  aoEscolher,
}: PropsDoTipo) {
  const codigo = (exercicio.codigoFonte ?? '').replace(/\n+$/, '')
  const pilha = (exercicio.pilha ?? '').replace(/\n+$/, '')

  return (
    <div className="flex flex-col gap-4">
      <div className="grid gap-4 lg:grid-cols-2">
        <figure className="m-0 overflow-hidden rounded-md border border-border bg-code-bg">
          <figcaption className="border-b border-border px-4 py-2 text-sm font-semibold text-muted">
            Código com o erro
          </figcaption>
          <pre
            aria-label="Código com o erro"
            tabIndex={0}
            className="m-0 overflow-x-auto p-4 text-sm leading-6 text-text"
          >
            <code className="whitespace-pre font-mono">{codigo || ' '}</code>
          </pre>
        </figure>
        <figure className="m-0 overflow-hidden rounded-md border border-border bg-code-bg">
          <figcaption className="border-b border-border px-4 py-2 text-sm font-semibold text-muted">
            Pilha de execução
          </figcaption>
          <pre
            aria-label="Pilha de execução"
            tabIndex={0}
            className="m-0 overflow-x-auto p-4 text-sm leading-6 text-text"
          >
            <code className="whitespace-pre-wrap font-mono">{pilha || ' '}</code>
          </pre>
        </figure>
      </div>

      <div role="group" aria-label="Causas possíveis" className="grid gap-2 sm:grid-cols-2">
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
                'flex min-h-11 w-full items-center gap-3 rounded-md border px-4 py-3 text-left text-base transition-colors',
                marcada
                  ? 'border-primary bg-surface-2'
                  : 'border-border bg-surface hover:border-muted',
                travado ? 'cursor-not-allowed opacity-70' : 'cursor-pointer',
              ].join(' ')}
            >
              <span className="font-mono text-sm text-muted">({indice + 1})</span>{' '}
              <span className="text-text">{opcao.texto}</span>
            </button>
          )
        })}
      </div>
    </div>
  )
}

export default DiagnosticoDePilha
