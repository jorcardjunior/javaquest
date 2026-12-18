import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { Opcao, Resultado } from '../../api/tipos'
import PainelDeFeedback from './PainelDeFeedback'

const OPCOES: Opcao[] = [
  { id: 'A', texto: '3.5' },
  { id: 'B', texto: '3' },
]

const BASE: Resultado = {
  correto: true,
  explicacao: 'A divisão entre int trunca a parte decimal.',
  xpGanho: 25,
  xpTotal: 1240,
  nivelJogador: 3,
  subiuDeNivel: false,
  streakAtual: 7,
  conquistasNovas: [],
  moduloConcluido: false,
  bossLiberado: false,
  entrouNaRevisao: false,
}

const LINHAS = ['        }', '        int soma = 0;', '        System.out.println(soma);']

const CODIGO =
  'public class Main {\n    public static void main(String[] args) {\n        int idade = 18;\n        if (idade > 18) {\n            System.out.println("Maior");\n        }\n    }\n}'

const CODIGO_CORRIGIDO = CODIGO.replace('idade > 18', 'idade >= 18')

describe('PainelDeFeedback', () => {
  it('mostra o acerto com XP, microcopy e foco em Continuar', async () => {
    const usuario = userEvent.setup()
    const aoContinuar = vi.fn()
    render(<PainelDeFeedback resultado={BASE} opcoes={OPCOES} aoContinuar={aoContinuar} />)

    const painel = screen.getByRole('status')
    expect(painel).toHaveTextContent(
      /Isso aí!|Na mosca!|Boa leitura do código!|Exato\.|Mandou bem!/,
    )
    expect(painel).toHaveTextContent('+25 XP')
    expect(screen.queryByText('Resposta correta:')).not.toBeInTheDocument()

    const continuar = screen.getByRole('button', { name: 'Continuar' })
    expect(continuar).toHaveFocus()

    await usuario.click(continuar)
    expect(aoContinuar).toHaveBeenCalledTimes(1)
  })

  it('mostra a resposta correta e a nota de revisão no erro', () => {
    render(
      <PainelDeFeedback
        resultado={{
          ...BASE,
          correto: false,
          respostaCorreta: { id: 'B' },
          xpGanho: 0,
          entrouNaRevisao: true,
        }}
        opcoes={OPCOES}
        aoContinuar={vi.fn()}
      />,
    )

    const painel = screen.getByRole('status')
    expect(painel).not.toHaveTextContent('XP')
    const rotulo = screen.getByText('Resposta correta:')
    expect(rotulo.parentElement).toHaveTextContent('3')
    expect(painel).toHaveTextContent('Este exercício volta na revisão de amanhã.')
    expect(screen.queryByText('Código corrigido')).not.toBeInTheDocument()
  })

  it('mostra a resposta correta de OrdenarLinhas na ordem certa', () => {
    render(
      <PainelDeFeedback
        resultado={{
          ...BASE,
          correto: false,
          respostaCorreta: { ordem: [1, 2, 0] },
          xpGanho: 0,
        }}
        opcoes={[]}
        linhas={LINHAS}
        aoContinuar={vi.fn()}
      />,
    )

    const rotulo = screen.getByText('Resposta correta:')
    const texto = rotulo.parentElement?.textContent ?? ''
    expect(texto.indexOf('int soma = 0;')).toBeLessThan(texto.indexOf('System.out.println(soma);'))
    expect(texto.indexOf('System.out.println(soma);')).toBeLessThan(texto.indexOf('}'))
  })

  it('mostra o código corrigido no erro', () => {
    render(
      <PainelDeFeedback
        resultado={{
          ...BASE,
          correto: false,
          respostaCorreta: { id: 'B' },
          xpGanho: 0,
          codigoCorrigido: CODIGO_CORRIGIDO,
        }}
        opcoes={OPCOES}
        codigoFonte={CODIGO}
        aoContinuar={vi.fn()}
      />,
    )

    expect(screen.getByText('Código corrigido')).toBeInTheDocument()
    expect(screen.getByLabelText('Código corrigido')).toBeInTheDocument()
    expect(screen.getByText('if (idade >= 18) {')).toBeInTheDocument()
  })
})
