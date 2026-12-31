import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import type { PassoRastreio } from '../../api/tipos'
import { RastreioPassoAPasso } from './RastreioPassoAPasso'

const CODIGO = [
  'public class Main {',
  '    public static void main(String[] args) {',
  '        int x = 5;',
  '        x = x + 1;',
  '        System.out.println(x);',
  '    }',
  '}',
].join('\n')

const PASSOS: PassoRastreio[] = [
  {
    linha: 3,
    explicacao: 'x começa valendo 5.',
    estado: [{ variavel: 'x', valor: '5' }],
    saidaAcumulada: '',
  },
  {
    linha: 4,
    explicacao: 'x = 5 + 1 = 6.',
    estado: [{ variavel: 'x', valor: '6' }],
    saidaAcumulada: '',
  },
  {
    linha: 5,
    explicacao: 'imprime o valor de x.',
    estado: [{ variavel: 'x', valor: '6' }],
    saidaAcumulada: '6',
  },
]

describe('RastreioPassoAPasso', () => {
  it('começa no primeiro passo e navega entre os passos', async () => {
    const usuario = userEvent.setup()
    render(<RastreioPassoAPasso codigo={CODIGO} passos={PASSOS} />)

    expect(screen.getByText('Passo 1 de 3')).toBeInTheDocument()
    expect(screen.getByText('x começa valendo 5.')).toBeInTheDocument()
    expect(screen.getByRole('cell', { name: '5' })).toBeInTheDocument()
    expect(screen.getByLabelText('Saída até agora')).toHaveTextContent('(nada impresso ainda)')
    expect(screen.getByLabelText('Passo anterior')).toBeDisabled()

    await usuario.click(screen.getByLabelText('Próximo passo'))
    expect(screen.getByText('Passo 2 de 3')).toBeInTheDocument()
    expect(screen.getByText('x = 5 + 1 = 6.')).toBeInTheDocument()
    expect(screen.getByRole('cell', { name: '6' })).toBeInTheDocument()

    await usuario.click(screen.getByLabelText('Próximo passo'))
    expect(screen.getByLabelText('Próximo passo')).toBeDisabled()
    expect(screen.getByText('imprime o valor de x.')).toBeInTheDocument()
    expect(screen.getByLabelText('Saída até agora')).toHaveTextContent('6')
  })

  it('destaca no código a linha do passo atual', async () => {
    const usuario = userEvent.setup()
    render(<RastreioPassoAPasso codigo={CODIGO} passos={PASSOS} />)

    expect(screen.getByText('int x = 5;').parentElement).toHaveClass('bg-warning/10')

    await usuario.click(screen.getByLabelText('Próximo passo'))
    expect(screen.getByText('int x = 5;').parentElement).not.toHaveClass('bg-warning/10')
    expect(screen.getByText('x = x + 1;').parentElement).toHaveClass('bg-warning/10')
  })

  it('avisa quando o passo ainda não tem variáveis', () => {
    render(
      <RastreioPassoAPasso
        codigo={CODIGO}
        passos={[
          { linha: 2, explicacao: 'o programa começa.', estado: [], saidaAcumulada: '' },
          PASSOS[1],
        ]}
      />,
    )

    expect(screen.getByText('Ainda não há variáveis.')).toBeInTheDocument()
  })
})
