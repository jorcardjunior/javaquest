import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import ResumoDaSessao from './ResumoDaSessao'
import { formatarTempo } from './tempo'

function montar(sobrescrita: Partial<Parameters<typeof ResumoDaSessao>[0]> = {}) {
  const aoProximaSessao = vi.fn()
  const aoVoltarATrilha = vi.fn()
  const retorno = render(
    <ResumoDaSessao
      acertos={8}
      total={10}
      xpGanho={145}
      tempoMs={125_000}
      streakAtual={7}
      conquistas={['Primeiro passo']}
      erros={['Qual o tipo de uma variável que aceita qualquer valor?']}
      aoProximaSessao={aoProximaSessao}
      aoVoltarATrilha={aoVoltarATrilha}
      {...sobrescrita}
    />,
  )
  return { ...retorno, aoProximaSessao, aoVoltarATrilha }
}

describe('ResumoDaSessao', () => {
  it('mostra acertos com barra, XP, tempo e streak', () => {
    montar()

    expect(
      screen.getByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).toBeInTheDocument()
    expect(screen.getByText('8/10')).toBeInTheDocument()

    const barra = screen.getByRole('progressbar', { name: 'Acertos da sessão' })
    expect(barra).toHaveAttribute('aria-valuenow', '80')
    expect(barra.firstElementChild).toHaveStyle({ width: '80%' })

    expect(screen.getByText('+145 XP')).toBeInTheDocument()
    expect(screen.getByText('2:05')).toBeInTheDocument()
    expect(screen.getByText('7')).toBeInTheDocument()
  })

  it('lista conquistas novas e erros que voltam na revisão', () => {
    montar()

    expect(screen.getByRole('list', { name: 'Conquistas novas' })).toHaveTextContent(
      'Primeiro passo',
    )
    expect(screen.getByText('Voltam na revisão')).toBeInTheDocument()
    expect(screen.getByRole('list', { name: 'Exercícios para revisão' })).toHaveTextContent(
      'Qual o tipo de uma variável que aceita qualquer valor?',
    )
  })

  it('sem erros e sem conquistas, esconde as listas', () => {
    montar({ conquistas: [], erros: [] })

    expect(screen.queryByText('Voltam na revisão')).not.toBeInTheDocument()
    expect(screen.queryByText('Conquistas novas')).not.toBeInTheDocument()
  })

  it('dispara os botões Próxima sessão e Voltar à trilha', async () => {
    const usuario = userEvent.setup()
    const { aoProximaSessao, aoVoltarATrilha } = montar()

    await usuario.click(screen.getByRole('button', { name: 'Próxima sessão' }))
    await usuario.click(screen.getByRole('button', { name: 'Voltar à trilha' }))

    expect(aoProximaSessao).toHaveBeenCalledTimes(1)
    expect(aoVoltarATrilha).toHaveBeenCalledTimes(1)
  })

  it('formata o tempo em minutos:segundos', () => {
    expect(formatarTempo(0)).toBe('0:00')
    expect(formatarTempo(65_000)).toBe('1:05')
    expect(formatarTempo(3_600_000)).toBe('60:00')
  })
})
