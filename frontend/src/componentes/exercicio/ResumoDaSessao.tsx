import { Trophy } from 'lucide-react'
import Botao from '../Botao'

type Props = {
  acertos: number
  total: number
  xpGanho: number
  tempoMs: number
  streakAtual: number
  conquistas: string[]
  erros: string[]
  aoProximaSessao: () => void
  aoVoltarATrilha: () => void
}

export function formatarTempo(ms: number): string {
  const segundos = Math.max(0, Math.round(ms / 1000))
  const minutos = Math.floor(segundos / 60)
  return `${minutos}:${String(segundos % 60).padStart(2, '0')}`
}

export function ResumoDaSessao({
  acertos,
  total,
  xpGanho,
  tempoMs,
  streakAtual,
  conquistas,
  erros,
  aoProximaSessao,
  aoVoltarATrilha,
}: Props) {
  const percentual = total > 0 ? Math.round((acertos / total) * 100) : 0

  return (
    <section
      aria-label="Sessão concluída"
      className="mx-auto flex w-full max-w-2xl flex-col gap-6 rounded-md border border-border bg-surface p-6"
    >
      <div>
        <h1 className="text-2xl font-bold text-text">Sessão concluída</h1>
        <p className="mt-1 text-sm text-muted">
          {acertos} de {total} acertos
        </p>
      </div>

      <div>
        <div className="flex justify-between text-sm">
          <span className="text-muted">Acertos</span>
          <span className="font-semibold text-text">
            {acertos}/{total}
          </span>
        </div>
        <div
          role="progressbar"
          aria-valuenow={percentual}
          aria-valuemin={0}
          aria-valuemax={100}
          aria-label="Acertos da sessão"
          className="mt-2 h-3 overflow-hidden rounded-full bg-surface-2"
        >
          <div className="h-full rounded-full bg-primary" style={{ width: `${percentual}%` }} />
        </div>
      </div>

      <dl className="grid grid-cols-3 gap-4">
        <div>
          <dt className="text-sm text-muted">XP ganho</dt>
          <dd className="m-0 text-xl font-semibold text-primary">+{xpGanho} XP</dd>
        </div>
        <div>
          <dt className="text-sm text-muted">Tempo</dt>
          <dd className="m-0 text-xl font-semibold text-text">{formatarTempo(tempoMs)}</dd>
        </div>
        <div>
          <dt className="text-sm text-muted">Streak</dt>
          <dd className="m-0 text-xl font-semibold text-text">{streakAtual}</dd>
        </div>
      </dl>

      {conquistas.length > 0 && (
        <div>
          <h2 className="text-sm font-semibold uppercase text-muted">Conquistas novas</h2>
          <ul aria-label="Conquistas novas" className="m-0 mt-2 flex list-none flex-col gap-2 p-0">
            {conquistas.map((nome) => (
              <li
                key={nome}
                className="flex items-center gap-2 rounded-md border border-warning/40 bg-warning/10 px-3 py-2 text-sm text-text"
              >
                <Trophy className="size-4 shrink-0 text-warning" aria-hidden="true" focusable="false" />
                {nome}
              </li>
            ))}
          </ul>
        </div>
      )}

      {erros.length > 0 && (
        <div>
          <h2 className="text-sm font-semibold uppercase text-muted">Voltam na revisão</h2>
          <ul aria-label="Exercícios para revisão" className="m-0 mt-2 flex list-none flex-col gap-1 p-0">
            {erros.map((enunciado) => (
              <li key={enunciado} className="text-sm text-muted">
                {enunciado}
              </li>
            ))}
          </ul>
        </div>
      )}

      <div className="flex flex-wrap justify-end gap-3">
        <Botao variante="secundario" onClick={aoVoltarATrilha}>
          Voltar à trilha
        </Botao>
        <Botao onClick={aoProximaSessao}>Próxima sessão</Botao>
      </div>
    </section>
  )
}

export default ResumoDaSessao
