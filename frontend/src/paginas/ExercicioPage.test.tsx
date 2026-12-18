import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { ExercicioDto, ModuloDetalhe, Resultado } from '../api/tipos'
import ExercicioPage from './ExercicioPage'

const { navigateMock, buscarMock, buscarOpcionalMock } = vi.hoisted(() => ({
  navigateMock: vi.fn(),
  buscarMock: vi.fn(),
  buscarOpcionalMock: vi.fn(),
}))

vi.mock('react-router-dom', () => ({
  useNavigate: () => navigateMock,
  useParams: () => ({ codigoModulo: 'N1-M04' }),
}))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
  buscarOpcional: buscarOpcionalMock,
  ErroDeApi: class ErroDeApi extends Error {
    status: number
    tipo: string
    constructor(status: number, titulo: string, detalhe: string, tipo = '') {
      super(detalhe || titulo)
      this.name = 'ErroDeApi'
      this.status = status
      this.tipo = tipo
    }
  },
}))

const MODULO: ModuloDetalhe = {
  codigo: 'N1-M04',
  titulo: 'Laços de repetição',
  descricao: 'for e while',
  status: 'DISPONIVEL',
  respondidos: 0,
  totalRegulares: 3,
  percentualAcerto: 0,
  bossLiberado: false,
  bossAprovado: false,
}

const EXERCICIO_1: ExercicioDto = {
  codigo: 'N1-M04-001',
  tipo: 'SAIDA_DO_CODIGO',
  dificuldade: 2,
  boss: false,
  enunciado: 'O que o programa imprime?',
  codigoFonte: 'public class Main {\n    public static void main(String[] args) {\n        int a = 7;\n    }\n}',
  opcoes: [
    { id: 'A', texto: '3.5' },
    { id: 'B', texto: '3' },
    { id: 'C', texto: '4' },
    { id: 'D', texto: '3.0' },
  ],
  dicasDisponiveis: 3,
}

const EXERCICIO_2: ExercicioDto = {
  codigo: 'N1-M04-002',
  tipo: 'LACUNA',
  dificuldade: 3,
  boss: false,
  enunciado: 'Complete a lacuna do código.',
  codigoFonte: 'for (int i = 0; i < ___; i++) {',
  opcoes: [
    { id: 'A', texto: '10' },
    { id: 'B', texto: 'i' },
    { id: 'C', texto: '}' },
    { id: 'D', texto: ';' },
  ],
  dicasDisponiveis: 3,
}

const RESULTADO_CERTO: Resultado = {
  correto: true,
  explicacao: 'O laço repete 3 vezes.',
  xpGanho: 25,
  xpTotal: 1240,
  nivelJogador: 3,
  subiuDeNivel: false,
  streakAtual: 7,
  conquistasNovas: [],
  moduloConcluido: false,
  bossLiberado: false,
  entrouNaRevisao: false,
}

const RESULTADO_ERRADO: Resultado = {
  correto: false,
  respostaCorreta: { id: 'A' },
  explicacao: 'A condição deveria ir até 10.',
  xpGanho: 0,
  xpTotal: 1240,
  nivelJogador: 3,
  subiuDeNivel: false,
  streakAtual: 7,
  conquistasNovas: [
    { codigo: 'PERSISTENTE', titulo: 'Persistente', descricao: 'Errou e continuou', icone: 'trophy' },
  ],
  moduloConcluido: false,
  bossLiberado: false,
  entrouNaRevisao: true,
}

function montar() {
  const cliente = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={cliente}>
      <ExercicioPage />
    </QueryClientProvider>,
  )
}

function opcaoComTexto(texto: string): HTMLElement {
  const opcao = screen
    .getAllByRole('button')
    .find((botao) => (botao.getAttribute('aria-label') ?? '').endsWith(`) ${texto}`))
  if (!opcao) throw new Error(`opção "${texto}" não encontrada`)
  return opcao
}

