import { Check, Play, X } from 'lucide-react'
import type { ExecucaoResultado, ResultadoCaso } from '../../api/tipos'
import Botao from '../Botao'
import EditorDeCodigo from './EditorDeCodigo'
import type { PropsDoTipo } from './comum'

/** Tempo e memória amigáveis (o Judge0 manda KB inteiros). */
function recursos(caso: ResultadoCaso): string | null {
  const pedacos: string[] = []
  if (typeof caso.tempoMs === 'number') pedacos.push(`${caso.tempoMs} ms`)
  if (typeof caso.memoriaKb === 'number') {
    pedacos.push(
      caso.memoriaKb >= 1024
        ? `${(caso.memoriaKb / 1024).toFixed(1)} MB`
        : `${caso.memoriaKb} KB`,
    )
  }
  return pedacos.length > 0 ? pedacos.join(' · ') : null
}

function Valor({ rotulo, texto }: { rotulo: string; texto: string }) {
  return (
    <span className="inline-flex items-baseline gap-1">
      <span className="text-muted">{rotulo}</span>
      <code className="whitespace-pre-wrap rounded bg-surface-2 px-1.5 py-0.5 font-mono text-text">
        {texto}
      </code>
    </span>
  )
}

function LinhaDoCaso({ caso }: { caso: ResultadoCaso }) {
  const tempo = recursos(caso)
  return (
    <li className="rounded border border-border bg-bg px-3 py-2">
      <div className="flex flex-wrap items-center gap-2">
        {caso.passou ? (
          <Check className="size-4 shrink-0 text-success" aria-hidden="true" focusable="false" />
        ) : (
          <X className="size-4 shrink-0 text-danger" aria-hidden="true" focusable="false" />
        )}
        <span className="text-sm font-semibold text-text">Caso {caso.numero}</span>
        {!caso.passou && caso.mensagem && (
          <span className="text-sm text-danger">{caso.mensagem}</span>
        )}
      </div>
      {caso.entrada !== undefined && (
        <div className="mt-1 flex flex-wrap items-baseline gap-x-4 gap-y-1 text-sm">
          <Valor rotulo="entrada:" texto={caso.entrada || '(vazia)'} />
          <Valor rotulo="esperado:" texto={caso.saidaEsperada ?? ''} />
          <Valor rotulo="sua saída:" texto={caso.saidaUsuario ?? '(sem saída)'} />
          {tempo && <span className="text-muted">{tempo}</span>}
        </div>
      )}
    </li>
  )
}

/**
 * Painel do botão Executar (doc 05 §4.1): erro de compilação em destaque ou
 * o caso a caso. Caso oculto só tem numero/passou/mensagem — o componente
 * nunca desenha o que a API não mandou (R9).
 */
function ResultadoDaExecucao({ execucao }: { execucao: ExecucaoResultado }) {
  if (!execucao.compilou) {
    return (
      <div role="alert" className="rounded-md border border-danger bg-danger/10 p-4">
        <p className="text-sm font-semibold text-danger">
          Não compilou — corrija e execute de novo:
        </p>
        <pre className="m-0 mt-2 overflow-x-auto whitespace-pre-wrap rounded border border-border bg-code-bg p-3 font-mono text-sm text-text">
          {execucao.erroCompilacao ?? 'Erro de compilação.'}
        </pre>
      </div>
    )
  }

  const total = execucao.resultados.length
  const passaram = execucao.resultados.filter((caso) => caso.passou).length
  return (
    <div role="status" className="rounded-md border border-border bg-surface p-4">
      <p
        className={`m-0 text-sm font-semibold ${
          passaram === total ? 'text-success' : 'text-danger'
        }`}
      >
        {passaram} de {total} {total === 1 ? 'caso passou' : 'casos passaram'}
      </p>
      <ul className="m-0 mt-2 flex list-none flex-col gap-2 p-0">
        {execucao.resultados.map((caso) => (
          <LinhaDoCaso key={caso.numero} caso={caso} />
        ))}
      </ul>
    </div>
  )
}

export function DesafioDeCodigo({
  exercicio,
  travado,
  codigoFonte = '',
  aoMudarCodigo,
  executando = false,
  execucao = null,
  aoExecutar,
}: PropsDoTipo) {
  const casos = exercicio.casosVisiveis ?? []
  return (
    <section aria-label="Escreva o seu código" className="flex flex-col gap-4">
      {/* key por exercício: trocar de exercício remonta o Monaco com o novo esqueleto. */}
      <EditorDeCodigo
        key={exercicio.codigo}
        valor={exercicio.esqueleto ?? ''}
        aoMudar={(codigo) => aoMudarCodigo?.(codigo)}
        somenteLeitura={travado}
      />

      {casos.length > 0 && (
        <div className="rounded-md border border-border bg-surface p-4">
          <h2 className="m-0 text-sm font-semibold uppercase text-muted">Casos de teste</h2>
          <ul className="m-0 mt-2 flex list-none flex-col gap-1 p-0">
            {casos.map((caso, indice) => (
              <li
                key={indice}
                className="flex flex-wrap items-center gap-x-2 gap-y-1 text-sm text-text"
              >
                <span className="font-semibold text-muted">Caso {indice + 1}:</span>
                <span className="text-muted">entrada</span>
                <code className="rounded bg-surface-2 px-1.5 py-0.5 font-mono">
                  {caso.entrada || '(vazia)'}
                </code>
                <span className="text-muted">→ esperado</span>
                <code className="rounded bg-surface-2 px-1.5 py-0.5 font-mono">
                  {caso.saidaEsperada || '(vazia)'}
                </code>
              </li>
            ))}
          </ul>
        </div>
      )}

      <div className="flex flex-wrap items-center gap-3">
        <Botao
          variante="secundario"
          onClick={() => aoExecutar?.()}
          disabled={travado || codigoFonte.trim().length === 0}
          carregando={executando}
        >
          <span className="inline-flex items-center gap-2">
            <Play className="size-4" aria-hidden="true" focusable="false" />
            Executar
          </span>
        </Botao>
        <p className="m-0 text-sm text-muted">
          Roda só nos casos visíveis — não conta como resposta.
        </p>
      </div>

      {execucao && <ResultadoDaExecucao execucao={execucao} />}
    </section>
  )
}

export default DesafioDeCodigo
