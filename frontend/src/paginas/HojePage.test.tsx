import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type {
  CartoesHoje,
  DesafioDoDia,
  ModuloDetalhe,
  RecapSemanal,
  Trilha,
} from '../api/tipos'
import HojePage from './HojePage'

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

const CARTOES: CartoesHoje = {
  total: 2,
  itens: [
    {
      codigo: 'N1-M01-C01',
      moduloCodigo: 'N1-M01',
      pergunta: 'O que a palavra-chave static faz?',
      conceitos: ['static'],
      novo: true,
    },
    {
      codigo: 'N1-M01-C02',
      moduloCodigo: 'N1-M01',
      pergunta: 'Qual a diferença entre == e equals() em String?',
      conceitos: ['String', 'equals'],
      novo: true,
    },
  ],
}

const TRILHA: Trilha = {
  niveis: [
    {
      codigo: 'N1',
      ordem: 1,
      titulo: 'Fundamentos de Lógica',
      subtitulo: 'Pense como um programa',
      cor: '#34D399',
      faixa: 'Iniciante',
      status: 'EM_ANDAMENTO',
      modulosConcluidos: 0,
      totalModulos: 2,
      modulos: [
        {
          codigo: 'N1-M01',
          ordem: 1,
          tipo: 'NORMAL',
          titulo: 'Variáveis, tipos e atribuição',
          status: 'EM_ANDAMENTO',
          respondidos: 5,
          totalRegulares: 10,
          percentualAcerto: 60,
          bossLiberado: false,
        },
        {
          codigo: 'N1-M02',
          ordem: 2,
          tipo: 'NORMAL',
          titulo: 'Operadores e expressões',
          status: 'DISPONIVEL',
          respondidos: 0,
          totalRegulares: 10,
          percentualAcerto: 0,
          bossLiberado: false,
        },
      ],
    },
  ],
}

const DETALHE: ModuloDetalhe = {
  codigo: 'N1-M01',
  titulo: 'Variáveis, tipos e atribuição',
  descricao: 'int, double, boolean…',
  contextoMercado: 'Toda entrevista júnior cobra o básico.',
  status: 'EM_ANDAMENTO',
  respondidos: 5,
  totalRegulares: 10,
  percentualAcerto: 60,
  bossLiberado: true,
  bossAprovado: false,
}

/** Desafio do dia de exemplo (doc 05 §4.3 — E3-7). */
const DESAFIO: DesafioDoDia = {
  exercicio: {
    codigo: 'N1-M01-002',
    tipo: 'MULTIPLA_ESCOLHA',
    dificuldade: 5,
    boss: false,
    enunciado: 'Qual expressão imprime 10?',
    opcoes: [
      { id: 'A', texto: 'int a = 5; a += a;' },
      { id: 'B', texto: 'int a = 5; a = a - 5;' },
    ],
    dicasDisponiveis: 2,
    conceitos: ['variáveis', 'atribuição'],
  },
  moduloCodigo: 'N1-M01',
  respondidoHoje: false,
  acertouHoje: false,
  sequenciaDesafios: 3,
}

const RECAP: RecapSemanal = {
  inicio: '2026-12-21',
  fim: '2026-12-27',
  respondidas: 5,
  acertos: 3,
  percentualAcerto: 60,
  porModulo: [
    {
      codigo: 'N1-M01',
      titulo: 'Variáveis, tipos e atribuição',
      respondidas: 3,
      acertos: 3,
      percentual: 100,
    },
    {
      codigo: 'N1-M02',
      titulo: 'Operadores e expressões',
      respondidas: 2,
      acertos: 0,
      percentual: 0,
    },
  ],
  destaqueForte: {
    codigo: 'N1-M01',
    titulo: 'Variáveis, tipos e atribuição',
    percentual: 100,
  },
  destaqueFraco: {
    codigo: 'N1-M02',
    titulo: 'Operadores e expressões',
    percentual: 0,
  },
  anterior: { respondidas: 2, percentualAcerto: 50 },
}

const RESPOSTAS_DE_CADA_CARTAO: Record<string, string> = {
  'N1-M01-C01': 'static faz o membro pertencer à classe, e não à instância.',
  'N1-M01-C02': '== compara referência; equals compara conteúdo.',
}

