import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { ProjetoLista } from '../api/tipos'
import ProjetosPage from './ProjetosPage'

const { buscarMock } = vi.hoisted(() => ({ buscarMock: vi.fn() }))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
}))

const PROJETOS: ProjetoLista = {
  projetos: [
    {
      codigo: 'PRJ-N1-01',
      nivelCodigo: 'N1',
      nivelTitulo: 'Fundamentos de Lógica',
      titulo: 'App de tarefas no console',
      resumo: 'Um app de tarefas com menu, rodando só no console.',
      status: 'EM_ANDAMENTO',
      totalPassos: 3,
      passosConcluidos: 1,
      prontoParaPortfolio: false,
    },
    {
      codigo: 'PRJ-N1-02',
      nivelCodigo: 'N1',
      nivelTitulo: 'Fundamentos de Lógica',
      titulo: 'Jogo de adivinhação',
      resumo: 'Outro projeto do mesmo mundo.',
      status: 'DISPONIVEL',
      totalPassos: 4,
      passosConcluidos: 0,
      prontoParaPortfolio: false,
    },
    {
      codigo: 'PRJ-N2-01',
      nivelCodigo: 'N2',
      nivelTitulo: 'Orientação a Objetos',
      titulo: 'Biblioteca de mídia',
      resumo: 'POO, collections, exceções e arquivo.',
      status: 'BLOQUEADO',
      totalPassos: 5,
      passosConcluidos: 0,
      prontoParaPortfolio: false,
    },
    {
      codigo: 'PRJ-N3-01',
      nivelCodigo: 'N3',
      nivelTitulo: 'Java na web',
      titulo: 'VagaTrack',
      resumo: 'Uma API REST de acompanhamento de vagas.',
      status: 'CONCLUIDO',
      totalPassos: 6,
      passosConcluidos: 6,
      prontoParaPortfolio: true,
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
        <ProjetosPage />
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  buscarMock.mockReset()
  buscarMock.mockImplementation((caminho: string) => {
    if (caminho === '/api/projetos') return Promise.resolve(PROJETOS)
    return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
  })
})

afterEach(() => {
  vi.clearAllMocks()
})

describe('ProjetosPage', () => {
  it('agrupa os projetos por mundo com status e progresso', async () => {
    montar()

    expect(await screen.findByRole('heading', { level: 1, name: 'Projetos' }))
      .toBeInTheDocument()

    // Um <h2> por mundo, na ordem em que a lista chegou.
    const mundos = screen.getAllByRole('heading', { level: 2 })
    expect(mundos.map((mundo) => mundo.textContent)).toEqual([
      'Fundamentos de LógicaN1',
      'Orientação a ObjetosN2',
      'Java na webN3',
    ])

    expect(screen.getByText('1 de 3 passos concluídos')).toBeInTheDocument()
    expect(screen.getByText('Em andamento')).toBeInTheDocument()
    expect(screen.getByText('Disponível')).toBeInTheDocument()
    expect(screen.getByText('Bloqueado')).toBeInTheDocument()
    expect(screen.getByText('Concluído')).toBeInTheDocument()
  })

  it('marca quem está pronto para o portfólio', async () => {
    montar()

    expect(await screen.findByText('Pronto para o portfólio')).toBeInTheDocument()
    // Só o projeto concluído leva o troféu.
    expect(screen.getAllByText('Pronto para o portfólio')).toHaveLength(1)
  })

  it('cada projeto é um link para o detalhe', async () => {
    montar()

    await screen.findByRole('heading', { level: 1, name: 'Projetos' })
    expect(screen.getByRole('link', { name: /App de tarefas no console/ }))
      .toHaveAttribute('href', '/projetos/PRJ-N1-01')
    expect(screen.getByRole('link', { name: /Biblioteca de mídia/ }))
      .toHaveAttribute('href', '/projetos/PRJ-N2-01')
  })

  it('mostra o estado de erro quando o servidor não responde', async () => {
    buscarMock.mockRejectedValue(new Error('boom'))
    montar()

    expect(await screen.findByText('Não consegui falar com o servidor'))
      .toBeInTheDocument()
  })
})