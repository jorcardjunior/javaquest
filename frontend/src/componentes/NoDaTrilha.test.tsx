import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import NoDaTrilha from './NoDaTrilha'

describe('NoDaTrilha', () => {
  it('mostra o estado bloqueado com cadeado e legenda', () => {
    const { container } = render(<NoDaTrilha codigo="M05" estado="bloqueado" nivel="n1" />)

    expect(screen.getByRole('button', { name: 'M05, bloqueado' })).toBeInTheDocument()
    expect(container.querySelector('svg')).toBeInTheDocument()
    expect(screen.getByText('M05')).toBeInTheDocument()
  })

  it('mostra o estado disponivel com a cor do nivel', () => {
    const { container } = render(<NoDaTrilha codigo="M06" estado="disponivel" nivel="n2" />)

    const no = screen.getByRole('button', { name: 'M06, disponivel' })
    expect(no).toBeInTheDocument()
    expect(container.querySelector('.bg-n2')).toBeInTheDocument()
    expect(container.querySelector('.pulso-uma-vez')).toBeInTheDocument()
  })

  it('mostra o estado em andamento com o percentual', () => {
    render(<NoDaTrilha codigo="M04" estado="em_andamento" nivel="n1" progresso={60.7} />)

    expect(screen.getByRole('button', { name: 'M04, em andamento, 60 por cento' })).toBeInTheDocument()
    expect(screen.getByText('60%')).toBeInTheDocument()
  })

  it('mostra o estado concluido com o check', () => {
    const { container } = render(<NoDaTrilha codigo="M01" estado="concluido" nivel="n1" />)

    expect(screen.getByRole('button', { name: 'M01, concluido' })).toBeInTheDocument()
    expect(container.querySelector('.bg-n1')).toBeInTheDocument()
    expect(container.querySelector('svg')).toBeInTheDocument()
  })

  it('o chefe usa a forma de escudo e a legenda de chefe', () => {
    const { container } = render(
      <NoDaTrilha codigo="N1-BOSS" estado="disponivel" nivel="n1" boss />,
    )

    const no = screen.getByRole('button', { name: 'chefe do mundo, disponivel' })
    expect(no).toBeInTheDocument()
    expect(screen.getByText('Chefe do mundo')).toBeInTheDocument()
    expect(container.querySelector('[style*="clip-path"]')).toBeInTheDocument()
  })

  it('responde ao clique e ao teclado', async () => {
    const usuario = userEvent.setup()
    const aoClicar = vi.fn()
    render(<NoDaTrilha codigo="M02" estado="disponivel" nivel="n1" aoClicar={aoClicar} />)

    const no = screen.getByRole('button', { name: 'M02, disponivel' })
    no.focus()
    await usuario.keyboard('{Enter}')
    expect(aoClicar).toHaveBeenCalledTimes(1)

    await usuario.click(no)
    expect(aoClicar).toHaveBeenCalledTimes(2)
  })
})
