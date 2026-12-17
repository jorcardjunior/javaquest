import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import Botao from './Botao'

describe('Botao', () => {
  it('renderiza as quatro variantes com o rotulo', () => {
    render(
      <>
        <Botao variante="primario">Verificar</Botao>
        <Botao variante="secundario">Voltar</Botao>
        <Botao variante="fantasma">Pular</Botao>
        <Botao variante="perigo">Sair</Botao>
      </>,
    )

    expect(screen.getByRole('button', { name: 'Verificar' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Voltar' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Pular' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Sair' })).toBeInTheDocument()
  })

  it('dispara o clique e e botao por padrao (nao envia formulario)', async () => {
    const usuario = userEvent.setup()
    const aoClicar = vi.fn()
    render(<Botao onClick={aoClicar}>Continuar</Botao>)

    const botao = screen.getByRole('button', { name: 'Continuar' })
    expect(botao).toHaveAttribute('type', 'button')

    await usuario.click(botao)
    expect(aoClicar).toHaveBeenCalledTimes(1)
  })

  it('esta desabilitado e anuncia carregamento', () => {
    render(
      <Botao carregando>Verificando</Botao>,
    )

    const botao = screen.getByRole('button', { name: /Verificando/ })
    expect(botao).toBeDisabled()
    expect(botao).toHaveAttribute('aria-busy', 'true')
  })

  it('nao dispara clique quando desabilitado', async () => {
    const usuario = userEvent.setup()
    const aoClicar = vi.fn()
    render(
      <Botao disabled onClick={aoClicar}>
        Enfrentar o chefe
      </Botao>,
    )

    await usuario.click(screen.getByRole('button', { name: 'Enfrentar o chefe' }))
    expect(aoClicar).not.toHaveBeenCalled()
  })
})