beforeEach(() => {
  // embaralhamento determinístico: Fisher–Yates com random ~1 mantém a ordem original
  vi.spyOn(Math, 'random').mockReturnValue(0.999999)
  buscarMock.mockReset()
  buscarOpcionalMock.mockReset()
  let respostasFeitas = 0
  buscarMock.mockImplementation((caminho: string) => {
    if (caminho.includes('/respostas')) {
      respostasFeitas += 1
      return Promise.resolve(respostasFeitas === 1 ? RESULTADO_CERTO : RESULTADO_ERRADO)
    }
    if (caminho.includes('/dicas/')) {
      return Promise.resolve({ numero: 1, texto: 'Use println para imprimir.' })
    }
    return Promise.resolve(MODULO)
  })
  buscarOpcionalMock
    .mockResolvedValueOnce(EXERCICIO_1)
    .mockResolvedValueOnce(EXERCICIO_2)
    .mockResolvedValueOnce(null)
})

afterEach(() => {
  vi.restoreAllMocks()
  vi.clearAllMocks()
})

describe('ExercicioPage', () => {
  it('joga uma sessão inteira até o resumo', async () => {
    const usuario = userEvent.setup()
    montar()

    expect(
      await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' }),
    ).toBeInTheDocument()
    expect(screen.getByText('Saída do código')).toBeInTheDocument()

    const verificar = screen.getByRole('button', { name: 'Verificar' })
    expect(verificar).toBeDisabled()

    await usuario.click(opcaoComTexto('3'))
    expect(verificar).toBeEnabled()

    await usuario.click(verificar)
    expect(await screen.findByRole('status')).toHaveTextContent(
      /Isso aí!|Na mosca!|Boa leitura do código!|Exato\.|Mandou bem!/,
    )

    const chamadaDeResposta = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/respostas'),
    )
    expect(chamadaDeResposta).toBeDefined()
    const [, opcoesDaRequisicao] = chamadaDeResposta as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({
      resposta: { id: 'B' },
      dicasUsadas: 0,
      tempoMs: expect.any(Number),
    })

    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Complete a lacuna do código.' }),
    ).toBeInTheDocument()

    await usuario.click(opcaoComTexto('10'))
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    expect(await screen.findByRole('status')).toHaveTextContent('Resposta correta:')

    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).toBeInTheDocument()
    expect(screen.getByText('1/2')).toBeInTheDocument()
    expect(screen.getByText('+25 XP')).toBeInTheDocument()
    expect(screen.getByRole('list', { name: 'Conquistas novas' })).toHaveTextContent(
      'Persistente',
    )
    expect(screen.getByRole('list', { name: 'Exercícios para revisão' })).toHaveTextContent(
      'Complete a lacuna do código.',
    )
  })

  it('responde uma questão só com o teclado (atalhos 1–4 e Enter)', async () => {
    const usuario = userEvent.setup()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })

    await usuario.keyboard('2')
    expect(screen.getByRole('button', { name: 'Verificar' })).toBeEnabled()

    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()

    await usuario.keyboard('{Enter}')
    expect(
      await screen.findByRole('heading', { level: 1, name: 'Complete a lacuna do código.' }),
    ).toBeInTheDocument()
  })

  it('pede dica pelo botão e mostra a faixa warning', async () => {
    const usuario = userEvent.setup()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })

    await usuario.click(screen.getByRole('button', { name: /Dica/ }))

    expect(await screen.findByText('Dica 1 de 3')).toBeInTheDocument()
    expect(screen.getByText('Use println para imprimir.')).toBeInTheDocument()
    expect(buscarMock).toHaveBeenCalledWith('/api/exercicios/N1-M04-001/dicas/1')
  })

  it('abre a confirmação de saída com X e sai para a trilha', async () => {
    const usuario = userEvent.setup()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })

    await usuario.keyboard('x')
    expect(screen.getByRole('alertdialog')).toHaveTextContent('Sair da sessão?')
    expect(screen.getByText('O progresso das respostas já feitas fica salvo.')).toBeInTheDocument()

    await usuario.keyboard('{Escape}')
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
    expect(navigateMock).not.toHaveBeenCalled()

    await usuario.keyboard('x')
    await usuario.click(screen.getByRole('button', { name: 'Sair' }))
    expect(navigateMock).toHaveBeenCalledWith('/')
  })
})
