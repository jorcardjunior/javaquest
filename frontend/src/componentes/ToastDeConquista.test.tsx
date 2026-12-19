import { act, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import ToastDeConquista from './ToastDeConquista'

beforeEach(() => {
  vi.useFakeTimers()
})

afterEach(() => {
  vi.useRealTimers()
  vi.clearAllMocks()
})

describe('ToastDeConquista', () => {
  it('mostra as conquistas e esvazia sozinho depois de 4 s', () => {
    const aoEsvaziar = vi.fn()
    render(<ToastDeConquista titulos={['Persistente', 'Rastreador']} aoEsvaziar={aoEsvaziar} />)

    expect(screen.getByText('Conquista: Persistente')).toBeInTheDocument()
    expect(screen.getByText('Conquista: Rastreador')).toBeInTheDocument()

    act(() => {
      vi.advanceTimersByTime(4000)
    })
    expect(aoEsvaziar).toHaveBeenCalledTimes(1)
  })

  it('não renderiza nada sem conquistas novas', () => {
    const { container } = render(<ToastDeConquista titulos={[]} aoEsvaziar={vi.fn()} />)
    expect(container).toBeEmptyDOMElement()
  })
})
