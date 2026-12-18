import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { ExercicioDto, Opcao } from '../../api/tipos'
import Lacuna from './Lacuna'

const EXERCICIO: ExercicioDto = {
  codigo: 'N1-M04-002',
  tipo: 'LACUNA',
  dificuldade: 2,
  boss: false,
  enunciado: 'Complete a condição do laço para que o programa imprima 1 2 3.',
  codigoFonte:
    'public class Main {\n    for (int i = 1; i ___ 3; i++) {\n        System.out.print(i + " ");\n    }\n}',
  dicasDisponiveis: 3,
}

const OPCOES: Opcao[] = [
  { id: 'A', texto: '<' },
  { id: 'B', texto: '<=' },
  { id: 'C', texto: '==' },
  { id: 'D', texto: '!=' },
]

function montar(resposta: { id: string } | null = null, travado = false, aoEscolher = vi.fn()) {
  const retorno = render(
    <Lacuna
      exercicio={EXERCICIO}
      opcoes={OPCOES}
      resposta={resposta}
      resultado={null}
      travado={travado}
      aoEscolher={aoEscolher}
    />,
  )
  return { ...retorno, aoEscolher }
}

describe('Lacuna', () => {
  it('mostra a lacuna destacada e as peças', () => {
    montar()

    expect(screen.getByText('___')).toBeInTheDocument()
    expect(screen.getByLabelText('Código com lacuna')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /\(1\) </ })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /\(2\) <=/ })).toBeInTheDocument()
  })

  it('preenche a lacuna em tempo real ao escolher a peça', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher, rerender } = montar()
    const codigo = screen.getByLabelText('Código com lacuna')

    expect(codigo).toHaveTextContent('___')

    await usuario.click(screen.getByRole('button', { name: /\(2\) <=/ }))
    expect(aoEscolher).toHaveBeenCalledWith({ id: 'B' })

    rerender(
      <Lacuna
        exercicio={EXERCICIO}
        opcoes={OPCOES}
        resposta={{ id: 'B' }}
        resultado={null}
        travado={false}
        aoEscolher={aoEscolher}
      />,
    )

    expect(codigo).toHaveTextContent('i <= 3')
    expect(codigo).not.toHaveTextContent('___')
    expect(screen.getByRole('button', { name: /\(2\) <=/ })).toHaveAttribute(
      'aria-pressed',
      'true',
    )
  })

  it('fica travado depois de verificar', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar(null, true)

    const peca = screen.getByRole('button', { name: /\(3\) ==/ })
    expect(peca).toBeDisabled()
    await usuario.click(peca)

    expect(aoEscolher).not.toHaveBeenCalled()
  })
})
