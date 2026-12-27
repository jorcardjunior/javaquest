import { useEffect, useRef } from 'react'
import Botao from './Botao'

/**
 * Diálogo de confirmação de saída de uma sessão (doc 04 seção 6 — diálogo
 * acessível: foco no primeiro botão ao abrir, Escape cancela no chamador).
 * Usado pelo ExercicioPage e pela sessão de revisão da RevisaoPage.
 */
export function DialogoSaida({
  aoConfirmar,
  aoCancelar,
}: {
  aoConfirmar: () => void
  aoCancelar: () => void
}) {
  const primeiroBotao = useRef<HTMLButtonElement>(null)
  useEffect(() => {
    primeiroBotao.current?.focus()
  }, [])

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-bg/80 p-4">
      <div
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="titulo-saida"
        aria-describedby="texto-saida"
        className="w-full max-w-sm rounded-md border border-border bg-surface p-5 shadow-float"
      >
        <h2 id="titulo-saida" className="text-lg font-bold text-text">
          Sair da sessão?
        </h2>
        <p id="texto-saida" className="mt-2 text-sm text-muted">
          O progresso das respostas já feitas fica salvo.
        </p>
        <div className="mt-5 flex justify-end gap-3">
          <Botao ref={primeiroBotao} variante="secundario" onClick={aoCancelar}>
            Continuar aqui
          </Botao>
          <Botao variante="perigo" onClick={aoConfirmar}>
            Sair
          </Botao>
        </div>
      </div>
    </div>
  )
}

export default DialogoSaida
