import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import BarraDeProgresso from './BarraDeProgresso'

describe('BarraDeProgresso', () => {
  it('expoe o valor atual para leitores de tela', () => {
    render(<BarraDeProgresso valor={6} max={9} rotulo="Modulos concluidos" />)

    const barra = screen.getByRole('progressbar', { name: 'Modulos concluidos' })
    expect(barra).toHaveAttribute('aria-valuenow', '6')
    expect(barra).toHaveAttribute('aria-valuemin', '0')
    expect(barra).toHaveAttribute('aria-valuemax', '9')
  })

  it('mostra o texto do rotulo na tela', () => {
    render(<BarraDeProgresso valor={3} max={10} rotulo="XP do nivel" texto="3 de 10" />)

    expect(screen.getByText('3 de 10')).toBeInTheDocument()
  })

  it('limita o valor entre 0 e o maximo', () => {
    const { rerender } = render(<BarraDeProgresso valor={-5} max={9} rotulo="a" />)
    expect(screen.getByRole('progressbar')).toHaveAttribute('aria-valuenow', '0')

    rerender(<BarraDeProgresso valor={99} max={9} rotulo="a" />)
    expect(screen.getByRole('progressbar')).toHaveAttribute('aria-valuenow', '9')
  })

  it('usa a versao grossa quando pedida', () => {
    render(<BarraDeProgresso valor={1} max={2} rotulo="a" versao="grossa" />)

    expect(screen.getByRole('progressbar').className).toContain('h-3')
  })
})
