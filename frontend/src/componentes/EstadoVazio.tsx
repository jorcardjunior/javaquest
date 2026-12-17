import { Inbox } from 'lucide-react'
import type { ReactNode } from 'react'

type Props = {
  titulo: string
  mensagem?: string
  acao?: ReactNode
}

export function EstadoVazio({ titulo, mensagem, acao }: Props) {
  return (
    <div className="flex min-h-48 flex-col items-center justify-center gap-3 rounded-md border border-dashed border-border bg-surface p-6 text-center">
      <Inbox className="size-8 text-muted" aria-hidden="true" focusable="false" />
      <div className="flex flex-col gap-1">
        <p className="text-base font-semibold text-text">{titulo}</p>
        {mensagem && <p className="text-base text-muted">{mensagem}</p>}
      </div>
      {acao}
    </div>
  )
}

export default EstadoVazio
