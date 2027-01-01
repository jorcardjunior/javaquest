import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type {
  CadernoItem,
  ExecucaoResultado,
  ExercicioDto,
  RevisaoHoje,
  Resultado,
} from '../api/tipos'
import { ChatTutorProvider } from '../layout/ChatTutorProvider'
import RevisaoPage from './RevisaoPage'

const { navigateMock, buscarMock, enviarMock } = vi.hoisted(() => ({
  navigateMock: vi.fn(),
  buscarMock: vi.fn(),
  enviarMock: vi.fn(),
}))

// O mock mantém os hooks da página trocados, mas preserva o resto do módulo
// (o Jorcard-AI usa <Link> — adaptação do contrato, R14, DECISOES 2027-01-01).
vi.mock('react-router-dom', async () => {
  const real = await vi.importActual<typeof import('react-router-dom')>('react-router-dom')
  return {
    ...real,
    useNavigate: () => navigateMock,
  }
})

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
  enviar: enviarMock,
}))

// Stub do DesafioDeCodigo: testes de página não carregam o Monaco; o stub
// expõe textarea + botão Executar + resumo da execução para asserções.
vi.mock('../componentes/exercicio/DesafioDeCodigo', async () => {
  const { createElement } = await import('react')
  type PropsFalso = {
    codigoFonte?: string
    aoMudarCodigo?: (codigo: string) => void
    executando?: boolean
    execucao?: { resultados: { passou: boolean }[] } | null
    aoExecutar?: () => void
  }
  return {
    default: (props: PropsFalso) =>
      createElement(
        'div',
        null,
        createElement('textarea', {
          'aria-label': 'Editor de código',
          value: props.codigoFonte ?? '',
          onChange: (evento: { target: { value: string } }) =>
            props.aoMudarCodigo?.(evento.target.value),
        }),
        createElement(
          'button',
          {
            type: 'button',
            disabled: props.executando === true,
            onClick: () => props.aoExecutar?.(),
          },
          'Executar',
        ),
        props.execucao
          ? createElement(
              'p',
              { 'data-testid': 'resultado-execucao' },
              `${props.execucao.resultados.filter((caso) => caso.passou).length} de ${
                props.execucao.resultados.length
              } casos passaram`,
            )
          : null,
      ),
  }
})

const EXERCICIO_1: ExercicioDto = {
  codigo: 'N1-M01-001',
  tipo: 'MULTIPLA_ESCOLHA',
  dificuldade: 1,
  boss: false,
  enunciado: 'O que é uma variável?',
  opcoes: [
    { id: 'A', texto: 'Um valor guardado na memória' },
    { id: 'B', texto: 'Uma palavra-chave da linguagem' },
  ],
  dicasDisponiveis: 2,
}

const EXERCICIO_2: ExercicioDto = {
  codigo: 'N1-M01-002',
  tipo: 'VERDADEIRO_FALSO',
  dificuldade: 1,
  boss: false,
  enunciado: 'int aceita decimal.',
  opcoes: [
    { id: 'V', texto: 'Verdadeiro' },
    { id: 'F', texto: 'Falso' },
  ],
  dicasDisponiveis: 2,
}

const EXERCICIO_CODIGO: ExercicioDto = {
  codigo: 'N1-M01-COD1',
  tipo: 'CODIGO',
  dificuldade: 2,
  boss: false,
  enunciado: 'Leia um inteiro e imprima o dobro.',
  dicasDisponiveis: 2,
  esqueleto: 'public class Main {\n    public static void main(String[] args) {\n    }\n}',
  casosVisiveis: [{ entrada: '7', saidaEsperada: '14' }],
}

const EXECUCAO_OK: ExecucaoResultado = {
  compilou: true,
  resultados: [
    { numero: 1, passou: true, entrada: '7', saidaEsperada: '14', saidaUsuario: '14' },
  ],
}

