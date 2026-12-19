import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import Celebracao from './Celebracao'

function montar(aoContinuar = vi.fn()) {
  render(<Celebracao titulo="Subiu de nível!" xp={25} aoContinuar={aoContinuar} />)
  return aoContinuar
}

afterEach(() => {
  Reflect.deleteProperty(window, 'matchMedia')
  vi.restoreAllMocks()
  vi.clearAllMocks()
})

describe('Celebracao', () => {
  it('mostra título, XP, confete e continua pelo botão', async () => {
    const usuario = userEvent.setup()
    const aoContinuar = montar()

    expect(screen.getByRole('dialog', { name: 'Subiu de nível!' })).toBeInTheDocument()
    expect(screen.getByText('+25 XP')).toBeInTheDocument()
    expect(screen.getByTestId('confete')).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))
    expect(aoContinuar).toHaveBeenCalledTimes(1)
  })

  it('é pulável tocando no fundo', async () => {
    const usuario = userEvent.setup()
    const aoContinuar = montar()

    await usuario.click(screen.getByRole('button', { name: 'Pular celebração' }))
    expect(aoContinuar).toHaveBeenCalledTimes(1)
  })

  it('desliga o confete com prefers-reduced-motion', () => {
    Object.defineProperty(window, 'matchMedia', {
      configurable: true,
      writable: true,
      value: vi.fn().mockReturnValue({
        matches: true,
        media: '(prefers-reduced-motion: reduce)',
        onchange: null,
        addListener: vi.fn(),
        removeListener: vi.fn(),
        addEventListener: vi.fn(),
        removeEventListener: vi.fn(),
        dispatchEvent: vi.fn(),
      }),
    })

    montar()

    expect(screen.queryByTestId('confete')).not.toBeInTheDocument()
    expect(screen.getByRole('dialog', { name: 'Subiu de nível!' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Continuar' })).toBeInTheDocument()
  })
})
