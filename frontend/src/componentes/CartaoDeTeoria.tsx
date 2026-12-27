import { Flame, RefreshCw, Trophy } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import type { CartaoHoje, CartaoResultado } from '../api/tipos'
import Botao from './Botao'
import Chip from './Chip'

type Props = {
  cartao: CartaoHoje
  /**
   * `null` até o usuário declarar; depois do POST, o resultado. A resposta do
   * cartão só aparece aqui — nunca antes de o usuário responder (R9;
   * doc 03 seção 9.2). O cartão é renderizado com `key={cartao.codigo}` para
   * o estado interno zerar a cada cartão novo.
   */
  resultado: CartaoResultado | null
  enviando: boolean
  erro: string | null
  aoDeclarar: (acertou: boolean) => void
  aoProximo: () => void
}

/**
 * Cartão de teoria que vira (doc 03 seções 9.1/9.4): frente com a pergunta,
 * verso com a declaração ("Errei"/"Acertei") e, só depois do POST, a resposta
 * com a caixa do Leitner. Sem animação de virar: a troca é instantânea
 * (doc 04 seção 2.3 — `prefers-reduced-motion` sempre respeitado).
 */
export function CartaoDeTeoria({
  cartao,
  resultado,
  enviando,
  erro,
  aoDeclarar,
  aoProximo,
}: Props) {
  const [virado, setVirado] = useState(false)
  const botaoErrei = useRef<HTMLButtonElement>(null)
  const botaoProximo = useRef<HTMLButtonElement>(null)

  // Ao virar, o foco vai para a primeira ação do verso; ao receber o
  // resultado, para "Próximo cartão" (mesma ideia do Continuar do doc 04 4.3).
  useEffect(() => {
    if (resultado) {
      botaoProximo.current?.focus()
    } else if (virado) {
      botaoErrei.current?.focus()
    }
  }, [virado, resultado])

  return (
    <section
      aria-labelledby="pergunta-do-cartao"
      className="rounded-md border border-border bg-surface p-4"
    >
      <div className="flex flex-wrap items-center gap-2">
        <Chip tom="neutro">{cartao.moduloCodigo}</Chip>
        {cartao.novo ? (
          <Chip tom="primario">Novo</Chip>
        ) : (
          cartao.caixa != null && <Chip tom="neutro">Caixa {cartao.caixa}</Chip>
        )}
        {cartao.conceitos.map((conceito) => (
          <Chip key={conceito} tom="info">
            {conceito}
          </Chip>
        ))}
      </div>

      <h2 id="pergunta-do-cartao" className="mt-3 text-lg font-semibold text-text">
        {cartao.pergunta}
      </h2>

      {!virado && (
        <Botao className="mt-4" onClick={() => setVirado(true)}>
          <RefreshCw className="size-4" aria-hidden="true" focusable="false" />
          Virar cartão
        </Botao>
      )}

      {virado && !resultado && (
        <div className="mt-4">
          <p className="text-base text-muted">
            Lembrou da resposta? Declare primeiro — a resposta aparece depois da
            sua declaração. É a sua memória que está sendo treinada.
          </p>
          {erro && (
            <p
              role="alert"
              className="mt-3 rounded-md border border-danger bg-danger/10 px-4 py-3 text-sm text-danger"
            >
              {erro}
            </p>
          )}
          <div className="mt-3 flex flex-wrap gap-3">
            <Botao
              ref={botaoErrei}
              variante="secundario"
              disabled={enviando}
              onClick={() => aoDeclarar(false)}
            >
              Errei
            </Botao>
            <Botao
              variante="primario"
              disabled={enviando}
              carregando={enviando}
              onClick={() => aoDeclarar(true)}
            >
              Acertei
            </Botao>
          </div>
        </div>
      )}

      {resultado && (
        <div aria-live="polite" className="mt-4">
          <p className="text-sm font-semibold uppercase text-muted">Resposta</p>
          <p className="mt-1 rounded-md border border-border bg-bg p-3 text-base text-text">
            {resultado.resposta}
          </p>
          <p className="mt-3 flex items-center gap-2 text-base text-text">
            {resultado.dominado ? (
              <>
                <Trophy className="size-5 shrink-0 text-warning" aria-hidden="true" focusable="false" />
                Cartão dominado — ele sai da revisão!
              </>
            ) : (
              <>
                Caixa {resultado.caixa} · próxima revisão em{' '}
                {formatarData(resultado.proximaRevisao ?? '')}
              </>
            )}
          </p>
          <p className="mt-1 flex items-center gap-1.5 text-sm text-muted">
            <Flame className="size-4 shrink-0 text-primary" aria-hidden="true" focusable="false" />
            {resultado.streakAtual}{' '}
            {resultado.streakAtual === 1 ? 'dia seguido' : 'dias seguidos'}
          </p>
          <Botao ref={botaoProximo} className="mt-4" onClick={aoProximo}>
            Próximo cartão
          </Botao>
        </div>
      )}
    </section>
  )
}

/** AAAA-MM-DD → DD/MM/AAAA; devolve o texto original se não for data válida. */
function formatarData(iso: string): string {
  const partes = iso.split('-')
  if (partes.length !== 3) return iso
  const [ano, mes, dia] = partes.map(Number)
  if (!Number.isInteger(ano) || !Number.isInteger(mes) || !Number.isInteger(dia)) return iso
  if (mes < 1 || mes > 12 || dia < 1 || dia > 31) return iso
  return `${String(dia).padStart(2, '0')}/${String(mes).padStart(2, '0')}/${ano}`
}

export default CartaoDeTeoria
