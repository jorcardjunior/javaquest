import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { CadernoItem, ExercicioDto, RevisaoHoje, Resultado } from '../api/tipos'
import RevisaoPage from './RevisaoPage'

const { navigateMock, buscarMock } = vi.hoisted(() => ({
  navigateMock: vi.fn(),
  buscarMock: vi.fn(),
}))

vi.mock('react-router-dom', () => ({
  useNavigate: () => navigateMock,
}))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
}))

const EXERCICIO_1: ExercicioDto = {
  codigo: 'N1-M01-001',
  tipo: 'MULTIPLA_ESCOLHA',
  dificuldade: 1,
  boss: false,
  enunciado: 'O que é uma variável?',
  opcoes: [
    { id: 'A', texto: 'Um valor guardado na memória' },
    { id: 'B', texto: 'Uma palavra-chave da linguagem' },
  ],
  dicasDisponiveis: 2,
}

const EXERCICIO_2: ExercicioDto = {
  codigo: 'N1-M01-002',
  tipo: 'VERDADEIRO_FALSO',
  dificuldade: 1,
  boss: false,
  enunciado: 'int aceita decimal.',
  opcoes: [
    { id: 'V', texto: 'Verdadeiro' },
    { id: 'F', texto: 'Falso' },
  ],
  dicasDisponiveis: 2,
}

const RESULTADO: Resultado = {
  correto: true,
  explicacao: 'Isso mesmo.',
  xpGanho: 25,
  xpTotal: 200,
  nivelJogador: 1,
  subiuDeNivel: false,
  streakAtual: 4,
  conquistasNovas: [
    { codigo: 'PERSISTENTE', titulo: 'Persistente', descricao: 'Errou e continuou', icone: 'trophy' },
  ],
  moduloConcluido: false,
  bossLiberado: false,
  entrouNaRevisao: false,
}

const RESULTADO_SUBIU: Resultado = {
  ...RESULTADO,
  subiuDeNivel: true,
}

const CADERNO: CadernoItem[] = [
  {
    exercicioCodigo: 'N1-M01-001',
    moduloCodigo: 'N1-M01',
    enunciado: 'O que é uma variável?',
    conceitos: ['variáveis', 'tipos'],
    caixa: 2,
    proximaRevisao: '2026-12-21',
  },
  {
    exercicioCodigo: 'N1-M02-003',
    moduloCodigo: 'N1-M02',
    enunciado: 'Qual é o resultado da expressão?',
    conceitos: ['operadores'],
    caixa: 1,
    proximaRevisao: '2026-12-20',
  },
]

function configurarBuscas(hoje: RevisaoHoje, caderno: CadernoItem[]) {
  buscarMock.mockImplementation((caminho: string) => {
    if (caminho === '/api/revisao/hoje') return Promise.resolve(hoje)
    if (caminho === '/api/revisao/caderno') return Promise.resolve(caderno)
    if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO)
    if (caminho.includes('/dicas/'))
      return Promise.resolve({ numero: 1, texto: 'Leia o enunciado com calma.' })
    return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
  })
}

function montar() {
  const cliente = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={cliente}>
      <RevisaoPage />
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  vi.spyOn(Math, 'random').mockReturnValue(0.999999)
  buscarMock.mockReset()
  navigateMock.mockReset()
})

afterEach(() => {
  vi.restoreAllMocks()
  vi.clearAllMocks()
})

