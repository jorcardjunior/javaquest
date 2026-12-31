import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { ExercicioDto } from '../../api/tipos'
import type { PropsDoTipo } from './comum'
import DesafioDeCodigo from './DesafioDeCodigo'

type PropsEditorFake = {
  valor: string
  aoMudar: (codigo: string) => void
  somenteLeitura: boolean
}

const { editorProps } = vi.hoisted(() => ({
  editorProps: { atual: null as PropsEditorFake | null },
}))

vi.mock('./EditorDeCodigo', () => ({
  default: (props: PropsEditorFake) => {
    editorProps.atual = props
    return <div data-testid="editor-falso" />
  },
}))

const EXERCICIO: ExercicioDto = {
  codigo: 'N1-M01-COD9',
  tipo: 'CODIGO',
  dificuldade: 2,
  boss: false,
  enunciado: 'Leia um inteiro e imprima o dobro.',
  dicasDisponiveis: 2,
  esqueleto:
    'import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n    }\n}',
  casosVisiveis: [
    { entrada: '7', saidaEsperada: '14' },
    { entrada: '21', saidaEsperada: '42' },
  ],
}

function renderizar(sobreposicoes: Partial<PropsDoTipo> = {}) {
  const props: PropsDoTipo = {
    exercicio: EXERCICIO,
    opcoes: [],
    resposta: null,
    travado: false,
    aoEscolher: vi.fn(),
    codigoFonte: 'int n = le.nextInt();',
    aoMudarCodigo: vi.fn(),
    aoExecutar: vi.fn(),
    ...sobreposicoes,
  }
  const tela = render(<DesafioDeCodigo {...props} />)
  return { ...tela, props }
}

