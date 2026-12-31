import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import SeletorDeConfianca from './SeletorDeConfianca'

describe('SeletorDeConfianca', () => {
  it('pergunta a confiança e marca a escolha (aria-pressed)', async () => {
    const usuario = userEvent.setup()
    const aoMudar = vi.fn()
    render(<SeletorDeConfianca valor={null} aoMudar={aoMudar} />)

    expect(screen.getByText('Que confiante você está?')).toBeInTheDocument()
    const sei = screen.getByRole('button', { name: 'Sei' })
    expect(sei).toHaveAttribute('aria-pressed', 'false')

    await usuario.click(sei)

    expect(aoMudar).toHaveBeenCalledWith(3)
  })

  it('reflete a escolha atual e respeita o estado desabilitado', () => {
    render(<SeletorDeConfianca valor={2} aoMudar={vi.fn()} desabilitado />)

    expect(screen.getByRole('button', { name: 'Mais ou menos' })).toHaveAttribute(
      'aria-pressed',
      'true',
    )
    expect(screen.getByRole('button', { name: 'Não sei' })).toBeDisabled()
    expect(screen.getByRole('button', { name: 'Sei' })).toBeDisabled()
  })
})