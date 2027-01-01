import { useCallback, useMemo, useRef, useState, type ReactNode } from 'react'
import { useLocation } from 'react-router-dom'
import { buscar } from '../api/cliente'
import type { TutorDto } from '../api/tipos'
import { ChatTutorContext, type MensagemChat } from './chatTutorContexto'

/** Limites do histórico enviado ao backend (contrato DECISOES, 2027-01-01). */
const MAX_HISTORICO_ENVIADO = 4
const MAX_ITEM_HISTORICO = 500

type ParHistorico = { pergunta: string; resposta: string }

/**
 * Consciência de tela (pedido do Jorge, 2027-01-01): a rota em que o aluno
 * está vira o rótulo da tela (e o módulo, quando vier de `/modulos/:codigo`)
 * — as páginas se ligam à IA assim que abertas, sem fiação por página. O
 * gabarito nunca entra: o backend só leva conteúdo público/pedagógico.
 */
function derivarTela(caminho: string): { tela: string; codigoModulo?: string } {
  if (caminho === '/') return { tela: 'Trilha' }
  if (caminho === '/hoje') return { tela: 'Hoje' }
  if (caminho === '/revisao') return { tela: 'Revisão' }
  if (caminho === '/projetos') return { tela: 'Projetos' }
  if (caminho.startsWith('/projetos/')) return { tela: 'Projeto' }
  if (caminho === '/tutor') return { tela: 'Tutor' }
  if (caminho === '/perfil') return { tela: 'Perfil' }
  const modulo = caminho.match(/^\/modulos\/([^/]+)/)
  if (modulo) return { tela: 'Exercício', codigoModulo: decodeURIComponent(modulo[1]) }
  return { tela: 'Página não encontrada' }
}

/**
 * Deriva os últimos pares pergunta→resposta da conversa — o backend usa para
 * dar continuidade (contrato: no máximo 4 pares, cada campo ≤ 500). O par
 * incompleto (pergunta sem resposta ainda) fica de fora.
 */
function derivarHistorico(mensagens: MensagemChat[]): ParHistorico[] {
  const pares: ParHistorico[] = []
  for (let indice = 0; indice < mensagens.length - 1; indice++) {
    const atual = mensagens[indice]
    const proxima = mensagens[indice + 1]
    if (atual.autor === 'aluno' && proxima.autor === 'tutor') {
      pares.push({
        pergunta: atual.texto.slice(0, MAX_ITEM_HISTORICO),
        resposta: proxima.texto.slice(0, MAX_ITEM_HISTORICO),
      })
    }
  }
  return pares.slice(-MAX_HISTORICO_ENVIADO)
}

/**
 * Jorcard-AI — chat compartilhado entre telas (pedido do Jorge, 2027-01-01;
 * contrato em DECISOES): a conversa vive no provider (nível de App) e
 * continua ao navegar; cada pedido leva os últimos pares no corpo
 * (`POST /api/tutor/perguntar`). Em falha, a pergunta sai da lista — retry
 * limpo. O histórico é da sessão do app (recarregou a página, recomeça —
 * persistência em banco seria migration futura, se o Jorge pedir).
 *
 * Consciência de tela (mesmo pedido): o provider rastreia a rota
 * ({@link useLocation}) e manda `tela` (+ `codigoModulo` da URL) em todo
 * pedido — assim que a página abre, a IA já sabe onde o aluno está.
 */
export function ChatTutorProvider({ children }: { children: ReactNode }) {
  const { pathname } = useLocation()
  const [mensagens, setMensagens] = useState<MensagemChat[]>([])
  const [aberto, setAberto] = useState(false)
  const [emAndamento, setEmAndamento] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const contador = useRef(1)

  const perguntar = useCallback(
    async (mensagem: string, codigoExercicio?: string) => {
      const texto = mensagem.trim()
      if (!texto || emAndamento) return
      setErro(null)
      setEmAndamento(true)
      setMensagens((atuais) => [
        ...atuais,
        { id: contador.current++, autor: 'aluno', texto },
      ])
      try {
        const { tela, codigoModulo } = derivarTela(pathname)
        const dto = await buscar<TutorDto>('/api/tutor/perguntar', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            mensagem: texto,
            ...(codigoExercicio ? { codigoExercicio } : {}),
            ...(codigoModulo ? { codigoModulo } : {}),
            tela,
            historico: derivarHistorico(mensagens),
          }),
        })
        setMensagens((atuais) => [
          ...atuais,
          {
            id: contador.current++,
            autor: 'tutor',
            texto: dto.mensagens.join('\n'),
            modo: dto.modo,
          },
        ])
      } catch (falha) {
        // A pergunta que falhou sai da lista — retry limpo (contrato DECISOES).
        setMensagens((atuais) => atuais.slice(0, -1))
        setErro(falha instanceof Error ? falha.message : 'Não consegui falar com o tutor.')
      } finally {
        setEmAndamento(false)
      }
    },
    [emAndamento, mensagens, pathname],
  )

  const valor = useMemo(
    () => ({
      mensagens,
      aberto,
      emAndamento,
      erro,
      alternar: () => setAberto((atual) => !atual),
      perguntar,
      limpar: () => {
        setMensagens([])
        setErro(null)
      },
    }),
    [mensagens, aberto, emAndamento, erro, perguntar],
  )

  return <ChatTutorContext.Provider value={valor}>{children}</ChatTutorContext.Provider>
}