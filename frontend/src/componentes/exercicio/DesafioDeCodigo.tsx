import { Check, Play, X } from 'lucide-react'
import { useState } from 'react'
import type { ExecucaoResultado, ResultadoCaso } from '../../api/tipos'
import Botao from '../Botao'
import EditorDeCodigo from './EditorDeCodigo'
import { PlanejamentoDeEtapas } from './PlanejamentoDeEtapas'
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

/**
 * Mesma normalização da comparação de resposta (doc 05 §4.1): CRLF→LF e sem
 * espaços em branco do fim — usada na comparação previsão × saída do POE
 * (EVOLUCAO-3 E3-2).
 */
function normalizarSaida(texto: string): string {
  return texto.replace(/\r\n/g, '\n').replace(/\s+$/, '')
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

function LinhaDoCaso({
  caso,
  previsao,
}: {
  caso: ResultadoCaso
  /** O que o usuário previu para este caso antes do Executar (POE, E3-2). */
  previsao?: string
}) {
  const tempo = recursos(caso)
  const previu = typeof previsao === 'string' && previsao.trim().length > 0
  const bateu = previu && normalizarSaida(previsao) === normalizarSaida(caso.saidaUsuario ?? '')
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
      {previu && (
        <p className={`m-0 mt-1 text-sm ${bateu ? 'text-success' : 'text-danger'}`}>
          {bateu
            ? 'Sua previsão bateu com a sua saída.'
            : 'Sua previsão não bateu — compare com a sua saída acima.'}
        </p>
      )}
    </li>
  )
}

/**
 * Painel do botão Executar (doc 05 §4.1): erro de compilação em destaque ou
 * o caso a caso. Caso oculto só tem numero/passou/mensagem — o componente
 * nunca desenha o que a API não mandou (R9).
 */
function ResultadoDaExecucao({
  execucao,
  previsoes,
}: {
  execucao: ExecucaoResultado
  /** Previsões por caso visível (índice = numero do caso - 1), POE do E3-2. */
  previsoes: string[]
}) {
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
          <LinhaDoCaso
            key={caso.numero}
            caso={caso}
            previsao={previsoes[caso.numero - 1]}
          />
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
  resultado,
}: PropsDoTipo) {
  const casos = exercicio.casosVisiveis ?? []
  // POE (E3-2): o que o usuário prevê que cada caso visível imprime,
  // antes do primeiro Executar.
  const [previsoes, setPrevisoes] = useState<string[]>([])

  // Mudar o código ou o exercício invalida as previsões (mesmo espírito de
  // descartar o resultado da execução: o que se previu já não vale).
  // Ajuste durante o render (não em effect — lint react(set-state-in-effect)):
  // ao detectar a mudança, React re-executa o componente antes de pintar.
  const contexto = `${exercicio.codigo}|${codigoFonte}`
  const [contextoAnterior, setContextoAnterior] = useState(contexto)
  if (contexto !== contextoAnterior) {
    setContextoAnterior(contexto)
    setPrevisoes([])
  }

  function prever(indice: number, texto: string) {
    setPrevisoes((atual) => {
      const novas = [...atual]
      novas[indice] = texto
      return novas
    })
  }

  // Modo previsão: antes do primeiro Executar e antes da resposta — depois
  // do Executar, o painel dos casos assume (esperado + comparação).
  const modoPrevisao = casos.length > 0 && !execucao && !resultado

  return (
    <section aria-label="Escreva o seu código" className="flex flex-col gap-4">
      {/* Planejamento (E3-4): decompor antes de codar — sem correção.
          key por exercício: trocar de exercício remonta com as novas etapas. */}
      {exercicio.etapas && exercicio.etapas.length >= 2 && (
        <PlanejamentoDeEtapas
          key={exercicio.codigo}
          etapas={exercicio.etapas}
          travado={travado}
        />
      )}

      {/* key por exercício: trocar de exercício remonta o Monaco com o novo
          valor inicial — CORRIJA abre com o código COM BUG (E3-5); CODIGO,
          com o esqueleto (ou vazio — fading, E3-4). */}
      <EditorDeCodigo
        key={exercicio.codigo}
        valor={exercicio.tipo === 'CORRIJA'
          ? (exercicio.codigoFonte ?? '')
          : (exercicio.esqueleto ?? '')}
        aoMudar={(codigo) => aoMudarCodigo?.(codigo)}
        somenteLeitura={travado}
      />

      {modoPrevisao && (
        <div className="rounded-md border border-border bg-surface p-4">
          <h2 className="m-0 text-sm font-semibold uppercase text-muted">Casos de teste</h2>
          <p className="m-0 mt-1 text-sm text-muted">
            Preveja o que o seu código imprime em cada caso — a saída esperada
            só aparece depois do Executar.
          </p>
          <ul className="m-0 mt-2 flex list-none flex-col gap-2 p-0">
            {casos.map((caso, indice) => (
              <li key={indice}>
                <label className="flex flex-wrap items-center gap-x-2 gap-y-1 text-sm text-text">
                  <span className="font-semibold text-muted">Caso {indice + 1}:</span>
                  <span className="text-muted">entrada</span>
                  <code className="rounded bg-surface-2 px-1.5 py-0.5 font-mono">
                    {caso.entrada || '(vazia)'}
                  </code>
                  <span className="text-muted">→ sua saída:</span>
                  <input
                    type="text"
                    value={previsoes[indice] ?? ''}
                    onChange={(evento) => prever(indice, evento.target.value)}
                    disabled={travado}
                    aria-label={`Sua previsão da saída do caso ${indice + 1}`}
                    placeholder="o que o seu código imprime?"
                    className="min-h-9 flex-1 rounded-md border border-border bg-bg px-2 py-1 font-mono text-text placeholder:text-muted focus:border-primary"
                  />
                </label>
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

      {execucao && <ResultadoDaExecucao execucao={execucao} previsoes={previsoes} />}
    </section>
  )
}

export default DesafioDeCodigo
