import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { ExercicioDto, Opcao } from '../../api/tipos'
import SaidaDoCodigo from './SaidaDoCodigo'

const EXERCICIO: ExercicioDto = {
  codigo: 'N1-M02-001',
  tipo: 'SAIDA_DO_CODIGO',
  dificuldade: 1,
  boss: false,
  enunciado: 'O que o programa imprime?',
  codigoFonte:
    'public class Main {\n    public static void main(String[] args) {\n        int a = 7;\n        int b = 2;\n        System.out.println(a / b);\n    }\n}',
  dicasDisponiveis: 3,
}

const OPCOES: Opcao[] = [
  { id: 'A', texto: '3.5' },
  { id: 'B', texto: '3' },
  { id: 'C', texto: '4' },
  { id: 'D', texto: '3.0' },
]

function montar(opcoes = OPCOES, travado = false, aoEscolher = vi.fn()) {
  const retorno = render(
    <SaidaDoCodigo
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

describe('SaidaDoCodigo', () => {
  it('mostra o código e as saídas em fonte monoespaçada', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar()

    expect(screen.getByLabelText('Código do programa')).toBeInTheDocument()
    expect(screen.getByText('System.out.println(a / b);')).toBeInTheDocument()

    const opcao = screen.getByRole('button', { name: /\(2\) 3/ })
    expect(opcao.querySelector('span.whitespace-pre')).toHaveClass('font-mono')

    await usuario.click(opcao)
    expect(aoEscolher).toHaveBeenCalledWith({ id: 'B' })
  })

  it('renderiza saída de várias linhas como texto exato', () => {
    montar([
      { id: 'A', texto: '1 2 3' },
      { id: 'B', texto: 'linha um\nlinha dois' },
    ])

    expect(screen.getByRole('button', { name: /linha um\nlinha dois/ })).toBeInTheDocument()
  })

  it('com traço, troca o bloco estático pelo stepper', async () => {
    const usuario = userEvent.setup()
    render(
      <SaidaDoCodigo
        exercicio={{
          ...EXERCICIO,
          codigoFonte: 'public class Main {\n    int x = 5;\n    System.out.println(x);\n}',
          rastreio: [
            {
              linha: 2,
              explicacao: 'x começa valendo 5.',
              estado: [{ variavel: 'x', valor: '5' }],
              saidaAcumulada: '',
            },
            {
              linha: 3,
              explicacao: 'imprime o valor de x.',
              estado: [{ variavel: 'x', valor: '5' }],
              saidaAcumulada: '5',
            },
          ],
        }}
        opcoes={OPCOES}
        resposta={null}
        resultado={null}
        travado={false}
        aoEscolher={vi.fn()}
      />,
    )

    expect(screen.getByLabelText('Rastreio passo a passo')).toBeInTheDocument()
    expect(screen.getByText('Passo 1 de 2')).toBeInTheDocument()

    await usuario.click(screen.getByLabelText('Próximo passo'))
    expect(screen.getByText('imprime o valor de x.')).toBeInTheDocument()
  })

  it('fica travado depois de verificar', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar(OPCOES, true)

    const opcao = screen.getByRole('button', { name: /\(1\) 3.5/ })
    expect(opcao).toBeDisabled()
    await usuario.click(opcao)

    expect(aoEscolher).not.toHaveBeenCalled()
  })
})