// Flag para simular falha de rede no POST de um cartão (teste de novo).
let falharNaResposta = false

type Opcoes = {
  cartoes?: CartoesHoje
  totalDeRevisao?: number
  trilha?: Trilha
  detalhe?: ModuloDetalhe
  recap?: RecapSemanal
  desafio?: DesafioDoDia
}

function configurarBuscas(opcoes: Opcoes = {}) {
  const {
    cartoes = CARTOES,
    totalDeRevisao = 3,
    trilha = TRILHA,
    detalhe = DETALHE,
    recap = RECAP,
    desafio = DESAFIO,
  } = opcoes

  buscarMock.mockImplementation((caminho: string, pedido?: RequestInit) => {
    if (caminho === '/api/cartoes/hoje') return Promise.resolve(cartoes)
    if (caminho === '/api/revisao/hoje') {
      return Promise.resolve({ total: totalDeRevisao, itens: [] })
    }
    if (caminho === '/api/desafio-do-dia') return Promise.resolve(desafio)
    if (caminho === '/api/trilha') return Promise.resolve(trilha)
    if (caminho === '/api/recap/semanal') return Promise.resolve(recap)
    const alvoDoModulo = caminho.match(/^\/api\/modulos\/([^/]+)$/)
    if (alvoDoModulo) return Promise.resolve({ ...detalhe, codigo: alvoDoModulo[1] })
    const respostaDoCartao = caminho.match(/^\/api\/cartoes\/([^/]+)\/resposta$/)
    if (respostaDoCartao) {
      if (falharNaResposta) return Promise.reject(new Error('Não consegui falar com o servidor.'))
      const codigo = respostaDoCartao[1]
      const corpo = JSON.parse(String(pedido?.body)) as { acertou: boolean }
      return Promise.resolve({
        codigo,
        correto: corpo.acertou,
        resposta: RESPOSTAS_DE_CADA_CARTAO[codigo] ?? 'resposta',
        caixa: corpo.acertou ? 2 : 1,
        dominado: false,
        proximaRevisao: corpo.acertou ? '2026-12-30' : '2026-12-28',
        streakAtual: 3,
      })
    }
    return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
  })
}

function montar() {
  const cliente = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={cliente}>
      <HojePage />
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  buscarMock.mockReset()
  navigateMock.mockReset()
  falharNaResposta = false
})

afterEach(() => {
  vi.restoreAllMocks()
  vi.clearAllMocks()
})