describe('RevisaoPage', () => {
  it('mostra a revisão de hoje, o caderno e filtra por módulo', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 2, itens: [EXERCICIO_1, EXERCICIO_2] }, CADERNO)
    montar()

    expect(await screen.findByRole('heading', { level: 1, name: 'Revisão de hoje' })).toBeInTheDocument()
    const secaoRevisao = screen.getByRole('region', { name: 'Revisão de hoje' })
    expect(await screen.findByRole('button', { name: 'Revisar agora' })).toBeInTheDocument()
    expect(within(secaoRevisao).getByText('2')).toBeInTheDocument()
    expect(within(secaoRevisao).getByText(/itens vencidos esperando você\./)).toBeInTheDocument()

    expect(await screen.findByText('O que é uma variável?')).toBeInTheDocument()
    expect(screen.getByText('Qual é o resultado da expressão?')).toBeInTheDocument()
    expect(screen.getByText('Caixa 2')).toBeInTheDocument()
    expect(screen.getByText('Revisa em 21/12/2026')).toBeInTheDocument()
    expect(within(screen.getByRole('list')).getByText('variáveis')).toBeInTheDocument()

    await usuario.selectOptions(screen.getByLabelText('Módulo'), 'N1-M02')
    expect(screen.queryByText('O que é uma variável?')).not.toBeInTheDocument()
    expect(screen.getByText('Qual é o resultado da expressão?')).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Limpar filtros' }))
    expect(screen.getByText('O que é uma variável?')).toBeInTheDocument()

    await usuario.click(screen.getByText('Qual é o resultado da expressão?'))
    expect(navigateMock).toHaveBeenCalledWith('/modulos/N1-M02')
  })

  it('mostra o estado vazio quando não há nada para revisar', async () => {
    configurarBuscas({ total: 0, itens: [] }, [])
    montar()

    expect(
      await screen.findByText('Nada para revisar hoje. Volte amanhã!'),
    ).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Revisar agora' })).not.toBeInTheDocument()
    expect(await screen.findByText('Nenhum item em revisão ainda.')).toBeInTheDocument()
  })

  it('joga a sessão de revisão inteira até o resumo', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 2, itens: [EXERCICIO_1, EXERCICIO_2] }, CADERNO)
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))

    expect(await screen.findByText('Revisão · 2 itens')).toBeInTheDocument()
    expect(
      screen.getByRole('heading', { level: 1, name: 'O que é uma variável?' }),
    ).toBeInTheDocument()

    await usuario.keyboard('1')
    expect(screen.getByRole('button', { name: 'Verificar' })).toBeEnabled()
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()
    expect(screen.getByText('Conquista: Persistente')).toBeInTheDocument()

    const chamadaDeResposta = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/respostas'),
    )
    expect(chamadaDeResposta).toBeDefined()
    const [, opcoesDaRequisicao] = chamadaDeResposta as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({
      resposta: { id: 'A' },
      dicasUsadas: 0,
      tempoMs: expect.any(Number),
    })

    await usuario.keyboard('{Enter}')
    expect(
      await screen.findByRole('heading', { level: 1, name: 'int aceita decimal.' }),
    ).toBeInTheDocument()

    await usuario.keyboard('v')
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()
    await usuario.keyboard('{Enter}')

    expect(await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' })).toBeInTheDocument()
    expect(screen.getByText('2 de 2 acertos')).toBeInTheDocument()
    expect(screen.getByText('+50 XP')).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Próxima sessão' }))
    expect(await screen.findByRole('heading', { level: 1, name: 'Revisão de hoje' })).toBeInTheDocument()
  })

  it('sai da sessão pelo botão X com confirmação e volta para o hub', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 1, itens: [EXERCICIO_1] }, CADERNO)
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    expect(await screen.findByText('Revisão · 1 item')).toBeInTheDocument()

    // A saída passou a pedir confirmação (auditoria 2026-12-27 §3.3):
    // "Continuar aqui" mantém a sessão; "Sair" volta para o hub.
    await usuario.click(screen.getByRole('button', { name: 'Sair da revisão' }))
    expect(screen.getByRole('alertdialog')).toBeInTheDocument()
    await usuario.click(screen.getByRole('button', { name: /continuar aqui/i }))
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
    expect(screen.getByText('Revisão · 1 item')).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Sair da revisão' }))
    await usuario.click(screen.getByRole('button', { name: 'Sair' }))
    expect(await screen.findByRole('heading', { level: 1, name: 'Revisão de hoje' })).toBeInTheDocument()
  })

  it('falha de rede ao verificar mostra o alerta e deixa tentar de novo', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 1, itens: [EXERCICIO_1] }, CADERNO)
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    await screen.findByRole('heading', { level: 1, name: 'O que é uma variável?' })

    await usuario.keyboard('1')
    buscarMock.mockImplementationOnce(() =>
      Promise.reject(new Error('Não consegui falar com o servidor.')),
    )
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Não consegui falar com o servidor.',
    )

    // A resposta continua selecionada: a segunda tentativa funciona.
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()
  })

  it('celebra a subida de nível e encerra a revisão no resumo', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 1, itens: [EXERCICIO_1] }, CADERNO)
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho === '/api/revisao/hoje')
        return Promise.resolve({ total: 1, itens: [EXERCICIO_1] })
      if (caminho === '/api/revisao/caderno') return Promise.resolve(CADERNO)
      if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO_SUBIU)
      if (caminho.includes('/dicas/'))
        return Promise.resolve({ numero: 1, texto: 'Leia o enunciado com calma.' })
      return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
    })
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    await screen.findByRole('heading', { level: 1, name: 'O que é uma variável?' })
    await usuario.keyboard('1')
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()

    await usuario.keyboard('{Enter}')
    const dialogo = await screen.findByRole('dialog', { name: 'Subiu de nível!' })
    expect(dialogo).toBeInTheDocument()
    expect(within(dialogo).getByText('+25 XP')).toBeInTheDocument()

    await usuario.click(within(dialogo).getByRole('button', { name: 'Continuar' }))
    expect(
      await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).toBeInTheDocument()
    expect(screen.getByText('1/1')).toBeInTheDocument()
  })
})
