import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { ExercicioDto, Opcao, Resultado } from '../../api/tipos'
import AcheOBug from './AcheOBug'

const EXERCICIO: ExercicioDto = {
  codigo: 'N1-M03-001',
  tipo: 'ACHE_O_BUG',
  dificuldade: 2,
  boss: false,
  enunciado: 'Em qual linha está o erro?',
  codigoFonte:
    'public class Main {\n    public static void main(String[] args) {\n        int idade = 18;\n        if (idade > 18) {\n            System.out.println("Maior");\n        } else {\n            System.out.println("Menor");\n        }\n    }\n}',
  dicasDisponiveis: 3,
}

const OPCOES: Opcao[] = [
  { id: 'A', texto: 'Linha 3' },
  { id: 'B', texto: 'Linha 4' },
  { id: 'C', texto: 'Linha 6' },
  { id: 'D', texto: 'Linha 8' },
]

const RESULTADO_ERRADO: Resultado = {
  correto: false,
  respostaCorreta: { id: 'B' },
  explicacao: 'A condição deveria incluir o valor 18.',
  linhaDoBug: '4',
  xpGanho: 0,
  xpTotal: 0,
  nivelJogador: 1,
  subiuDeNivel: false,
  streakAtual: 1,
  conquistasNovas: [],
  moduloConcluido: false,
  bossLiberado: false,
  entrouNaRevisao: true,
}

function montar(
  resposta: { id: string } | null = null,
  travado = false,
  aoEscolher = vi.fn(),
  resultado: Resultado | null = null,
) {
  const retorno = render(
    <AcheOBug
      exercicio={EXERCICIO}
      opcoes={OPCOES}
      resposta={resposta}
      resultado={resultado}
      travado={travado}
      aoEscolher={aoEscolher}
    />,
  )
  return { ...retorno, aoEscolher }
}

describe('AcheOBug', () => {
  it('mostra o código com linhas clicáveis e os atalhos "Linha N"', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar()

    expect(screen.getByRole('button', { name: 'Linha 4' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Linha 8' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: '(2) Linha 4' })).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Linha 4' }))
    expect(aoEscolher).toHaveBeenCalledWith({ id: 'B' })
  })

  it('escolhe pelo atalho "Linha N" das opções', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher } = montar()

    await usuario.click(screen.getByRole('button', { name: '(3) Linha 6' }))
    expect(aoEscolher).toHaveBeenCalledWith({ id: 'C' })
  })

  it('depois de errar, pinta a linha certa em success e a escolhida em danger', () => {
    montar({ id: 'A' }, true, vi.fn(), RESULTADO_ERRADO)

    expect(screen.getByRole('button', { name: 'Linha 4' })).toHaveClass('border-success')
    expect(screen.getByRole('button', { name: 'Linha 3' })).toHaveClass('border-danger')
    expect(screen.getByRole('button', { name: 'Linha 4' })).toBeDisabled()
    expect(screen.getByRole('button', { name: '(2) Linha 4' })).toBeDisabled()
  })
})
