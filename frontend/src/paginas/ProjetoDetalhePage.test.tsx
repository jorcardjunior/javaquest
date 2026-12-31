import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { ProjetoDetalhe } from '../api/tipos'
import ProjetoDetalhePage from './ProjetoDetalhePage'

const { buscarMock } = vi.hoisted(() => ({ buscarMock: vi.fn() }))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
}))

function detalheFixture(sobreposicoes?: Partial<ProjetoDetalhe>): ProjetoDetalhe {
  return {
    codigo: 'PRJ-N1-01',
    nivelCodigo: 'N1',
    nivelTitulo: 'Fundamentos de Lógica',
    titulo: 'App de tarefas no console',
    resumo: 'Um app de tarefas com menu, rodando só no console.',
    status: 'EM_ANDAMENTO',
    passos: [
      {
        ordem: 1,
        titulo: 'Projeto e menu',
        instrucao: 'Crie o projeto e o menu de opções.',
        criterio: 'Compila e mostra o menu.',
        concluido: true,
      },
      {
        ordem: 2,
        titulo: 'Adicionar tarefas',
        instrucao: 'Implemente a opção de adicionar tarefa.',
        criterio: 'Nova tarefa aparece na lista.',
        concluido: false,
      },
      {
        ordem: 3,
        titulo: 'Sair',
        instrucao: 'Implemente a opção de sair.',
        criterio: 'O menu fecha sem erro.',
        concluido: false,
      },
    ],
    checklist: { roda: false, temTestes: false, readmeExplica: false },
    prontoParaPortfolio: false,
    ...sobreposicoes,
  }
}

type Opcoes = {
  detalhe?: Partial<ProjetoDetalhe>
  falharNoPasso?: boolean
}

// O GET devolve sempre o estado atual; o POST de passo aplica o efeito no
// estado (como a API de verdade faria) para o refetch mostrar o check.
let detalheAtual: ProjetoDetalhe

function configurarBuscas(opcoes: Opcoes = {}) {
  detalheAtual = detalheFixture(opcoes.detalhe)
  buscarMock.mockImplementation((caminho: string, requisicao?: RequestInit) => {
    if (caminho === '/api/projetos/PRJ-N1-01') {
      return Promise.resolve(detalheAtual)
    }
    if (caminho === '/api/projetos/PRJ-N1-01/passos/2' && requisicao?.method === 'POST') {
      if (opcoes.falharNoPasso) {
        return Promise.reject(new Error('Conclua o passo 1 antes do passo 2.'))
      }
      detalheAtual = {
        ...detalheAtual,
        passos: detalheAtual.passos.map((passo) =>
          passo.ordem === 2 ? { ...passo, concluido: true } : passo,
        ),
      }
      return Promise.resolve({ codigo: 'PRJ-N1-01' })
    }
    if (caminho === '/api/projetos/PRJ-N1-01/checklist' && requisicao?.method === 'POST') {
      return Promise.resolve({ codigo: 'PRJ-N1-01' })
    }
    return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
  })
}

function montar(rota = '/projetos/PRJ-N1-01') {
  const cliente = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={cliente}>
      <MemoryRouter initialEntries={[rota]}>
        <Routes>
          <Route path="/projetos/:codigo" element={<ProjetoDetalhePage />} />
        </Routes>
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  buscarMock.mockReset()
})

afterEach(() => {
  vi.clearAllMocks()
})

describe('ProjetoDetalhePage', () => {
  it('mostra passos com critério, progresso e status', async () => {
    configurarBuscas()
    montar()

    expect(
      await screen.findByRole('heading', { level: 1, name: 'App de tarefas no console' }),
    ).toBeInTheDocument()
    expect(screen.getByText('Em andamento')).toBeInTheDocument()
    expect(screen.getByText('1 de 3 passos concluídos')).toBeInTheDocument()

    expect(screen.getByText('Passo 1: Projeto e menu')).toBeInTheDocument()
    expect(screen.getByText('Critério: Nova tarefa aparece na lista.')).toBeInTheDocument()

    // Passo 1 já concluído (botão travado); os outros dois dão para marcar.
    expect(screen.getByRole('button', { name: 'Passo concluído' })).toBeDisabled()
    expect(screen.getAllByRole('button', { name: 'Marcar passo' })).toHaveLength(2)
  })

  it('marca um passo e salva o checklist com as três perguntas', async () => {
    const usuario = userEvent.setup()
    configurarBuscas()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'App de tarefas no console' })
    await usuario.click(screen.getAllByRole('button', { name: 'Marcar passo' })[0])

    // O refetch traz o passo 2 concluído: agora há dois botões travados.
    expect(
      await screen.findAllByRole('button', { name: 'Passo concluído' }),
    ).toHaveLength(2)

    const caixas = screen.getAllByRole('checkbox')
    await usuario.click(caixas[0])
    await usuario.click(caixas[1])
    await usuario.click(caixas[2])
    await usuario.click(screen.getByRole('button', { name: 'Salvar checklist' }))

    expect(buscarMock).toHaveBeenCalledWith(
      '/api/projetos/PRJ-N1-01/checklist',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ roda: true, temTestes: true, readmeExplica: true }),
      }),
    )
    expect(await screen.findByText('Checklist salvo.')).toBeInTheDocument()
  })

  it('mundo bloqueado mostra o aviso e trava as mutações', async () => {
    configurarBuscas({ detalhe: { status: 'BLOQUEADO' } })
    montar()

    await screen.findByRole('heading', { level: 1, name: 'App de tarefas no console' })
    expect(screen.getByText(/conclua o chefe do mundo anterior/i)).toBeInTheDocument()

    for (const botao of screen.getAllByRole('button')) {
      expect(botao).toBeDisabled()
    }
    for (const caixa of screen.getAllByRole('checkbox')) {
      expect(caixa).toBeDisabled()
    }
  })

  it('erro ao marcar passo aparece como alerta com a mensagem do servidor', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ falharNoPasso: true })
    montar()

    await screen.findByRole('heading', { level: 1, name: 'App de tarefas no console' })
    await usuario.click(screen.getAllByRole('button', { name: 'Marcar passo' })[0])

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Conclua o passo 1 antes do passo 2.',
    )
  })

  it('projeto inexistente mostra o estado de erro', async () => {
    configurarBuscas()
    montar('/projetos/ZZZ')

    expect(await screen.findByText('Não consegui falar com o servidor')).toBeInTheDocument()
  })
})