const RESULTADO_CODIGO: Resultado = {
  correto: true,
  explicacao: 'O dobro saiu na ponta do lápis: leu, multiplicou e imprimiu.',
  xpGanho: 25,
  xpTotal: 200,
  nivelJogador: 1,
  subiuDeNivel: false,
  streakAtual: 4,
  conquistasNovas: [],
  moduloConcluido: false,
  bossLiberado: false,
  entrouNaRevisao: false,
  resultadosPorCaso: [
    { numero: 1, passou: true, entrada: '7', saidaEsperada: '14', saidaUsuario: '14' },
    { numero: 2, passou: true },
  ],
  codigoReferencia: 'public class Main {\n    // solucao de referencia\n}',
}

const RESULTADO: Resultado = {
  correto: true,
  explicacao: 'Isso mesmo.',
  xpGanho: 25,
  xpTotal: 200,
  nivelJogador: 1,
  subiuDeNivel: false,
  streakAtual: 4,
  conquistasNovas: [
    { codigo: 'PERSISTENTE', titulo: 'Persistente', descricao: 'Errou e continuou', icone: 'trophy' },
  ],
  moduloConcluido: false,
  bossLiberado: false,
  entrouNaRevisao: false,
}

const RESULTADO_SUBIU: Resultado = {
  ...RESULTADO,
  subiuDeNivel: true,
}

const RESULTADO_ERRADO: Resultado = {
  correto: false,
  respostaCorreta: { id: 'A' },
  explicacao: 'Variável é um valor guardado na memória.',
  xpGanho: 0,
  xpTotal: 200,
  nivelJogador: 1,
  subiuDeNivel: false,
  streakAtual: 0,
  conquistasNovas: [],
  moduloConcluido: false,
  bossLiberado: false,
  entrouNaRevisao: true,
}

const CADERNO: CadernoItem[] = [
  {
    exercicioCodigo: 'N1-M01-001',
    moduloCodigo: 'N1-M01',
    enunciado: 'O que é uma variável?',
    conceitos: ['variáveis', 'tipos'],
    caixa: 2,
    proximaRevisao: '2026-12-21',
  },
  {
    exercicioCodigo: 'N1-M02-003',
    moduloCodigo: 'N1-M02',
    enunciado: 'Qual é o resultado da expressão?',
    conceitos: ['operadores'],
    caixa: 1,
    proximaRevisao: '2026-12-20',
  },
]

function configurarBuscas(hoje: RevisaoHoje, caderno: CadernoItem[]) {
  buscarMock.mockImplementation((caminho: string) => {
    if (caminho === '/api/revisao/hoje') return Promise.resolve(hoje)
    if (caminho === '/api/revisao/caderno') return Promise.resolve(caderno)
    if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO)
    if (caminho.includes('/dicas/'))
      return Promise.resolve({ numero: 1, texto: 'Leia o enunciado com calma.' })
    return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
  })
}

function montar() {
  const cliente = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    // MemoryRouter: o painel do Jorcard-AI usa <Link> (precisa de contexto de
    // rota); useNavigate continua trocado pelo mock (DECISOES 2027-01-01).
    <MemoryRouter>
      <QueryClientProvider client={cliente}>
        <ChatTutorProvider>
          <RevisaoPage />
        </ChatTutorProvider>
      </QueryClientProvider>
    </MemoryRouter>,
  )
}

// E3-2: a confiança precisa ser declarada antes do "Verificar" (portão do
// botão); fluxos só de teclado usam a tecla 's' ("Sei").
async function declararConfianca(usuario: ReturnType<typeof userEvent.setup>) {
  await usuario.click(screen.getByRole('button', { name: 'Sei' }))
}

beforeEach(() => {
  vi.spyOn(Math, 'random').mockReturnValue(0.999999)
  buscarMock.mockReset()
  navigateMock.mockReset()
  enviarMock.mockReset()
  enviarMock.mockResolvedValue(undefined)
})

afterEach(() => {
  vi.restoreAllMocks()
  vi.clearAllMocks()
})

