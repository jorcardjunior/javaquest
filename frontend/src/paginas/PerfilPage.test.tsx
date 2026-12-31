import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { Perfil, ProjetoLista, Trilha } from '../api/tipos'
import PerfilPage from './PerfilPage'

const { buscarMock } = vi.hoisted(() => ({ buscarMock: vi.fn() }))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
}))

const PERFIL: Perfil = {
  nome: 'Jorge',
  xpTotal: 1240,
  nivelJogador: 3,
  xpNivelAtual: 240,
  xpProximoNivel: 500,
  streakAtual: 7,
  maiorStreak: 12,
  metaDiaria: 10,
  respondidasHoje: 4,
  sequenciaDesafios: 3,
  conquistas: [
    {
      codigo: 'PRIMEIRO_PASSO',
      titulo: 'Primeiro passo',
      descricao: 'Respondeu o primeiro exercício',
      icone: 'trophy',
      obtidaEm: '2026-12-01T10:00:00-03:00',
    },
    {
      codigo: 'NIVEL_5',
      titulo: 'Nível 5',
      descricao: 'Chegou ao nível 5 da trilha',
      icone: 'star',
    },
  ],
}

const TRILHA: Trilha = {
  niveis: [
    {
      codigo: 'N1',
      ordem: 1,
      titulo: 'Fundamentos',
      subtitulo: 'Do zero ao primeiro programa',
      cor: '#F89820',
      faixa: '1-10',
      status: 'EM_ANDAMENTO',
      modulosConcluidos: 1,
      totalModulos: 2,
      modulos: [
        {
          codigo: 'N1-M01',
          ordem: 1,
          tipo: 'NORMAL',
          titulo: 'Variáveis',
          status: 'CONCLUIDO',
          respondidos: 10,
          totalRegulares: 10,
          percentualAcerto: 80,
          bossLiberado: true,
        },
        {
          codigo: 'N1-M02',
          ordem: 2,
          tipo: 'NORMAL',
          titulo: 'Operadores',
          status: 'EM_ANDAMENTO',
          respondidos: 6,
          totalRegulares: 8,
          percentualAcerto: 50,
          bossLiberado: false,
        },
      ],
    },
  ],
}

const PROJETOS: ProjetoLista = {
  projetos: [
    {
      codigo: 'PRJ-N1-01',
      nivelCodigo: 'N1',
      nivelTitulo: 'Fundamentos',
      titulo: 'App de tarefas no console',
      resumo: 'Um app de tarefas com menu.',
      status: 'EM_ANDAMENTO',
      totalPassos: 3,
      passosConcluidos: 1,
      prontoParaPortfolio: false,
    },
    {
      codigo: 'PRJ-N2-01',
      nivelCodigo: 'N2',
      nivelTitulo: 'Orientação a Objetos',
      titulo: 'Biblioteca de mídia',
      resumo: 'POO, collections, exceções e arquivo.',
      status: 'CONCLUIDO',
      totalPassos: 5,
      passosConcluidos: 5,
      prontoParaPortfolio: true,
    },
    {
      codigo: 'PRJ-N3-01',
      nivelCodigo: 'N3',
      nivelTitulo: 'Java na web',
      titulo: 'VagaTrack',
      resumo: 'Uma API REST de acompanhamento de vagas.',
      status: 'BLOQUEADO',
      totalPassos: 6,
      passosConcluidos: 0,
      prontoParaPortfolio: false,
    },
  ],
}

function montar() {
  const cliente = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={cliente}>
      <MemoryRouter>
        <PerfilPage />
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  buscarMock.mockReset()
  buscarMock.mockImplementation((caminho: string) => {
    if (caminho === '/api/perfil') return Promise.resolve(PERFIL)
    if (caminho === '/api/trilha') return Promise.resolve(TRILHA)
    if (caminho === '/api/projetos') return Promise.resolve(PROJETOS)
    return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
  })
})

afterEach(() => {
  vi.clearAllMocks()
})

describe('PerfilPage', () => {
  it('mostra nível, XP, streak, meta, estatísticas e conquistas', async () => {
    montar()

    expect(await screen.findByRole('heading', { level: 1, name: 'Perfil' })).toBeInTheDocument()
    expect(screen.getByText('Jorge')).toBeInTheDocument()
    expect(screen.getByText(/Nível 3/)).toBeInTheDocument()
    expect(screen.getByText('1.240 XP no total')).toBeInTheDocument()

    const barraDeXp = screen.getByRole('progressbar', { name: 'XP do próximo nível' })
    expect(barraDeXp).toHaveAttribute('aria-valuenow', '240')
    expect(barraDeXp).toHaveAttribute('aria-valuemax', '500')
    expect(screen.getByText('240 / 500 XP')).toBeInTheDocument()

    expect(screen.getByText('Sequência atual: 7 dias')).toBeInTheDocument()
    expect(screen.getByText('Desafios seguidos: 3 dias')).toBeInTheDocument()
    expect(screen.getByText('Recorde: 12 dias')).toBeInTheDocument()

    const meta = screen.getByRole('progressbar', { name: 'Meta de hoje' })
    expect(meta).toHaveAttribute('aria-valuenow', '4')
    expect(meta).toHaveAttribute('aria-valuemax', '10')
    expect(screen.getByText('4/10')).toBeInTheDocument()

    expect(await screen.findByText('16')).toBeInTheDocument()
    expect(screen.getByText('69% de acerto')).toBeInTheDocument()

    expect(screen.getByText('Primeiro passo')).toBeInTheDocument()
    expect(screen.getByText('Obtida em 01/12/2026')).toBeInTheDocument()
    expect(screen.getByText('Nível 5')).toBeInTheDocument()
    expect(screen.getByText('Bloqueada')).toBeInTheDocument()
    expect(screen.getByText('Chegou ao nível 5 da trilha')).toBeInTheDocument()
  })

  it('mostra o medidor de empregabilidade com a cobertura parcial da trilha', async () => {
    montar()

    expect(
      await screen.findByRole('heading', { name: 'Medidor de empregabilidade' }),
    ).toBeInTheDocument()
    expect(screen.getByText('0% coberto · 0 de 12 habilidades')).toBeInTheDocument()
    expect(screen.getByText('Lógica de programação')).toBeInTheDocument()
    expect(screen.getByText('1/5 módulos')).toBeInTheDocument()
  })

  it('mostra meus projetos liberados, sem os bloqueados', async () => {
    montar()

    expect(
      await screen.findByRole('heading', { name: 'Meus projetos' }),
    ).toBeInTheDocument()

    const liberado = await screen.findByRole('link', { name: /App de tarefas no console/ })
    expect(liberado).toHaveAttribute('href', '/projetos/PRJ-N1-01')
    expect(screen.getByRole('link', { name: /Biblioteca de mídia/ }))
      .toHaveAttribute('href', '/projetos/PRJ-N2-01')
    expect(screen.getByText('1/3 passos')).toBeInTheDocument()
    expect(screen.getByText('Pronto para o portfólio')).toBeInTheDocument()

    // Mundo bloqueado não aparece no perfil (só na página Projetos).
    expect(screen.queryByText('VagaTrack')).not.toBeInTheDocument()
  })

  it('mostra o estado de erro quando o servidor não responde', async () => {
    buscarMock.mockRejectedValue(new Error('boom'))
    montar()

    expect(await screen.findByText('Não consegui falar com o servidor')).toBeInTheDocument()
  })
})
