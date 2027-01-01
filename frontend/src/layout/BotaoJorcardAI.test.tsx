import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { describe, expect, it, vi } from 'vitest'
import type { TutorDto } from '../api/tipos'
import BotaoJorcardAI from './BotaoJorcardAI'

const { buscarMock } = vi.hoisted(() => ({ buscarMock: vi.fn() }))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
}))

const RESPOSTA_IA: TutorDto = { modo: 'IA', mensagens: ['O que o enunciado pede exatamente?'] }

function montar(rota: string, codigoExercicio?: string) {
  return render(
    <MemoryRouter initialEntries={[rota]}>
      <BotaoJorcardAI codigoExercicio={codigoExercicio} />
      <Routes>
        <Route path="/" element={<p>Página da trilha</p>} />
        <Route path="/modulos/:codigo" element={<p>Página do exercício</p>} />
        <Route path="/tutor" element={<p>Tela do tutor</p>} />
      </Routes>
    </MemoryRouter>,
  )
}

describe('BotaoJorcardAI', () => {
  it('na trilha mostra o botao e leva a pagina /tutor ao clicar', async () => {
    const usuario = userEvent.setup()
    montar('/')

    const botao = screen.getByRole('button', { name: /Jorcard-AI/ })
    expect(botao).toBeInTheDocument()

    await usuario.click(botao)

    expect(await screen.findByText('Tela do tutor')).toBeInTheDocument()
  })

  it('na tela de exercicio abre o painel e pergunta ao tutor', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockResolvedValue(RESPOSTA_IA)
    montar('/modulos/N1-M01', 'N1-M01-001')

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))

    const campo = screen.getByLabelText(/pergunta para o jorcard-ai/i)
    await usuario.type(campo, 'O que e uma variavel?')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))

    expect(await screen.findByText('O que o enunciado pede exatamente?')).toBeInTheDocument()
    expect(buscarMock).toHaveBeenCalledTimes(1)
    const [caminho, opcoes] = buscarMock.mock.calls[0]
    expect(caminho).toBe('/api/tutor/travei')
    expect(opcoes).toMatchObject({ method: 'POST' })
    expect(JSON.parse(String(opcoes.body))).toEqual({
      codigoExercicio: 'N1-M01-001',
      mensagem: 'O que e uma variavel?',
    })
  })

  it('mostra o erro do tutor no painel sem travar (rate limit)', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockRejectedValue(new Error('Você fez muitas perguntas ao tutor em pouco tempo.'))
    montar('/modulos/N1-M01', 'N1-M01-001')

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))
    await usuario.type(screen.getByLabelText(/pergunta para o jorcard-ai/i), 'alguma duvida')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Você fez muitas perguntas ao tutor em pouco tempo.',
    )
  })

  it('sem codigo de exercicio (boss) o clique navega para /tutor', async () => {
    const usuario = userEvent.setup()
    montar('/modulos/N1-M01')

    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))

    expect(await screen.findByText('Tela do tutor')).toBeInTheDocument()
  })
})