import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { Perfil } from '../api/tipos'
import { ChatTutorProvider } from './ChatTutorProvider'
import Layout from './Layout'

const { buscarMock } = vi.hoisted(() => ({ buscarMock: vi.fn() }))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
  buscarOpcional: vi.fn(),
  ErroDeApi: class ErroDeApi extends Error {},
}))

const PERFIL: Perfil = {
  nome: 'Jorge',
  xpTotal: 1240,
  nivelJogador: 3,
  xpNivelAtual: 40,
  xpProximoNivel: 100,
  streakAtual: 7,
  maiorStreak: 12,
  metaDiaria: 10,
  respondidasHoje: 4,
  sequenciaDesafios: 2,
  conquistas: [],
}

function montar(rota: string) {
  const cliente = new QueryClient({ defaultOptions: { queries: { retry: false } } })
  return render(
    <QueryClientProvider client={cliente}>
      <MemoryRouter initialEntries={[rota]}>
        <ChatTutorProvider>
          <Routes>
            <Route element={<Layout />}>
              <Route path="/" element={<div>Página da trilha</div>} />
              <Route path="/modulos/:codigo" element={<div>Página do exercício</div>} />
              <Route path="/revisao" element={<div>Página da revisão</div>} />
              <Route path="/tutor" element={<div>Página do tutor</div>} />
            </Route>
          </Routes>
        </ChatTutorProvider>
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  buscarMock.mockImplementation((caminho: string) =>
    Promise.resolve(caminho.includes('revisao') ? { total: 0, itens: [] } : PERFIL),
  )
})

describe('Layout', () => {
  it('esconde barra e navegação na tela de exercício', async () => {
    montar('/modulos/N1-M04')

    expect(await screen.findByText('Página do exercício')).toBeInTheDocument()
    expect(screen.queryByRole('navigation')).not.toBeInTheDocument()
    expect(screen.queryByRole('banner')).not.toBeInTheDocument()
    expect(screen.queryByText('JavaQuest')).not.toBeInTheDocument()
  })

  it('mantém barra e navegação nas demais telas', async () => {
    montar('/')

    expect(await screen.findByText('Página da trilha')).toBeInTheDocument()
    expect(screen.getAllByRole('navigation')).toHaveLength(2)
    expect(screen.getByRole('banner')).toBeInTheDocument()
    expect(screen.getAllByText('JavaQuest').length).toBeGreaterThan(0)
    expect(await screen.findByText('1.240')).toBeInTheDocument()
    // Jorcard-AI (pedido do Jorge, 2027-01-01): o botao flutuante aparece.
    expect(screen.getByRole('button', { name: /Jorcard-AI/ })).toBeInTheDocument()
  })

  it('nao monta o botao Jorcard-AI na pagina /tutor', async () => {
    montar('/tutor')

    expect(await screen.findByText('Página do tutor')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /Jorcard-AI/ })).not.toBeInTheDocument()
  })

  it('nao monta o botao Jorcard-AI na pagina /revisao (la a pagina monta o proprio, com codigo)', async () => {
    montar('/revisao')

    expect(await screen.findByText('Página da revisão')).toBeInTheDocument()
    // Jorcard-AI (pedido do Jorge, 2027-01-01): a RevisaoPage monta o botão
    // com o código do exercício em revisão — o genérico da Layout sairia sem
    // contexto (DECISOES 2027-01-01).
    expect(screen.queryByRole('button', { name: /Jorcard-AI/ })).not.toBeInTheDocument()
  })
})
