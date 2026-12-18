import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { ExercicioDto, Opcao } from '../../api/tipos'
import MultiplaEscolha from './MultiplaEscolha'

const EXERCICIO: ExercicioDto = {
  codigo: 'N1-M01-001',
  tipo: 'MULTIPLA_ESCOLHA',
  dificuldade: 1,
  boss: false,
  enunciado: 'Qual é o tipo de uma variável que guarda um texto?',
  dicasDisponiveis: 3,
}

const OPCOES: Opcao[] = [
  { id: 'A', texto: 'int' },
  { id: 'B', texto: 'String' },
  { id: 'C', texto: 'boolean' },
  { id: 'D', texto: 'char' },
]

function montar(opcoes = OPCOES, travado = false, aoEscolher = vi.fn()) {
  const retorno = render(
    <MultiplaEscolha
      exercicio={EXERCICIO}
      opcoes={opcoes}
      resposta={null}
      resultado={null}
      travado={travado}
      aoEscolher={aoEscolher}
    />,
  )
  return { ...retorno, aoEscolher }
}

describe('MultiplaEscolha', () => {
  it('mostra as quatro opções numeradas e escolhe ao clicar', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar()

    expect(screen.getByRole('button', { name: /\(1\) int/ })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /\(2\) String/ })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /\(3\) boolean/ })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /\(4\) char/ })).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: /\(2\) String/ }))

    expect(aoEscolher).toHaveBeenCalledWith({ id: 'B' })
  })

  it('marca a opção escolhida com aria-pressed', () => {
    render(
      <MultiplaEscolha
        exercicio={EXERCICIO}
        opcoes={OPCOES}
        resposta={{ id: 'C' }}
        resultado={null}
        travado={false}
        aoEscolher={vi.fn()}
      />,
    )

    expect(screen.getByRole('button', { name: /\(3\) boolean/ })).toHaveAttribute(
      'aria-pressed',
      'true',
    )
    expect(screen.getByRole('button', { name: /\(1\) int/ })).toHaveAttribute(
      'aria-pressed',
      'false',
    )
  })

  it('fica travado depois de verificar', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar(OPCOES, true)

    const opcao = screen.getByRole('button', { name: /\(1\) int/ })
    expect(opcao).toBeDisabled()
    await usuario.click(opcao)

    expect(aoEscolher).not.toHaveBeenCalled()
  })
})
