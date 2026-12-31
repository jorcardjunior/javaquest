import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { ExercicioDto, Opcao } from '../../api/tipos'
import DiagnosticoDePilha from './DiagnosticoDePilha'

const EXERCICIO: ExercicioDto = {
  codigo: 'N1-M06-090',
  tipo: 'DIAGNOSTICO',
  dificuldade: 3,
  boss: false,
  enunciado: 'Leia a pilha de execução abaixo e escolha a causa do erro.',
  codigoFonte:
    'public class Main {\n    public static void main(String[] args) {\n        int[] notas = {10, 8, 6};\n        for (int i = 0; i <= notas.length; i++) {\n            System.out.println(notas[i]);\n        }\n    }\n}',
  pilha:
    'Exception in thread "main" java.lang.ArrayIndexOutOfBoundsException: Index 3 out of bounds for length 3\n\tat Main.main(Main.java:6)',
  dicasDisponiveis: 3,
}

const OPCOES: Opcao[] = [
  { id: 'A', texto: 'O laço parou depois do último índice (i <= length)' },
  { id: 'B', texto: 'O array tem tamanho errado' },
  { id: 'C', texto: 'println deveria ser print' },
  { id: 'D', texto: 'O laço deveria começar em 1' },
]

function montar(resposta: { id: string } | null = null, travado = false, aoEscolher = vi.fn()) {
  const retorno = render(
    <DiagnosticoDePilha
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

describe('DiagnosticoDePilha', () => {
  it('mostra o código com o erro e a pilha lado a lado', () => {
    montar()

    expect(screen.getByLabelText('Código com o erro')).toBeInTheDocument()
    expect(screen.getByLabelText('Pilha de execução')).toHaveTextContent(
      'ArrayIndexOutOfBoundsException',
    )
    expect(screen.getByLabelText('Pilha de execução')).toHaveTextContent('at Main.main')
  })

  it('mostra as causas numeradas e escolhe ao clicar', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar()

    expect(screen.getByRole('group', { name: 'Causas possíveis' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /\(1\) O laço parou depois/ })).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: /\(2\) O array/ }))

    expect(aoEscolher).toHaveBeenCalledWith({ id: 'B' })
  })

  it('marca a causa escolhida com aria-pressed', () => {
    montar({ id: 'A' })

    expect(screen.getByRole('button', { name: /\(1\) O laço parou depois/ })).toHaveAttribute(
      'aria-pressed',
      'true',
    )
    expect(screen.getByRole('button', { name: /\(3\) println/ })).toHaveAttribute(
      'aria-pressed',
      'false',
    )
  })

  it('fica travado depois de verificar', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar(null, true)

    const causa = screen.getByRole('button', { name: /\(1\) O laço parou depois/ })
    expect(causa).toBeDisabled()
    await usuario.click(causa)

    expect(aoEscolher).not.toHaveBeenCalled()
  })
})
