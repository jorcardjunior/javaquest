import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { ExercicioDto, Opcao } from '../../api/tipos'
import VerdadeiroFalso from './VerdadeiroFalso'

const EXERCICIO: ExercicioDto = {
  codigo: 'N1-M01-002',
  tipo: 'VERDADEIRO_FALSO',
  dificuldade: 2,
  boss: false,
  enunciado: 'O código abaixo compila sem erros.',
  dicasDisponiveis: 3,
}

const OPCOES: Opcao[] = [
  { id: 'V', texto: 'Verdadeiro' },
  { id: 'F', texto: 'Falso' },
]

function montar(travado = false, aoEscolher = vi.fn()) {
  const retorno = render(
    <VerdadeiroFalso
      exercicio={EXERCICIO}
      opcoes={OPCOES}
      resposta={null}
      resultado={null}
      travado={travado}
      aoEscolher={aoEscolher}
    />,
  )
  return { ...retorno, aoEscolher }
}

describe('VerdadeiroFalso', () => {
  it('mostra os dois botões grandes e escolhe ao clicar', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar()

    expect(screen.getByRole('button', { name: /\(1\) Verdadeiro/ })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /\(2\) Falso/ })).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: /\(2\) Falso/ }))

    expect(aoEscolher).toHaveBeenCalledWith({ id: 'F' })
  })

  it('marca a resposta escolhida', () => {
    render(
      <VerdadeiroFalso
        exercicio={EXERCICIO}
        opcoes={OPCOES}
        resposta={{ id: 'V' }}
        resultado={null}
        travado={false}
        aoEscolher={vi.fn()}
      />,
    )

    expect(screen.getByRole('button', { name: /\(1\) Verdadeiro/ })).toHaveAttribute(
      'aria-pressed',
      'true',
    )
    expect(screen.getByRole('button', { name: /\(2\) Falso/ })).toHaveAttribute(
      'aria-pressed',
      'false',
    )
  })

  it('fica travado depois de verificar', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar(true)

    const botao = screen.getByRole('button', { name: /\(1\) Verdadeiro/ })
    expect(botao).toBeDisabled()
    await usuario.click(botao)

    expect(aoEscolher).not.toHaveBeenCalled()
  })
})
