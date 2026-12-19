import { useEffect, useRef } from 'react'
import Botao from './Botao'

const CORES_CONFETE = [
  'bg-primary',
  'bg-success',
  'bg-info',
  'bg-warning',
  'bg-danger',
  'bg-n1',
  'bg-n2',
  'bg-n3',
]

/** Posições fixas (sem aleatoriedade no render — doc 04, seção 4.8). */
const PECAS = Array.from({ length: 24 }, (_, indice) => ({
  esquerda: `${(indice * 41 + 7) % 100}%`,
  atraso: `${(indice % 8) * 0.08}`,
  cor: CORES_CONFETE[indice % CORES_CONFETE.length],
  duracao: `${0.9 + (indice % 5) * 0.06}`,
}))

function semMovimento(): boolean {
  return window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false
}

/** Confete leve (1,2 s); não renderiza com prefers-reduced-motion. */
export function Confete() {
  if (semMovimento()) return null
  return (
    <div
      data-testid="confete"
      aria-hidden="true"
      className="pointer-events-none fixed inset-0 z-40 overflow-hidden"
    >
      {PECAS.map((peca) => (
        <span
          key={`${peca.esquerda}-${peca.atraso}`}
          className={`absolute top-0 size-2 rounded-sm ${peca.cor}`}
          style={{
            left: peca.esquerda,
            animation: `cair ${peca.duracao}s ease-in forwards`,
            animationDelay: `${peca.atraso}s`,
          }}
        />
      ))}
    </div>
  )
}

type Props = {
  titulo: string
  xp: number
  aoContinuar: () => void
}

/**
 * Tela cheia curta de celebração: confete, título, XP e Continuar.
 * Pulável com toque (doc 04, seção 4.8).
 */
export function Celebracao({ titulo, xp, aoContinuar }: Props) {
  const primeiroBotao = useRef<HTMLButtonElement>(null)

  useEffect(() => {
    primeiroBotao.current?.focus()
  }, [])

  useEffect(() => {
    function aoTeclar(evento: KeyboardEvent) {
      if (evento.key === 'Escape') aoContinuar()
    }
    window.addEventListener('keydown', aoTeclar)
    return () => window.removeEventListener('keydown', aoTeclar)
  }, [aoContinuar])

  return (
    <>
      <Confete />
      <button
        type="button"
        aria-label="Pular celebração"
        onClick={aoContinuar}
        className="fixed inset-0 z-30 cursor-default bg-bg/85"
      />
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby="titulo-celebracao"
        className="pointer-events-none fixed inset-0 z-50 flex items-center justify-center p-4"
      >
        <div className="pointer-events-auto w-full max-w-sm rounded-md border border-warning/40 bg-surface p-6 text-center shadow-float">
          <h1 id="titulo-celebracao" className="text-2xl font-bold text-text">
            {titulo}
          </h1>
          <p className="mt-2 text-xl font-semibold text-primary">+{xp} XP</p>
          <Botao ref={primeiroBotao} className="mt-5 w-full" onClick={aoContinuar}>
            Continuar
          </Botao>
        </div>
      </div>
    </>
  )
}

export default Celebracao
