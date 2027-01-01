import { createContext, useContext } from 'react'
import type { TutorDto } from '../api/tipos'

export type MensagemChat = {
  id: number
  autor: 'aluno' | 'tutor'
  texto: string
  modo?: TutorDto['modo']
}

export type ChatTutorContexto = {
  mensagens: MensagemChat[]
  aberto: boolean
  emAndamento: boolean
  erro: string | null
  alternar: () => void
  perguntar: (mensagem: string, codigoExercicio?: string) => Promise<void>
  limpar: () => void
}

export const ChatTutorContext = createContext<ChatTutorContexto | null>(null)

export function useChatTutor(): ChatTutorContexto {
  const contexto = useContext(ChatTutorContext)
  if (!contexto) {
    throw new Error('useChatTutor precisa do ChatTutorProvider por cima.')
  }
  return contexto
}