describe('DesafioDeCodigo', () => {
  it('leva o esqueleto ao editor e pede a previsão antes do Executar (POE)', () => {
    renderizar()

    expect(editorProps.atual?.valor).toBe(EXERCICIO.esqueleto)
    expect(screen.getByText('Casos de teste')).toBeInTheDocument()
    expect(screen.getByText('Caso 1:')).toBeInTheDocument()
    expect(screen.getByText('Caso 2:')).toBeInTheDocument()
    expect(screen.getByText('7')).toBeInTheDocument()
    expect(screen.getByText('21')).toBeInTheDocument()
    // E3-2: a saída esperada fica escondida até o Executar — o usuário
    // prevê antes de ver (a exposição só diminui, espírito do R9).
    expect(screen.queryByText('14')).not.toBeInTheDocument()
    expect(screen.queryByText('42')).not.toBeInTheDocument()
    expect(screen.getByLabelText('Sua previsão da saída do caso 1')).toBeInTheDocument()
    expect(screen.getByLabelText('Sua previsão da saída do caso 2')).toBeInTheDocument()
    expect(screen.getByText(/Preveja o que o seu código imprime/)).toBeInTheDocument()
    expect(screen.getByText(/não conta como resposta/)).toBeInTheDocument()
  })

  it('depois do Executar compara a previsão com a sua saída', async () => {
    const usuario = userEvent.setup()
    const { rerender, props } = renderizar()

    await usuario.type(screen.getByLabelText('Sua previsão da saída do caso 1'), '14')
    await usuario.type(screen.getByLabelText('Sua previsão da saída do caso 2'), '99')

    rerender(
      <DesafioDeCodigo
        {...props}
        execucao={{
          compilou: true,
          resultados: [
            {
              numero: 1,
              passou: true,
              entrada: '7',
              saidaEsperada: '14',
              saidaUsuario: '14\n',
            },
            {
              numero: 2,
              passou: false,
              entrada: '21',
              saidaEsperada: '42',
              saidaUsuario: '63\n',
            },
          ],
        }}
      />,
    )

    // Esperado revelado após executar; comparação previsão × saída por caso.
    expect(screen.getAllByText('esperado:')).toHaveLength(2)
    expect(screen.getByText('Sua previsão bateu com a sua saída.')).toBeInTheDocument()
    expect(
      screen.getByText('Sua previsão não bateu — compare com a sua saída acima.'),
    ).toBeInTheDocument()
    // O modo previsão terminou: os campos de previsão saíram de cena.
    expect(
      screen.queryByLabelText('Sua previsão da saída do caso 1'),
    ).not.toBeInTheDocument()
  })

  it('mudar o código descarta as previsões (o ciclo recomeça)', async () => {
    const usuario = userEvent.setup()
    const { rerender, props } = renderizar()

    await usuario.type(screen.getByLabelText('Sua previsão da saída do caso 1'), '14')
    expect(screen.getByLabelText('Sua previsão da saída do caso 1')).toHaveValue('14')

    rerender(<DesafioDeCodigo {...props} codigoFonte="System.out.println(n * 2);" />)

    expect(screen.getByLabelText('Sua previsão da saída do caso 1')).toHaveValue('')
  })

  it('propaga a digitação do editor para o pai', () => {
    const { props } = renderizar()

    editorProps.atual?.aoMudar('System.out.println(n * 2);')

    expect(props.aoMudarCodigo).toHaveBeenCalledWith('System.out.println(n * 2);')
  })

  it('o botão Executar chama o pai quando há código', async () => {
    const usuario = userEvent.setup()
    const { props } = renderizar()

    await usuario.click(screen.getByRole('button', { name: /Executar/ }))

    expect(props.aoExecutar).toHaveBeenCalledTimes(1)
  })

  it('Executar fica desabilitado sem código', () => {
    renderizar({ codigoFonte: '   ' })
    expect(screen.getByRole('button', { name: /Executar/ })).toBeDisabled()
  })

  it('Executar fica desabilitado quando travado', () => {
    renderizar({ travado: true })
    expect(screen.getByRole('button', { name: /Executar/ })).toBeDisabled()
  })

  it('Executar fica ocupado enquanto a execução roda', () => {
    renderizar({ executando: true })
    const botao = screen.getByRole('button', { name: /Executar/ })
    expect(botao).toBeDisabled()
    expect(botao).toHaveAttribute('aria-busy', 'true')
  })

  it('erro de compilação aparece em destaque', () => {
    renderizar({
      execucao: {
        compilou: false,
        erroCompilacao: 'Main.java:3: error: illegal start of expression',
        resultados: [
          { numero: 1, passou: false },
          { numero: 2, passou: false },
        ],
      },
    })

    const alerta = screen.getByRole('alert')
    expect(alerta).toHaveTextContent('Não compilou')
    expect(alerta).toHaveTextContent('Main.java:3: error: illegal start of expression')
  })

  it('painel mostra os casos visíveis a fundo e o oculto só no mínimo', () => {
    renderizar({
      execucao: {
        compilou: true,
        resultados: [
          {
            numero: 1,
            passou: true,
            entrada: '7',
            saidaEsperada: '14',
            saidaUsuario: '14\n',
            tempoMs: 82,
            memoriaKb: 38688,
          },
          {
            numero: 2,
            passou: false,
            entrada: '21',
            saidaEsperada: '42',
            saidaUsuario: '63\n',
            mensagem: 'A saida do seu programa e diferente do esperado.',
            tempoMs: 90,
            memoriaKb: 38500,
          },
          { numero: 3, passou: true },
        ],
      },
    })

    expect(screen.getByRole('status')).toHaveTextContent('2 de 3 casos passaram')
    expect(screen.getByText('Caso 3')).toBeInTheDocument()
    expect(screen.getByText('A saida do seu programa e diferente do esperado.')).toBeInTheDocument()
    expect(screen.getByText('82 ms · 37.8 MB')).toBeInTheDocument()
    // Só os 2 casos visíveis ganham detalhe; o oculto (caso 3) não desenha nada além do mínimo.
    expect(screen.getAllByText('sua saída:')).toHaveLength(2)
    expect(screen.getAllByText('entrada:')).toHaveLength(2)
  })

  it('travado deixa o editor somente leitura', () => {
    renderizar({ travado: true })
    expect(editorProps.atual?.somenteLeitura).toBe(true)
  })

  it('sem etapas não há painel de planejamento', () => {
    renderizar()
    expect(screen.queryByText('Planeje o algoritmo')).not.toBeInTheDocument()
  })

  it('com etapas o plano aparece antes do editor (decompor antes de codar)', () => {
    renderizar({
      exercicio: {
        ...EXERCICIO,
        etapas: ['ler as notas', 'somar', 'imprimir a média'],
      },
    })

    expect(screen.getByText('Planeje o algoritmo')).toBeInTheDocument()
    expect(screen.getByText('somar')).toBeInTheDocument()
    // O resto do fluxo CODIGO continua no lugar.
    expect(screen.getByText('Casos de teste')).toBeInTheDocument()
    const plano = screen.getByText('Planeje o algoritmo')
    const editor = screen.getByTestId('editor-falso')
    expect(
      plano.compareDocumentPosition(editor) & Node.DOCUMENT_POSITION_FOLLOWING,
    ).toBeTruthy()
  })

  it('sem esqueleto o editor abre vazio (fading do E3-4)', () => {
    const semEsqueleto = { ...EXERCICIO }
    delete semEsqueleto.esqueleto
    renderizar({ exercicio: semEsqueleto })

    expect(editorProps.atual?.valor).toBe('')
  })
})
