import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { ConfiguracaoIa } from '../api/tipos'
import TutorPage from './TutorPage'

const { buscarMock } = vi.hoisted(() => ({ buscarMock: vi.fn() }))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
}))

function fixture(sobreposicoes?: Partial<ConfiguracaoIa>): ConfiguracaoIa {
  return {
    apiUrl: null,
    modelo: null,
    chaveConfigurada: false,
    globalConfigurada: false,
    ...sobreposicoes,
  }
}

// O GET devolve o estado atual; o PUT aplica o efeito no estado (como a API
// de verdade faria) para o refetch mostrar a IA ligada.
let configuracaoAtual: ConfiguracaoIa

function configurarBuscas() {
  configuracaoAtual = fixture()
  buscarMock.mockImplementation((caminho: string, requisicao?: RequestInit) => {
    if (caminho !== '/api/tutor/configuracao') {
      return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
    }
    if (requisicao?.method === 'PUT') {
      const corpo = JSON.parse(String(requisicao.body)) as {
        apiUrl: string
        modelo: string
        apiKey?: string
      }
      configuracaoAtual = {
        apiUrl: corpo.apiUrl,
        modelo: corpo.modelo,
        chaveConfigurada: Boolean(corpo.apiKey),
        globalConfigurada: false,
      }
      return Promise.resolve(configuracaoAtual)
    }
    return Promise.resolve(configuracaoAtual)
  })
}

function montar() {
  const cliente = new QueryClient({ defaultOptions: { queries: { retry: false } } })
  return render(
    <QueryClientProvider client={cliente}>
      <MemoryRouter>
        <TutorPage />
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

describe('TutorPage', () => {
  beforeEach(() => configurarBuscas())

  it('mostra o status sem IA ligada (offline)', async () => {
    montar()

    expect(await screen.findByText('Sem IA ligada')).toBeInTheDocument()
    expect(screen.getByText(/perguntas curadas/)).toBeInTheDocument()
  })

  it('mostra a IA do site quando o .env tem IA e a pessoa não ligou a dela', async () => {
    configuracaoAtual = fixture({ globalConfigurada: true })
    montar()

    expect(await screen.findByText(/IA do site/)).toBeInTheDocument()
  })

  it('mostra a IA da pessoa, o modelo e o estado da chave', async () => {
    configuracaoAtual = fixture({
      apiUrl: 'http://minha-ia.local/v1',
      modelo: 'llama3.2',
      chaveConfigurada: true,
    })
    montar()

    expect(await screen.findByText('Usando a sua IA')).toBeInTheDocument()
    expect(screen.getByText('http://minha-ia.local/v1')).toBeInTheDocument()
    expect(screen.getByText(/Chave configurada/)).toBeInTheDocument()
    expect(
      screen.getByPlaceholderText('chave salva — deixe vazio para manter'),
    ).toBeInTheDocument()
  })

  it('salva a IA (PUT com o corpo certo) e mostra o sucesso + novo status', async () => {
    const usuario = userEvent.setup()
    montar()
    await screen.findByText('Sem IA ligada')

    await usuario.type(screen.getByLabelText(/URL da IA/), 'http://minha-ia.local/v1')
    await usuario.type(screen.getByLabelText('Modelo'), 'llama3.2')
    await usuario.type(screen.getByLabelText(/Chave/), 'sk-teste')
    await usuario.click(screen.getByRole('button', { name: 'Salvar minha IA' }))

    expect(await screen.findByText('IA salva — o tutor já passa a usá-la.'))
      .toBeInTheDocument()
    const chamadaPut = buscarMock.mock.calls.find(
      ([, requisicao]) => requisicao?.method === 'PUT',
    )
    expect(chamadaPut).toBeDefined()
    expect(JSON.parse(String(chamadaPut?.[1]?.body))).toEqual({
      apiUrl: 'http://minha-ia.local/v1',
      modelo: 'llama3.2',
      apiKey: 'sk-teste',
    })
    // Após o refetch, o status mostra a IA da pessoa ligada.
    expect(await screen.findByText('Usando a sua IA')).toBeInTheDocument()
  })

  it('mostra o erro do backend quando a URL é inválida', async () => {
    const usuario = userEvent.setup()
    montar()
    await screen.findByText('Sem IA ligada')
    buscarMock.mockImplementation((_caminho: string, requisicao?: RequestInit) => {
      if (requisicao?.method === 'PUT') {
        return Promise.reject(new Error('A URL da IA deve comecar com http:// ou https://.'))
      }
      return Promise.resolve(configuracaoAtual)
    })

    await usuario.type(screen.getByLabelText(/URL da IA/), 'localhost:11434')
    await usuario.type(screen.getByLabelText('Modelo'), 'llama3.2')
    await usuario.click(screen.getByRole('button', { name: 'Salvar minha IA' }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'A URL da IA deve comecar com http:// ou https://.',
    )
  })
})
