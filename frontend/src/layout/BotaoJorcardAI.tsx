import { useState, type FormEvent } from 'react'
import { Sparkles, X } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { buscar } from '../api/cliente'
import type { TraveiRequest, TutorDto } from '../api/tipos'
import RespostaDoTutor from '../componentes/exercicio/RespostaDoTutor'

type Props = {
  /** Código do exercício (tela de exercício): com ele, o painel pergunta ao
   * tutor sobre o exercício; sem ele, o clique leva à página `/tutor`. */
  codigoExercicio?: string
}

/**
 * Jorcard-AI (pedido do Jorge, 2027-01-01 — contrato em DECISOES): botão
 * flutuante da IA no canto da tela.
 *
 * Na tela de exercício (não-boss) o clique abre um painel com campo de
 * pergunta — a pergunta vai para `POST /api/tutor/travei` (`{codigoExercicio,
 * mensagem}`) com as guardas de sempre (10/min, anti-spoiler, fallback
 * offline); a resposta sai pelo `RespostaDoTutor`. No boss e nas demais
 * páginas o clique leva a `/tutor` ("Minha IA" + status). A página `/tutor`
 * não monta o botão (política do Layout). A IA conhece a lição e o código do
 * exercício (`TutorService.cabecalho` no backend). Quem monta passa
 * `key={codigoExercicio}` para o estado zerar ao trocar de exercício
 * (a pergunta é do exercício anterior — some ao trocar, como o "Travei").
 */
export function BotaoJorcardAI({ codigoExercicio }: Props) {
  const navigate = useNavigate()
  const [aberto, setAberto] = useState(false)
  const [pergunta, setPergunta] = useState('')
  const [emAndamento, setEmAndamento] = useState(false)
  const [resposta, setResposta] = useState<TutorDto | null>(null)
  const [erro, setErro] = useState<string | null>(null)

  const temContexto = codigoExercicio !== undefined && codigoExercicio.trim().length > 0

  const aoClicar = () => {
    if (temContexto) setAberto((valor) => !valor)
    else navigate('/tutor')
  }

  const perguntar = async (evento: FormEvent) => {
    evento.preventDefault()
    const texto = pergunta.trim()
    if (!texto || emAndamento || !temContexto) return
    setEmAndamento(true)
    setErro(null)
    try {
      const pedido: TraveiRequest = { codigoExercicio, mensagem: texto }
      const dto = await buscar<TutorDto>('/api/tutor/travei', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(pedido),
      })
      setResposta(dto)
      setPergunta('')
    } catch (falha) {
      setErro(falha instanceof Error ? falha.message : 'Não consegui falar com o tutor.')
    } finally {
      setEmAndamento(false)
    }
  }

  return (
    <div className="fixed bottom-20 right-4 z-20 flex flex-col items-end gap-2 lg:bottom-6 lg:right-6">
      {aberto && temContexto && (
        <section
          aria-label="Jorcard-AI"
          className="flex w-80 max-w-[calc(100vw-2rem)] flex-col gap-2 rounded-lg border border-border bg-surface p-4 shadow-float"
        >
          <div className="flex items-center justify-between gap-2">
            <p className="m-0 text-sm font-semibold text-primary">Jorcard-AI</p>
            <button
              type="button"
              aria-label="Fechar o Jorcard-AI"
              onClick={() => setAberto(false)}
              className="inline-flex size-8 items-center justify-center rounded-md text-muted transition-colors hover:text-text"
            >
              <X className="size-4" aria-hidden="true" focusable="false" />
            </button>
          </div>
          <p className="m-0 text-xs text-muted">
            Pergunte sobre este exercício — a IA conhece a lição e o código.
          </p>
          <form className="flex items-center gap-2" onSubmit={(evento) => void perguntar(evento)}>
            <label className="sr-only" htmlFor="pergunta-jorcard-ai">
              Pergunta para o Jorcard-AI
            </label>
            <input
              id="pergunta-jorcard-ai"
              value={pergunta}
              onChange={(evento) => setPergunta(evento.target.value)}
              maxLength={500}
              placeholder="Ex.: o que é uma variável?"
              className="min-h-11 min-w-0 flex-1 rounded-md border border-border bg-surface-2 px-3 text-base text-text placeholder:text-muted"
            />
            <button
              type="submit"
              disabled={emAndamento || pergunta.trim().length === 0}
              className="min-h-11 shrink-0 rounded-md bg-primary px-3 text-sm font-semibold text-on-primary transition-opacity disabled:opacity-50"
            >
              Perguntar
            </button>
          </form>
          <RespostaDoTutor
            titulo="Tutor"
            resposta={resposta}
            carregando={emAndamento}
            erro={erro}
          />
        </section>
      )}
      <button
        type="button"
        onClick={aoClicar}
        aria-expanded={temContexto ? aberto : undefined}
        aria-label={
          temContexto ? 'Jorcard-AI — perguntar sobre o exercício' : 'Jorcard-AI — abrir a IA'
        }
        className="inline-flex min-h-12 items-center gap-2 rounded-full bg-linear-to-br from-info to-n3 px-4 text-base font-semibold text-white shadow-float transition-transform hover:scale-105"
      >
        <Sparkles className="size-5" aria-hidden="true" focusable="false" />
        Jorcard-AI
      </button>
    </div>
  )
}

export default BotaoJorcardAI