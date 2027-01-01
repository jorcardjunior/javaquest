import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { TutorDto } from '../api/tipos'
import { ChatTutorProvider } from './ChatTutorProvider'
import BotaoJorcardAI from './BotaoJorcardAI'

const { buscarMock } = vi.hoisted(() => ({ buscarMock: vi.fn() }))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
}))

const RESPOSTA_IA: TutorDto = { modo: 'IA', mensagens: ['Uma variavel e um espaco nomeado.'] }

function montar(codigoExercicio?: string, rota = '/') {
  return render(
    <MemoryRouter initialEntries={[rota]}>
      <ChatTutorProvider>
        <BotaoJorcardAI codigoExercicio={codigoExercicio} />
      </ChatTutorProvider>
    </MemoryRouter>,
  )
}

function corpoDaChamada(indice = 0): Record<string, unknown> {
  const [, opcoes] = buscarMock.mock.calls[indice]
  return JSON.parse(String(opcoes.body)) as Record<string, unknown>
}

describe('BotaoJorcardAI (chat)', () => {
  beforeEach(() => {
    buscarMock.mockReset()
  })

  it('abre o painel de conversa em qualquer tela', async () => {
    const usuario = userEvent.setup()
    montar()

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))

    expect(screen.getByRole('log', { name: /conversa com o jorcard-ai/i })).toBeInTheDocument()
    expect(screen.getByText(/pergunte qualquer coisa/i)).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Configurar minha IA' })).toBeInTheDocument()
  })

  it('pergunta geral vai para /api/tutor/perguntar sem codigo', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockResolvedValue(RESPOSTA_IA)
    montar()

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))
    await usuario.type(screen.getByLabelText(/pergunta para o jorcard-ai/i), 'o que e log?')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))

    expect(await screen.findByText('Uma variavel e um espaco nomeado.')).toBeInTheDocument()
    expect(buscarMock).toHaveBeenCalledTimes(1)
    const [caminho] = buscarMock.mock.calls[0]
    expect(caminho).toBe('/api/tutor/perguntar')
    // Consciência de tela (DECISOES 2027-01-01): todo pedido leva a tela em
    // que o aluno está (a rota padrão deste teste é '/', que é a Trilha).
    expect(corpoDaChamada()).toEqual({
      mensagem: 'o que e log?',
      tela: 'Trilha',
      historico: [],
    })
    expect(screen.getByText('o que e log?')).toBeInTheDocument()
  })

  it('em exercicio a pergunta leva o codigo do exercicio e o modulo em tela', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockResolvedValue(RESPOSTA_IA)
    // Rota real da pagina do exercicio (/modulos/:codigo): a IA recebe o
    // codigo do exercicio (do botao) e o modulo da URL (consciencia de
    // tela, DECISOES 2027-01-01).
    montar('N1-M01-001', '/modulos/N1-M01')

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))
    await usuario.type(screen.getByLabelText(/pergunta para o jorcard-ai/i), 'e esse laço?')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))

    await screen.findByText('Uma variavel e um espaco nomeado.')
    expect(corpoDaChamada()).toEqual({
      mensagem: 'e esse laço?',
      codigoExercicio: 'N1-M01-001',
      tela: 'Exercício',
      codigoModulo: 'N1-M01',
      historico: [],
    })
  })

  it('a segunda pergunta leva o historico da primeira', async () => {
    const usuario = userEvent.setup()
    buscarMock
      .mockResolvedValueOnce({ modo: 'IA', mensagens: ['primeira resposta'] })
      .mockResolvedValueOnce({ modo: 'IA', mensagens: ['segunda resposta'] })
    montar()

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))
    await usuario.type(screen.getByLabelText(/pergunta para o jorcard-ai/i), 'pergunta um')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))
    await screen.findByText('primeira resposta')
    await usuario.type(screen.getByLabelText(/pergunta para o jorcard-ai/i), 'pergunta dois')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))
    await screen.findByText('segunda resposta')

    expect(corpoDaChamada(1)).toEqual({
      mensagem: 'pergunta dois',
      tela: 'Trilha',
      historico: [{ pergunta: 'pergunta um', resposta: 'primeira resposta' }],
    })
  })

  it('a pergunta leva a tela em que o aluno esta (consciencia de tela)', async () => {
    // Pedido do Jorge (2027-01-01): "as paginas tem que se ligar a ia assim
    // que sao abertas ela deve ver" — o provider rastreia a rota e manda o
    // rotulo da tela em todo pedido (DECISOES).
    const usuario = userEvent.setup()
    buscarMock.mockResolvedValue(RESPOSTA_IA)
    montar(undefined, '/revisao')

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))
    await usuario.type(screen.getByLabelText(/pergunta para o jorcard-ai/i), 'to na revisao')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))

    await screen.findByText('Uma variavel e um espaco nomeado.')
    expect(corpoDaChamada()).toEqual({
      mensagem: 'to na revisao',
      tela: 'Revisão',
      historico: [],
    })
  })

  it('falha mostra o alerta e tira a pergunta da lista (retry limpo)', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockRejectedValue(new Error('Você fez muitas perguntas ao tutor em pouco tempo.'))
    montar()

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))
    await usuario.type(screen.getByLabelText(/pergunta para o jorcard-ai/i), 'oi')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('muitas perguntas')
    expect(screen.queryByText('oi')).not.toBeInTheDocument()
  })

  it('limpar conversa esvazia o log', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockResolvedValue(RESPOSTA_IA)
    montar()

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))
    await usuario.type(screen.getByLabelText(/pergunta para o jorcard-ai/i), 'oi')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))
    await screen.findByText('Uma variavel e um espaco nomeado.')

    await usuario.click(screen.getByRole('button', { name: 'Limpar conversa' }))

    expect(screen.queryByText('oi')).not.toBeInTheDocument()
    expect(screen.queryByText('Uma variavel e um espaco nomeado.')).not.toBeInTheDocument()
    expect(screen.getByText(/pergunte qualquer coisa/i)).toBeInTheDocument()
  })
})