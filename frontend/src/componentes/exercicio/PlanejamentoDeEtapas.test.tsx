import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { PlanejamentoDeEtapas } from './PlanejamentoDeEtapas'

const ETAPAS = ['ler as notas', 'somar', 'imprimir a média']

/** A ordem atual das etapas na tela (o embaralhamento é aleatório por mount). */
function ordemAtual(): string[] {
  return screen
    .getAllByRole('listitem')
    .map((li) => ETAPAS.find((etapa) => li.textContent?.includes(etapa))!)
}

describe('PlanejamentoDeEtapas', () => {
  it('mostra todas as etapas e avisa que não existe ordem certa', () => {
    render(<PlanejamentoDeEtapas etapas={ETAPAS} travado={false} />)

    expect(screen.getByText('Planeje o algoritmo')).toBeInTheDocument()
    expect(screen.getByText(/não existe ordem/)).toBeInTheDocument()
    expect(screen.getByLabelText('Etapas do seu plano')).toBeInTheDocument()
    for (const etapa of ETAPAS) {
      expect(screen.getByText(etapa)).toBeInTheDocument()
    }
    expect(screen.getAllByRole('listitem')).toHaveLength(ETAPAS.length)
  })

  it('descer a primeira etapa a troca com a seguinte (plano do aluno, sem correção)', async () => {
    const usuario = userEvent.setup()
    render(<PlanejamentoDeEtapas etapas={ETAPAS} travado={false} />)

    const antes = ordemAtual()
    // "Descer etapa 1" sempre existe e sempre fica habilitado com 2+ etapas.
    await usuario.click(screen.getByRole('button', { name: 'Descer etapa 1' }))
    const depois = ordemAtual()

    expect(depois[0]).toBe(antes[1])
    expect(depois[1]).toBe(antes[0])
    expect(depois[2]).toBe(antes[2])
    // Nada de feedback de certo/errado: o plano vale em qualquer ordem.
    expect(screen.queryByText(/correto|errado/i)).not.toBeInTheDocument()
  })

  it('subir a última etapa a troca com a anterior', async () => {
    const usuario = userEvent.setup()
    render(<PlanejamentoDeEtapas etapas={ETAPAS} travado={false} />)

    const antes = ordemAtual()
    await usuario.click(screen.getByRole('button', { name: 'Subir etapa 3' }))
    const depois = ordemAtual()

    expect(depois[1]).toBe(antes[2])
    expect(depois[2]).toBe(antes[1])
    expect(depois[0]).toBe(antes[0])
  })

  it('travado desliga a reordenação (plano fica somente leitura)', () => {
    render(<PlanejamentoDeEtapas etapas={ETAPAS} travado={true} />)

    expect(screen.getByRole('button', { name: 'Descer etapa 1' })).toBeDisabled()
    expect(screen.getByRole('button', { name: 'Subir etapa 2' })).toBeDisabled()
    for (const li of screen.getAllByRole('listitem')) {
      expect(li).toHaveAttribute('draggable', 'false')
    }
  })
})
