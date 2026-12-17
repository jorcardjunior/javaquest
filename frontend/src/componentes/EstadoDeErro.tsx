import { TriangleAlert } from 'lucide-react'
import Botao from './Botao'

type Props = {
  titulo?: string
  mensagem?: string
  aoTentarDeNovo?: () => void
}

export function EstadoDeErro({
  titulo = 'Não consegui falar com o servidor',
  mensagem = 'Tentar de novo',
  aoTentarDeNovo,
}: Props) {
  return (
    <div
      role="alert"
      className="flex min-h-48 flex-col items-center justify-center gap-3 rounded-md border border-danger bg-surface p-6 text-center"
    >
      <TriangleAlert className="size-8 text-danger" aria-hidden="true" focusable="false" />
      <div className="flex flex-col gap-1">
        <p className="text-base font-semibold text-text">{titulo}</p>
        <p className="text-base text-muted">{mensagem}</p>
      </div>
      {aoTentarDeNovo && (
        <Botao variante="secundario" onClick={aoTentarDeNovo}>
          Tentar de novo
        </Botao>
      )}
    </div>
  )
}

export default EstadoDeErro