describe('RevisaoPage', () => {
  it('mostra a revisão de hoje, o caderno e filtra por módulo', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 2, itens: [EXERCICIO_1, EXERCICIO_2] }, CADERNO)
    montar()

    expect(await screen.findByRole('heading', { level: 1, name: 'Revisão de hoje' })).toBeInTheDocument()
    const secaoRevisao = screen.getByRole('region', { name: 'Revisão de hoje' })
    expect(await screen.findByRole('button', { name: 'Revisar agora' })).toBeInTheDocument()
    expect(within(secaoRevisao).getByText('2')).toBeInTheDocument()
    expect(within(secaoRevisao).getByText(/itens vencidos esperando você\./)).toBeInTheDocument()

    expect(await screen.findByText('O que é uma variável?')).toBeInTheDocument()
    expect(screen.getByText('Qual é o resultado da expressão?')).toBeInTheDocument()
    expect(screen.getByText('Caixa 2')).toBeInTheDocument()
    expect(screen.getByText('Revisa em 21/12/2026')).toBeInTheDocument()
    expect(within(screen.getByRole('list')).getByText('variáveis')).toBeInTheDocument()

    await usuario.selectOptions(screen.getByLabelText('Módulo'), 'N1-M02')
    expect(screen.queryByText('O que é uma variável?')).not.toBeInTheDocument()
    expect(screen.getByText('Qual é o resultado da expressão?')).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Limpar filtros' }))
    expect(screen.getByText('O que é uma variável?')).toBeInTheDocument()

    await usuario.click(screen.getByText('Qual é o resultado da expressão?'))
    expect(navigateMock).toHaveBeenCalledWith('/modulos/N1-M02')
  })

  it('mostra o estado vazio quando não há nada para revisar', async () => {
    configurarBuscas({ total: 0, itens: [] }, [])
    montar()

    expect(
      await screen.findByText('Nada para revisar hoje. Volte amanhã!'),
    ).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Revisar agora' })).not.toBeInTheDocument()
    expect(await screen.findByText('Nenhum item em revisão ainda.')).toBeInTheDocument()
  })

  it('monta o Jorcard-AI com o codigo do exercicio em revisao', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 1, itens: [EXERCICIO_1] }, CADERNO)
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    expect(await screen.findByText('Revisão · 1 item')).toBeInTheDocument()

    // Jorcard-AI (pedido do Jorge, 2027-01-01): o botão existe na revisão e o
    // pedido leva o código do exercício em revisão (a IA vê enunciado + lição).
    await usuario.click(screen.getByRole('button', { name: /Jorcard-AI/ }))
    buscarMock.mockResolvedValueOnce({ modo: 'IA', mensagens: ['Vejo sim.'] })
    await usuario.type(screen.getByLabelText(/pergunta para o jorcard-ai/i), 'vc ve este desafio?')
    await usuario.click(screen.getByRole('button', { name: 'Perguntar' }))

    expect(await screen.findByText('Vejo sim.')).toBeInTheDocument()
    const chamadaDoChat = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/api/tutor/perguntar'),
    )
    expect(chamadaDoChat).toBeDefined()
    const corpo = JSON.parse(String((chamadaDoChat as [string, RequestInit])[1].body))
    expect(corpo.codigoExercicio).toBe(EXERCICIO_1.codigo)
  })

  it('joga a sessão de revisão inteira até o resumo', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 2, itens: [EXERCICIO_1, EXERCICIO_2] }, CADERNO)
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))

    expect(await screen.findByText('Revisão · 2 itens')).toBeInTheDocument()
    expect(
      screen.getByRole('heading', { level: 1, name: 'O que é uma variável?' }),
    ).toBeInTheDocument()

    await usuario.keyboard('1')
    // E3-2: sem confiança, o "Verificar" continua desabilitado (teclado: S = "Sei").
    expect(screen.getByRole('button', { name: 'Verificar' })).toBeDisabled()
    await usuario.keyboard('s')
    expect(screen.getByRole('button', { name: 'Verificar' })).toBeEnabled()
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()
    expect(screen.getByText('Conquista: Persistente')).toBeInTheDocument()

    const chamadaDeResposta = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/respostas'),
    )
    expect(chamadaDeResposta).toBeDefined()
    const [, opcoesDaRequisicao] = chamadaDeResposta as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({
      resposta: { id: 'A' },
      dicasUsadas: 0,
      tempoMs: expect.any(Number),
      confianca: 3,
    })

    await usuario.keyboard('{Enter}')
    expect(
      await screen.findByRole('heading', { level: 1, name: 'int aceita decimal.' }),
    ).toBeInTheDocument()

    await usuario.keyboard('v')
    await usuario.keyboard('s') // E3-2: confiança antes do "Verificar".
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()
    await usuario.keyboard('{Enter}')

    expect(await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' })).toBeInTheDocument()
    expect(screen.getByText('2 de 2 acertos')).toBeInTheDocument()
    expect(screen.getByText('+50 XP')).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Próxima sessão' }))
    expect(await screen.findByRole('heading', { level: 1, name: 'Revisão de hoje' })).toBeInTheDocument()
  })

  it('no erro, o Continuar envia a autoexplicacao escolhida (E3-3)', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho === '/api/revisao/hoje')
        return Promise.resolve({ total: 1, itens: [EXERCICIO_1] })
      if (caminho === '/api/revisao/caderno') return Promise.resolve(CADERNO)
      if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO_ERRADO)
      return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
    })
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    await screen.findByRole('heading', { level: 1, name: 'O que é uma variável?' })

    // Opção errada (B): depois do Verificar, o painel pergunta o raciocínio.
    // Tecla 's' (e não o clique no botão): o clique deixaria o foco em um
    // botão e o Enter seguintes seria clique nele, não o verificar.
    await usuario.keyboard('2')
    await usuario.keyboard('s')
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()
    expect(screen.getByText('Qual raciocínio explica seu engano?')).toBeInTheDocument()
    expect(
      screen.getByRole('radio', {
        name: /Caí na opção «Uma palavra-chave da linguagem»/,
      }),
    ).toBeInTheDocument()

    await usuario.click(screen.getByRole('radio', { name: /Li com pressa/ }))
    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    const chamadaDeAutoexplicacao = enviarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/autoexplicacao'),
    )
    expect(chamadaDeAutoexplicacao).toBeDefined()
    expect(String(chamadaDeAutoexplicacao?.[0])).toBe(
      '/api/exercicios/N1-M01-001/autoexplicacao',
    )
    const [, opcoesDaRequisicao] = chamadaDeAutoexplicacao as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({ opcao: 'LEI_COM_PRESSA' })

    // Com 1 item, o Continuar encerra a revisão: a reflexão não bloqueou nada.
    expect(
      await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).toBeInTheDocument()
  })

  it('sai da sessão pelo botão X com confirmação e volta para o hub', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 1, itens: [EXERCICIO_1] }, CADERNO)
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    expect(await screen.findByText('Revisão · 1 item')).toBeInTheDocument()

    // A saída passou a pedir confirmação (auditoria 2026-12-27 §3.3):
    // "Continuar aqui" mantém a sessão; "Sair" volta para o hub.
    await usuario.click(screen.getByRole('button', { name: 'Sair da revisão' }))
    expect(screen.getByRole('alertdialog')).toBeInTheDocument()
    await usuario.click(screen.getByRole('button', { name: /continuar aqui/i }))
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
    expect(screen.getByText('Revisão · 1 item')).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Sair da revisão' }))
    await usuario.click(screen.getByRole('button', { name: 'Sair' }))
    expect(await screen.findByRole('heading', { level: 1, name: 'Revisão de hoje' })).toBeInTheDocument()
  })

  it('falha de rede ao verificar mostra o alerta e deixa tentar de novo', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 1, itens: [EXERCICIO_1] }, CADERNO)
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    await screen.findByRole('heading', { level: 1, name: 'O que é uma variável?' })

    await usuario.keyboard('1')
    await usuario.keyboard('s') // E3-2: confiança antes do "Verificar".
    buscarMock.mockImplementationOnce(() =>
      Promise.reject(new Error('Não consegui falar com o servidor.')),
    )
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Não consegui falar com o servidor.',
    )

    // Resposta e confiança continuam: a segunda tentativa funciona.
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()
  })

  it('celebra a subida de nível e encerra a revisão no resumo', async () => {
    const usuario = userEvent.setup()
    configurarBuscas({ total: 1, itens: [EXERCICIO_1] }, CADERNO)
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho === '/api/revisao/hoje')
        return Promise.resolve({ total: 1, itens: [EXERCICIO_1] })
      if (caminho === '/api/revisao/caderno') return Promise.resolve(CADERNO)
      if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO_SUBIU)
      if (caminho.includes('/dicas/'))
        return Promise.resolve({ numero: 1, texto: 'Leia o enunciado com calma.' })
      return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
    })
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    await screen.findByRole('heading', { level: 1, name: 'O que é uma variável?' })
    await usuario.keyboard('1')
    await usuario.keyboard('s') // E3-2: confiança antes do "Verificar".
    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()

    await usuario.keyboard('{Enter}')
    const dialogo = await screen.findByRole('dialog', { name: 'Subiu de nível!' })
    expect(dialogo).toBeInTheDocument()
    expect(within(dialogo).getByText('+25 XP')).toBeInTheDocument()

    await usuario.click(within(dialogo).getByRole('button', { name: 'Continuar' }))
    expect(
      await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).toBeInTheDocument()
    expect(screen.getByText('1/1')).toBeInTheDocument()
  })

  it('joga um item CODIGO da revisao: executar e verificar com o codigo', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho === '/api/revisao/hoje')
        return Promise.resolve({ total: 1, itens: [EXERCICIO_CODIGO] })
      if (caminho === '/api/revisao/caderno') return Promise.resolve([])
      if (caminho.includes('/execucoes')) return Promise.resolve(EXECUCAO_OK)
      if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO_CODIGO)
      return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
    })
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    const editor = await screen.findByLabelText('Editor de código')
    expect(editor).toHaveValue(EXERCICIO_CODIGO.esqueleto)

    await usuario.click(screen.getByRole('button', { name: 'Executar' }))
    expect(await screen.findByTestId('resultado-execucao')).toHaveTextContent('1 de 1')

    // E3-2: declarar a confiança primeiro isola a condição "sem código".
    await declararConfianca(usuario)
    // Sem código, Verificar fica desabilitado; digitar descarta a execução anterior.
    await usuario.clear(editor)
    expect(screen.getByRole('button', { name: 'Verificar' })).toBeDisabled()
    await usuario.type(editor, 'int n = le.nextInt(); System.out.println(n * 2);')
    expect(screen.queryByTestId('resultado-execucao')).not.toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    expect(await screen.findByRole('status')).toBeInTheDocument()
    const chamadaDeResposta = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/respostas'),
    )
    expect(chamadaDeResposta).toBeDefined()
    const [, opcoesDaRequisicao] = chamadaDeResposta as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({
      codigoFonte: 'int n = le.nextInt(); System.out.println(n * 2);',
      dicasUsadas: 0,
      tempoMs: expect.any(Number),
      confianca: 3,
    })
    expect(screen.getByText('Resultado dos casos')).toBeInTheDocument()
  })

  it('digitar no editor da revisao nao dispara os atalhos', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho === '/api/revisao/hoje')
        return Promise.resolve({ total: 1, itens: [EXERCICIO_CODIGO] })
      if (caminho === '/api/revisao/caderno') return Promise.resolve([])
      return Promise.reject(new Error(`rota desconhecida: ${caminho}`))
    })
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Revisar agora' }))
    const editor = await screen.findByLabelText('Editor de código')

    await usuario.click(editor)
    await usuario.keyboard('x')
    // Fora do editor, 'x' abriria a confirmação de saída; dentro, é só texto.
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
  })
})