describe('HojePage', () => {
  it('monta a dose do dia: cartões, revisão, prática, desafio e resumo', async () => {
    configurarBuscas()
    montar()

    // O botão do chefe só aparece com trilha + detalhe resolvidos — a última
    // query a chegar; a partir dela, todas as seções já estão preenchidas.
    expect(await screen.findByRole('button', { name: /enfrentar o chefe/i })).toBeInTheDocument()

    expect(screen.getByRole('heading', { name: 'Seu dia de hoje' })).toBeInTheDocument()
    const secaoCartoes = screen.getByRole('region', { name: /Cartões de teoria/ })
    expect(secaoCartoes).toHaveTextContent('Cartão 1 de 2')
    expect(secaoCartoes).toHaveTextContent('O que a palavra-chave static faz?')

    const secaoRevisao = screen.getByRole('region', { name: /Revisão de exercícios/ })
    expect(secaoRevisao).toHaveTextContent('3 itens vencidos')
    expect(within(secaoRevisao).getByRole('button', { name: /revisar agora/i })).toBeInTheDocument()

    const secaoDesafio = screen.getByRole('region', { name: /Desafio do dia/ })
    expect(secaoDesafio).toHaveTextContent('Múltipla escolha')
    expect(secaoDesafio).toHaveTextContent('Sequência de desafios: 3 dias')
    expect(
      within(secaoDesafio).getByRole('button', { name: /encarar o desafio/i }),
    ).toBeInTheDocument()

    const secaoPratica = screen.getByRole('region', { name: /Prática de hoje/ })
    expect(secaoPratica).toHaveTextContent(
      'Módulo em andamento: Variáveis, tipos e atribuição',
    )
    expect(within(secaoPratica).getByRole('button', { name: /praticar/i })).toBeInTheDocument()

    const secaoRecap = screen.getByRole('region', { name: /Resumo da semana/ })
    expect(secaoRecap).toHaveTextContent('5 respostas · 3 acertos · 60% de acerto')
    expect(secaoRecap).toHaveTextContent('Forte: Variáveis, tipos e atribuição (100%)')
    expect(secaoRecap).toHaveTextContent('Foco da próxima semana: Operadores e expressões')
    expect(secaoRecap).toHaveTextContent('Semana anterior: 2 respostas · 50% de acerto')
  })

  it('atalhos da dose navegam para revisão, prática e chefe', async () => {
    const usuario = userEvent.setup()
    configurarBuscas()
    montar()
    await screen.findByText('O que a palavra-chave static faz?')

    await usuario.click(screen.getByRole('button', { name: /revisar agora/i }))
    expect(navigateMock).toHaveBeenCalledWith('/revisao')

    await usuario.click(screen.getByRole('button', { name: /praticar/i }))
    expect(navigateMock).toHaveBeenCalledWith('/modulos/N1-M01')

    await usuario.click(screen.getByRole('button', { name: /enfrentar o chefe/i }))
    expect(navigateMock).toHaveBeenCalledWith('/modulos/N1-M01?fase=BOSS')
  })

  it('fluxo completo: vira, declara, revela a resposta e avança', async () => {
    const usuario = userEvent.setup()
    configurarBuscas()
    montar()
    await screen.findByText('O que a palavra-chave static faz?')

    await usuario.click(screen.getByRole('button', { name: /virar cartão/i }))
    await usuario.click(screen.getByRole('button', { name: /^acertei$/i }))

    expect(buscarMock).toHaveBeenCalledWith(
      '/api/cartoes/N1-M01-C01/resposta',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ acertou: true }),
      }),
    )
    expect(await screen.findByText(/pertencer à classe/)).toBeInTheDocument()
    expect(screen.getByText(/Caixa 2 · próxima revisão em 30\/12\/2026/)).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: /próximo cartão/i }))
    expect(screen.getByText('Cartão 2 de 2')).toBeInTheDocument()
    expect(screen.getByText(/Qual a diferença entre == e equals\(\) em String\?/)).toBeInTheDocument()
  })

  it('declarar errei envia false e revela a caixa 1', async () => {
    const usuario = userEvent.setup()
    configurarBuscas()
    montar()
    await screen.findByText('O que a palavra-chave static faz?')

    await usuario.click(screen.getByRole('button', { name: /virar cartão/i }))
    await usuario.click(screen.getByRole('button', { name: /^errei$/i }))

    expect(buscarMock).toHaveBeenCalledWith(
      '/api/cartoes/N1-M01-C01/resposta',
      expect.objectContaining({ body: JSON.stringify({ acertou: false }) }),
    )
    expect(await screen.findByText(/pertencer à classe/)).toBeInTheDocument()
    expect(screen.getByText(/Caixa 1 · próxima revisão em 28\/12\/2026/)).toBeInTheDocument()
  })

  it('falha no POST mostra alert e permite tentar de novo', async () => {
    const usuario = userEvent.setup()
    configurarBuscas()
    montar()
    await screen.findByText('O que a palavra-chave static faz?')

    falharNaResposta = true
    await usuario.click(screen.getByRole('button', { name: /virar cartão/i }))
    await usuario.click(screen.getByRole('button', { name: /^acertei$/i }))
    expect(await screen.findByRole('alert')).toHaveTextContent('Não consegui falar com o servidor')

    falharNaResposta = false
    await usuario.click(screen.getByRole('button', { name: /^acertei$/i }))
    expect(await screen.findByText(/pertencer à classe/)).toBeInTheDocument()
  })

  it('dose de cartões zerada mostra a mensagem vazia', async () => {
    configurarBuscas({ cartoes: { total: 0, itens: [] } })
    montar()

    expect(await screen.findByText('Sem cartões de teoria por hoje.')).toBeInTheDocument()
    expect(screen.queryByText(/Cartão 1 de/)).not.toBeInTheDocument()
  })

  it('revisão zerada usa o microcopy do doc 04', async () => {
    configurarBuscas({ totalDeRevisao: 0 })
    montar()

    expect(await screen.findByText('Nada para revisar hoje. Volte amanhã!')).toBeInTheDocument()
  })

  it('recap sem respostas mostra o convite para responder', async () => {
    configurarBuscas({
      recap: {
        inicio: '2026-12-21',
        fim: '2026-12-27',
        respondidas: 0,
        acertos: 0,
        percentualAcerto: null,
        porModulo: [],
        destaqueForte: null,
        destaqueFraco: null,
        anterior: { respondidas: 0, percentualAcerto: null },
      },
    })
    montar()

    expect(
      await screen.findByText(/Sem respostas nos últimos 7 dias/),
    ).toBeInTheDocument()
    expect(screen.queryByText(/Forte:/)).not.toBeInTheDocument()
  })

  it('chefe não liberado esconde o botão do desafio', async () => {
    configurarBuscas({ detalhe: { ...DETALHE, bossLiberado: false } })
    montar()

    await screen.findByText('O que a palavra-chave static faz?')
    expect(screen.queryByRole('button', { name: /enfrentar o chefe/i })).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: /praticar/i })).toBeInTheDocument()
  })

  it('sem módulo em andamento, pratica o próximo disponível', async () => {
    const usuario = userEvent.setup()
    const trilhaSemAndamento: Trilha = {
      niveis: [
        {
          ...TRILHA.niveis[0],
          status: 'DISPONIVEL',
          modulos: TRILHA.niveis[0].modulos.map((modulo) =>
            modulo.codigo === 'N1-M01'
              ? { ...modulo, status: 'CONCLUIDO' as const, respondidos: 10 }
              : modulo,
          ),
        },
      ],
    }
    configurarBuscas({ trilha: trilhaSemAndamento })
    montar()

    await screen.findByRole('button', { name: /praticar/i })
    expect(screen.getByRole('region', { name: /Prática de hoje/ })).toHaveTextContent(
      'Próximo módulo: Operadores e expressões',
    )
    await usuario.click(screen.getByRole('button', { name: /praticar/i }))
    expect(navigateMock).toHaveBeenCalledWith('/modulos/N1-M02')
  })

  it('desafio vencido mostra a mensagem de vitória, sem botão', async () => {
    configurarBuscas({
      desafio: { ...DESAFIO, respondidoHoje: true, acertouHoje: true, sequenciaDesafios: 4 },
    })
    montar()

    const secao = screen.getByRole('region', { name: /Desafio do dia/ })
    expect(await within(secao).findByText(/Desafio vencido/)).toBeInTheDocument()
    expect(secao).toHaveTextContent('Sequência de desafios: 4 dias')
    expect(within(secao).queryByRole('button')).not.toBeInTheDocument()
  })

  it('desafio respondido errando oferece Tentar de novo', async () => {
    configurarBuscas({ desafio: { ...DESAFIO, respondidoHoje: true, acertouHoje: false } })
    montar()

    const secao = screen.getByRole('region', { name: /Desafio do dia/ })
    expect(await within(secao).findByText(/já tentou o desafio de hoje/)).toBeInTheDocument()
    expect(
      within(secao).getByRole('button', { name: /tentar de novo/i }),
    ).toBeInTheDocument()
  })

  it('sem sequência, o desafio convida a começar', async () => {
    configurarBuscas({ desafio: { ...DESAFIO, sequenciaDesafios: 0 } })
    montar()

    const secao = screen.getByRole('region', { name: /Desafio do dia/ })
    expect(
      await within(secao).findByText('Resolva o desafio de hoje para abrir sua sequência.'),
    ).toBeInTheDocument()
  })

  it('o botão do desafio abre o deep link do exercício', async () => {
    const usuario = userEvent.setup()
    configurarBuscas()
    montar()

    await usuario.click(await screen.findByRole('button', { name: /encarar o desafio/i }))
    expect(navigateMock).toHaveBeenCalledWith('/modulos/N1-M01?exercicio=N1-M01-002')
  })
})
