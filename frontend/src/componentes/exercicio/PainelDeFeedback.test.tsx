import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { Opcao, Resultado } from '../../api/tipos'
import PainelDeFeedback from './PainelDeFeedback'

// E3-8: o botão "explique este erro" chama POST /api/tutor/explicar-erro;
// os testes de painel mockam o cliente (mesmo padrão de ExercicioPage.test).
const { buscarMock } = vi.hoisted(() => ({ buscarMock: vi.fn() }))

vi.mock('../../api/cliente', () => ({ buscar: buscarMock }))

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

beforeEach(() => {
  buscarMock.mockReset()
})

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

  it('CODIGO: lista os casos e esconde a referencia quando acerta', () => {
    render(
      <PainelDeFeedback
        resultado={{
          ...BASE,
          resultadosPorCaso: [
            { numero: 1, passou: true, entrada: '7', saidaEsperada: '14', saidaUsuario: '14' },
            { numero: 2, passou: true },
          ],
          codigoReferencia: 'public class Main {\n    // referencia\n}',
        }}
        opcoes={[]}
        aoContinuar={vi.fn()}
      />,
    )

    expect(screen.getByText('Resultado dos casos')).toBeInTheDocument()
    expect(screen.getByText('Caso 1')).toBeInTheDocument()
    expect(screen.getByText('Caso 2')).toBeInTheDocument()
    expect(screen.queryByText('Solução de referência')).not.toBeInTheDocument()
  })

  it('CODIGO: no erro mostra a mensagem do caso e a solucao de referencia', () => {
    render(
      <PainelDeFeedback
        resultado={{
          ...BASE,
          correto: false,
          xpGanho: 0,
          resultadosPorCaso: [
            {
              numero: 1,
              passou: false,
              mensagem: 'A saida do seu programa e diferente do esperado.',
            },
            { numero: 2, passou: true },
          ],
          codigoReferencia: 'public class Main {\n    // referencia\n}',
        }}
        opcoes={[]}
        aoContinuar={vi.fn()}
      />,
    )

    expect(screen.getByText('Resultado dos casos')).toBeInTheDocument()
    expect(screen.getByText(/A saida do seu programa/)).toBeInTheDocument()
    expect(screen.getByText('Solução de referência')).toBeInTheDocument()
    expect(screen.getByLabelText('Solução de referência')).toBeInTheDocument()
  })

  it('mostra a linha de calibração quando a confiança foi declarada (erro)', () => {
    render(
      <PainelDeFeedback
        resultado={{ ...BASE, correto: false, xpGanho: 0 }}
        opcoes={OPCOES}
        confianca={1}
        aoContinuar={vi.fn()}
      />,
    )

    const painel = screen.getByRole('status')
    expect(painel).toHaveTextContent('Calibração:')
    expect(painel).toHaveTextContent('«Não sei»')
    expect(painel).toHaveTextContent('Você sabia que não sabia')
  })

  it('linha de calibração no acerto também aparece', () => {
    render(
      <PainelDeFeedback resultado={BASE} opcoes={OPCOES} confianca={3} aoContinuar={vi.fn()} />,
    )

    expect(screen.getByRole('status')).toHaveTextContent('Confiança com razão')
  })

  it('sem confiança declarada não há linha de calibração', () => {
    render(<PainelDeFeedback resultado={BASE} opcoes={OPCOES} aoContinuar={vi.fn()} />)

    expect(screen.queryByText(/Calibração/)).not.toBeInTheDocument()
  })

  it('no erro pergunta o raciocínio do engano com as opções geradas (E3-3)', () => {
    render(
      <PainelDeFeedback
        resultado={{ ...BASE, correto: false, respostaCorreta: { id: 'B' }, xpGanho: 0 }}
        opcoes={OPCOES}
        respostaEscolhida={{ id: 'A' }}
        aoContinuar={vi.fn()}
      />,
    )

    expect(screen.getByText('Qual raciocínio explica seu engano?')).toBeInTheDocument()
    // A opção errada que o usuário escolheu vira a primeira reflexão.
    expect(screen.getByRole('radio', { name: /Caí na opção «3\.5»/ })).toBeInTheDocument()
    expect(screen.getByRole('radio', { name: /Li com pressa/ })).toBeInTheDocument()
    expect(
      screen.getByLabelText('Explique com suas palavras (opcional)'),
    ).toBeInTheDocument()
  })

  it('no acerto o bloco de autoexplicação nem aparece', () => {
    render(<PainelDeFeedback resultado={BASE} opcoes={OPCOES} aoContinuar={vi.fn()} />)

    expect(screen.queryByText('Qual raciocínio explica seu engano?')).not.toBeInTheDocument()
  })

  it('Continuar envia a opção escolhida da reflexão (E3-3)', async () => {
    const usuario = userEvent.setup()
    const aoAutoexplicar = vi.fn()
    const aoContinuar = vi.fn()
    render(
      <PainelDeFeedback
        resultado={{ ...BASE, correto: false, xpGanho: 0 }}
        opcoes={OPCOES}
        respostaEscolhida={{ id: 'B' }}
        aoAutoexplicar={aoAutoexplicar}
        aoContinuar={aoContinuar}
      />,
    )

    await usuario.click(screen.getByRole('radio', { name: /Li com pressa/ }))
    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(aoAutoexplicar).toHaveBeenCalledWith({ opcao: 'LEI_COM_PRESSA', texto: undefined })
    expect(aoContinuar).toHaveBeenCalledTimes(1)
  })

  it('CODIGO (sem opções): só texto livre, que o Continuar envia', async () => {
    const usuario = userEvent.setup()
    const aoAutoexplicar = vi.fn()
    render(
      <PainelDeFeedback
        resultado={{ ...BASE, correto: false, xpGanho: 0 }}
        opcoes={[]}
        aoAutoexplicar={aoAutoexplicar}
        aoContinuar={vi.fn()}
      />,
    )

    expect(screen.queryAllByRole('radio')).toHaveLength(0)
    await usuario.type(
      screen.getByLabelText('Explique com suas palavras (opcional)'),
      'Troquei > por >= sem perceber.',
    )
    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(aoAutoexplicar).toHaveBeenCalledWith({
      opcao: undefined,
      texto: 'Troquei > por >= sem perceber.',
    })
  })

  it('reflexão é opcional: sem escolha, Continuar não envia nada', async () => {
    const usuario = userEvent.setup()
    const aoAutoexplicar = vi.fn()
    render(
      <PainelDeFeedback
        resultado={{ ...BASE, correto: false, xpGanho: 0 }}
        opcoes={OPCOES}
        aoAutoexplicar={aoAutoexplicar}
        aoContinuar={vi.fn()}
      />,
    )

    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(aoAutoexplicar).not.toHaveBeenCalled()
  })

  it('explique este erro aparece no erro e envia a resposta escolhida (E3-8)', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockResolvedValue({
      modo: 'OFFLINE',
      mensagens: ['Você ignorou o caso em que n é zero.'],
    })
    render(
      <PainelDeFeedback
        resultado={{ ...BASE, correto: false, respostaCorreta: { id: 'B' }, xpGanho: 0 }}
        opcoes={OPCOES}
        codigoExercicio="N1-M01-001"
        respostaEscolhida={{ id: 'B' }}
        aoContinuar={vi.fn()}
      />,
    )

    await usuario.click(screen.getByRole('button', { name: /Explique este erro/ }))

    expect(await screen.findByText('Você ignorou o caso em que n é zero.')).toBeInTheDocument()
    expect(screen.getByText('Entendendo o engano')).toBeInTheDocument()
    expect(screen.getByText('Curado')).toBeInTheDocument()

    const chamada = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/explicar-erro'),
    )
    expect(chamada).toBeDefined()
    const [, opcoesDaRequisicao] = chamada as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({
      codigoExercicio: 'N1-M01-001',
      respostaEnviada: 'B',
    })
  })

  it('CODIGO envia o código-fonte como respostaEnviada (E3-8)', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockResolvedValue({ modo: 'IA', mensagens: ['Pense no caso de entrada zero.'] })
    render(
      <PainelDeFeedback
        resultado={{ ...BASE, correto: false, xpGanho: 0 }}
        opcoes={[]}
        codigoExercicio="N1-M01-COD1"
        codigoFonte="public class Main { }"
        aoContinuar={vi.fn()}
      />,
    )

    await usuario.click(screen.getByRole('button', { name: /Explique este erro/ }))

    await screen.findByText('Pense no caso de entrada zero.')
    const chamada = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/explicar-erro'),
    )
    const [, opcoesDaRequisicao] = chamada as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({
      codigoExercicio: 'N1-M01-COD1',
      respostaEnviada: 'public class Main { }',
    })
    expect(screen.getByText('IA')).toBeInTheDocument()
  })

  it('no acerto — ou sem código do exercício — o botão não aparece (E3-8)', () => {
    const { unmount } = render(
      <PainelDeFeedback
        resultado={BASE}
        opcoes={OPCOES}
        codigoExercicio="N1-M01-001"
        aoContinuar={vi.fn()}
      />,
    )
    expect(
      screen.queryByRole('button', { name: /Explique este erro/ }),
    ).not.toBeInTheDocument()
    unmount()

    render(
      <PainelDeFeedback
        resultado={{ ...BASE, correto: false, xpGanho: 0 }}
        opcoes={OPCOES}
        aoContinuar={vi.fn()}
      />,
    )
    expect(
      screen.queryByRole('button', { name: /Explique este erro/ }),
    ).not.toBeInTheDocument()
  })

  it('falha do tutor (ex.: 409/429) mostra o alerta sem travar o painel (E3-8)', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockRejectedValue(
      new Error('Responda o exercicio primeiro: a explicacao do engano faz parte do gabarito.'),
    )
    render(
      <PainelDeFeedback
        resultado={{ ...BASE, correto: false, xpGanho: 0 }}
        opcoes={OPCOES}
        codigoExercicio="N1-M01-001"
        aoContinuar={vi.fn()}
      />,
    )

    await usuario.click(screen.getByRole('button', { name: /Explique este erro/ }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Responda o exercicio primeiro')
    // Continuar continua disponível.
    expect(screen.getByRole('button', { name: 'Continuar' })).toBeEnabled()
  })
})
