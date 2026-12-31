import type { TutorDto } from '../../api/tipos'
import Chip from '../Chip'

type Props = {
  /** Título visual do bloco (ex.: "Tutor" ou "Entendendo o engano"). */
  titulo: string
  /** Resposta do tutor (null enquanto carrega ou quando falhou). */
  resposta: TutorDto | null
  carregando: boolean
  /** Mensagem quando a chamada falhou (ex.: rate limit — doc 05 §4.4). */
  erro: string | null
  className?: string
}

/**
 * Apresentação do tutor (doc 05 §4.4 / doc 03 §10 — EVOLUCAO-3 E3-8):
 * compartilhada entre "Travei" (perguntas socráticas) e "explique este erro"
 * (explicação do engano). Mostra quem respondeu (curado/offline ou IA) e as
 * 1 a 3 mensagens. Como a dica, a resposta chega de forma assíncrona: a
 * região viva anuncia sem depender de foco.
 */
export function RespostaDoTutor({ titulo, resposta, carregando, erro, className }: Props) {
  if (!carregando && !resposta && !erro) return null

  return (
    <div
      className={[
        'rounded-md border px-4 py-3',
        erro ? 'border-danger/40 bg-danger/10' : 'border-primary/40 bg-primary/10',
        className,
      ].join(' ')}
    >
      <div className="flex items-center gap-2">
        <p
          className={[
            'm-0 text-sm font-semibold',
            erro ? 'text-danger' : 'text-primary',
          ].join(' ')}
        >
          {titulo}
        </p>
        {resposta && (
          <Chip tom={resposta.modo === 'IA' ? 'info' : 'neutro'}>
            {resposta.modo === 'IA' ? 'IA' : 'Curado'}
          </Chip>
        )}
      </div>

      {carregando && (
        <p className="mt-1 text-base text-muted" role="status">
          O tutor está pensando…
        </p>
      )}

      {erro && (
        <p role="alert" className="mt-1 text-sm text-danger">
          {erro}
        </p>
      )}

      {resposta && (
        <ul className="m-0 mt-2 flex list-none flex-col gap-1.5 p-0">
          {resposta.mensagens.map((mensagem, indice) => (
            <li key={indice} className="text-base text-text">
              {mensagem}
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

export default RespostaDoTutor
