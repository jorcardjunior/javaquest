import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { CartaoHoje, CartaoResultado } from '../api/tipos'
import { CartaoDeTeoria } from './CartaoDeTeoria'

const CARTAO_NOVO: CartaoHoje = {
  codigo: 'N1-M01-C01',
  moduloCodigo: 'N1-M01',
  pergunta: 'O que a palavra-chave static faz?',
  conceitos: ['static', 'memória'],
  novo: true,
}

const CARTAO_EM_REVISAO: CartaoHoje = {
  ...CARTAO_NOVO,
  novo: false,
  caixa: 2,
  proximaRevisao: '2026-12-28',
}

const RESULTADO: CartaoResultado = {
  codigo: 'N1-M01-C01',
  correto: true,
  resposta: 'static faz o membro pertencer à classe, e não à instância.',
  caixa: 2,
  dominado: false,
  proximaRevisao: '2026-12-30',
  streakAtual: 3,
}

function montar(sobreposicoes: Partial<React.ComponentProps<typeof CartaoDeTeoria>> = {}) {
  const aoDeclarar = vi.fn()
  const aoProximo = vi.fn()
  render(
    <CartaoDeTeoria
      cartao={CARTAO_NOVO}
      resultado={null}
      enviando={false}
      erro={null}
      aoDeclarar={aoDeclarar}
      aoProximo={aoProximo}
      {...sobreposicoes}
    />,
  )
  return { aoDeclarar, aoProximo }
}

describe('CartaoDeTeoria', () => {
  it('na frente mostra a pergunta e esconde a resposta (R9)', () => {
    montar()

    expect(screen.getByText('O que a palavra-chave static faz?')).toBeInTheDocument()
    expect(screen.getByText('Novo')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /virar cartão/i })).toBeInTheDocument()
    expect(screen.queryByText(/pertencer à classe/)).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /errei/i })).not.toBeInTheDocument()
  })

  it('cartão em revisão mostra a caixa na frente', () => {
    montar({ cartao: CARTAO_EM_REVISAO })

    expect(screen.getByText('Caixa 2')).toBeInTheDocument()
    expect(screen.queryByText('Novo')).not.toBeInTheDocument()
  })

  it('ao virar, mostra a declaração e continua sem a resposta', async () => {
    const usuario = userEvent.setup()
    montar()

    await usuario.click(screen.getByRole('button', { name: /virar cartão/i }))

    expect(screen.getByRole('button', { name: /^errei$/i })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /^acertei$/i })).toBeInTheDocument()
    expect(screen.queryByText(/pertencer à classe/)).not.toBeInTheDocument()
  })

  it('declarar acertei chama aoDeclarar com true', async () => {
    const usuario = userEvent.setup()
    const { aoDeclarar } = montar()

    await usuario.click(screen.getByRole('button', { name: /virar cartão/i }))
    await usuario.click(screen.getByRole('button', { name: /^acertei$/i }))

    expect(aoDeclarar).toHaveBeenCalledWith(true)
  })

  it('declarar errei chama aoDeclarar com false', async () => {
    const usuario = userEvent.setup()
    const { aoDeclarar } = montar()

    await usuario.click(screen.getByRole('button', { name: /virar cartão/i }))
    await usuario.click(screen.getByRole('button', { name: /^errei$/i }))

    expect(aoDeclarar).toHaveBeenCalledWith(false)
  })

  it('com resultado, revela a resposta, a caixa e oferece o próximo', async () => {
    const usuario = userEvent.setup()
    const { aoProximo } = montar({ resultado: RESULTADO })

    expect(screen.getByText(/pertencer à classe/)).toBeInTheDocument()
    expect(screen.getByText(/Caixa 2 · próxima revisão em 30\/12\/2026/)).toBeInTheDocument()
    expect(screen.getByText(/3 dias seguidos/)).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: /próximo cartão/i }))
    expect(aoProximo).toHaveBeenCalledTimes(1)
  })

  it('cartão dominado anuncia a saída da revisão, sem data', () => {
    montar({
      resultado: { ...RESULTADO, dominado: true, caixa: 5, proximaRevisao: null },
    })

    expect(screen.getByText(/Cartão dominado/)).toBeInTheDocument()
    expect(screen.queryByText(/próxima revisão em/)).not.toBeInTheDocument()
  })

  it('erro de envio aparece com role=alert e os botões seguem usáveis', async () => {
    const usuario = userEvent.setup()
    const { aoDeclarar } = montar({ erro: 'Não consegui registrar sua resposta.' })

    await usuario.click(screen.getByRole('button', { name: /virar cartão/i }))
    expect(screen.getByRole('alert')).toHaveTextContent('Não consegui registrar')

    await usuario.click(screen.getByRole('button', { name: /^acertei$/i }))
    expect(aoDeclarar).toHaveBeenCalledWith(true)
  })

  it('enviando trava os botões de declaração', async () => {
    const usuario = userEvent.setup()
    montar({ enviando: true })

    await usuario.click(screen.getByRole('button', { name: /virar cartão/i }))
    expect(screen.getByRole('button', { name: /^errei$/i })).toBeDisabled()
    expect(screen.getByRole('button', { name: /^acertei$/i })).toBeDisabled()
  })
})
