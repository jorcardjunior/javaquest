import { useEffect, useRef, useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { Sparkles, X } from 'lucide-react'
import Chip from '../componentes/Chip'
import { useChatTutor } from './chatTutorContexto'

type Props = {
  /** Código do exercício (tela de exercício): com ele a pergunta leva o
   * contexto do exercício + lição do módulo; sem ele, a pergunta é geral. */
  codigoExercicio?: string
}

/**
 * Jorcard-AI — chat flutuante (pedido do Jorge, 2027-01-01; contrato em
 * DECISOES): o botão abre o painel de conversa em QUALQUER tela. A conversa
 * vive no {@link ChatTutorProvider} (compartilhada entre telas — sessão do
 * app); em exercício a pergunta leva o código (contexto + lição), fora dele
 * é geral. O painel traz "Configurar minha IA" → /tutor. Esconder na página
 * /tutor é política do Layout.
 */
export function BotaoJorcardAI({ codigoExercicio }: Props) {
  const { mensagens, aberto, emAndamento, erro, alternar, perguntar, limpar } = useChatTutor()
  const [rascunho, setRascunho] = useState('')
  const conversa = useRef<HTMLDivElement | null>(null)

  // Rolagem: mensagem nova leva a conversa até o fim.
  useEffect(() => {
    if (aberto && conversa.current) {
      conversa.current.scrollTop = conversa.current.scrollHeight
    }
  }, [aberto, mensagens.length])

  const aoEnviar = (evento: FormEvent) => {
    evento.preventDefault()
    const texto = rascunho.trim()
    if (!texto || emAndamento) return
    setRascunho('')
    void perguntar(texto, codigoExercicio)
  }

  return (
    <div className="fixed bottom-20 right-4 z-20 flex flex-col items-end gap-2 lg:bottom-6 lg:right-6">
      {aberto && (
        <section
          aria-label="Jorcard-AI"
          className="flex w-80 max-w-[calc(100vw-2rem)] flex-col gap-2 rounded-lg border border-border bg-surface p-4 shadow-float"
        >
          <div className="flex items-center justify-between gap-2">
            <p className="m-0 inline-flex items-center gap-1.5 text-sm font-semibold text-primary">
              <Sparkles className="size-4" aria-hidden="true" focusable="false" />
              Jorcard-AI
            </p>
            <div className="flex items-center gap-1">
              {mensagens.length > 0 && (
                <button
                  type="button"
                  onClick={limpar}
                  className="rounded-md px-2 py-1 text-xs font-medium text-muted transition-colors hover:text-text"
                >
                  Limpar conversa
                </button>
              )}
              <button
                type="button"
                aria-label="Fechar o Jorcard-AI"
                onClick={alternar}
                className="inline-flex size-8 items-center justify-center rounded-md text-muted transition-colors hover:text-text"
              >
                <X className="size-4" aria-hidden="true" focusable="false" />
              </button>
            </div>
          </div>

          <div
            ref={conversa}
            role="log"
            aria-label="Conversa com o Jorcard-AI"
            className="flex max-h-64 min-h-16 flex-col gap-2 overflow-y-auto"
          >
            {mensagens.length === 0 && !emAndamento && (
              <p className="m-0 text-xs text-muted">
                {codigoExercicio
                  ? 'Pergunte sobre este exercício — ela conhece a lição e o código.'
                  : 'Pergunte qualquer coisa sobre Java e lógica — ela responde com exemplos simples.'}
              </p>
            )}
            {mensagens.map((mensagem) =>
              mensagem.autor === 'aluno' ? (
                <div
                  key={mensagem.id}
                  className="max-w-[85%] self-end rounded-lg rounded-br-sm border border-primary/40 bg-primary/10 px-3 py-2 text-sm text-text"
                >
                  {mensagem.texto}
                </div>
              ) : (
                <div
                  key={mensagem.id}
                  className="flex max-w-[85%] flex-col gap-1 self-start rounded-lg rounded-bl-sm border border-border bg-surface-2 px-3 py-2 text-sm text-text"
                >
                  {mensagem.modo && (
                    <Chip tom={mensagem.modo === 'IA' ? 'info' : 'neutro'}>
                      {mensagem.modo === 'IA' ? 'IA' : 'Curado'}
                    </Chip>
                  )}
                  <span className="whitespace-pre-line">{mensagem.texto}</span>
                </div>
              ),
            )}
            {emAndamento && (
              <p
                className="m-0 self-start rounded-lg border border-border bg-surface-2 px-3 py-2 text-sm text-muted"
                role="status"
              >
                O tutor está pensando…
              </p>
            )}
            {erro && (
              <p
                role="alert"
                className="m-0 rounded-lg border border-danger/40 bg-danger/10 px-3 py-2 text-sm text-danger"
              >
                {erro}
              </p>
            )}
          </div>

          <form className="flex items-center gap-2" onSubmit={aoEnviar}>
            <label className="sr-only" htmlFor="pergunta-jorcard-ai">
              Pergunta para o Jorcard-AI
            </label>
            <input
              id="pergunta-jorcard-ai"
              value={rascunho}
              onChange={(evento) => setRascunho(evento.target.value)}
              maxLength={500}
              placeholder="Escreva sua pergunta…"
              className="min-h-11 min-w-0 flex-1 rounded-md border border-border bg-surface-2 px-3 text-base text-text placeholder:text-muted"
            />
            <button
              type="submit"
              disabled={emAndamento || rascunho.trim().length === 0}
              className="min-h-11 shrink-0 rounded-md bg-primary px-3 text-sm font-semibold text-on-primary transition-opacity disabled:opacity-50"
            >
              Perguntar
            </button>
          </form>

          <Link
            to="/tutor"
            className="text-xs font-medium text-muted underline-offset-2 transition-colors hover:text-text hover:underline"
          >
            Configurar minha IA
          </Link>
        </section>
      )}
      <button
        type="button"
        onClick={alternar}
        aria-expanded={aberto}
        aria-label="Jorcard-AI — abrir o chat"
        className="inline-flex min-h-12 items-center gap-2 rounded-full bg-linear-to-br from-info to-n3 px-4 text-base font-semibold text-white shadow-float transition-transform hover:scale-105"
      >
        <Sparkles className="size-5" aria-hidden="true" focusable="false" />
        Jorcard-AI
      </button>
    </div>
  )
}

export default BotaoJorcardAI