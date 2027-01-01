import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { ErroDeApi } from '../api/cliente'
import type {
  ExecucaoResultado,
  ExercicioDto,
  ModuloDetalhe,
  Resultado,
} from '../api/tipos'
import { ChatTutorProvider } from '../layout/ChatTutorProvider'
import ExercicioPage from './ExercicioPage'

const { navigateMock, buscarMock, buscarOpcionalMock, enviarMock, parametros } = vi.hoisted(() => ({
  navigateMock: vi.fn(),
  buscarMock: vi.fn(),
  buscarOpcionalMock: vi.fn(),
  enviarMock: vi.fn(),
  parametros: { valor: new URLSearchParams() },
}))

// O mock mantém os hooks da página trocados, mas preserva o resto do módulo
// (o Jorcard-AI usa <Link> — adaptação do contrato, R14, DECISOES 2027-01-01).
vi.mock('react-router-dom', async () => {
  const real = await vi.importActual<typeof import('react-router-dom')>('react-router-dom')
  return {
    ...real,
    useNavigate: () => navigateMock,
    useParams: () => ({ codigo: 'N1-M04' }),
    useSearchParams: () => [parametros.valor, vi.fn()] as const,
  }
})

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
  buscarOpcional: buscarOpcionalMock,
  enviar: enviarMock,
  ErroDeApi: class ErroDeApi extends Error {
    status: number
    tipo: string
    constructor(status: number, titulo: string, detalhe: string, tipo = '') {
      super(detalhe || titulo)
      this.name = 'ErroDeApi'
      this.status = status
      this.tipo = tipo
    }
  },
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

const MODULO: ModuloDetalhe = {
  codigo: 'N1-M04',
  titulo: 'Laços de repetição',
  descricao: 'for e while',
  status: 'DISPONIVEL',
  respondidos: 0,
  totalRegulares: 3,
  percentualAcerto: 0,
  bossLiberado: false,
  bossAprovado: false,
}

const EXERCICIO_1: ExercicioDto = {
  codigo: 'N1-M04-001',
  tipo: 'SAIDA_DO_CODIGO',
  dificuldade: 2,
  boss: false,
  enunciado: 'O que o programa imprime?',
  codigoFonte: 'public class Main {\n    public static void main(String[] args) {\n        int a = 7;\n    }\n}',
  opcoes: [
    { id: 'A', texto: '3.5' },
    { id: 'B', texto: '3' },
    { id: 'C', texto: '4' },
    { id: 'D', texto: '3.0' },
  ],
  dicasDisponiveis: 3,
}

const EXERCICIO_2: ExercicioDto = {
  codigo: 'N1-M04-002',
  tipo: 'LACUNA',
  dificuldade: 3,
  boss: false,
  enunciado: 'Complete a lacuna do código.',
  codigoFonte: 'for (int i = 0; i < ___; i++) {',
  opcoes: [
    { id: 'A', texto: '10' },
    { id: 'B', texto: 'i' },
    { id: 'C', texto: '}' },
    { id: 'D', texto: ';' },
  ],
  dicasDisponiveis: 3,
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
  xpGanho: 30,
  xpTotal: 1270,
  nivelJogador: 3,
  subiuDeNivel: false,
  streakAtual: 7,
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

const RESULTADO_CERTO: Resultado = {
  correto: true,
  explicacao: 'O laço repete 3 vezes.',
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

const RESULTADO_ERRADO: Resultado = {
  correto: false,
  respostaCorreta: { id: 'A' },
  explicacao: 'A condição deveria ir até 10.',
  xpGanho: 0,
  xpTotal: 1240,
  nivelJogador: 3,
  subiuDeNivel: false,
  streakAtual: 7,
  conquistasNovas: [
    { codigo: 'PERSISTENTE', titulo: 'Persistente', descricao: 'Errou e continuou', icone: 'trophy' },
  ],
  moduloConcluido: false,
  bossLiberado: false,
  entrouNaRevisao: true,
}

const MODULO_CHEFE: ModuloDetalhe = {
  codigo: 'N1-M04',
  titulo: 'Laços de repetição',
  descricao: 'for e while',
  status: 'DISPONIVEL',
  respondidos: 10,
  totalRegulares: 10,
  percentualAcerto: 90,
  bossLiberado: true,
  bossAprovado: false,
}

const MODULO_CHEFE_BLOQUEADO: ModuloDetalhe = {
  ...MODULO_CHEFE,
  percentualAcerto: 50,
  bossLiberado: false,
}

const EXERCICIO_CHEFE: ExercicioDto = {
  ...EXERCICIO_1,
  codigo: 'N1-M04-B01',
  boss: true,
}

const RESULTADO_SUBIU: Resultado = {
  ...RESULTADO_CERTO,
  subiuDeNivel: true,
}

function montar() {
  const cliente = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    // MemoryRouter: o ChatTutorProvider usa useLocation (consciência de
    // tela, DECISOES 2027-01-01) — precisa de contexto de rota (R14).
    <MemoryRouter>
      <QueryClientProvider client={cliente}>
        <ChatTutorProvider>
          <ExercicioPage />
        </ChatTutorProvider>
      </QueryClientProvider>
    </MemoryRouter>,
  )
}

function opcaoComTexto(texto: string): HTMLElement {
  const opcao = screen
    .getAllByRole('button')
    .find((botao) => (botao.getAttribute('aria-label') ?? '').endsWith(`) ${texto}`))
  if (!opcao) throw new Error(`opção "${texto}" não encontrada`)
  return opcao
}

// E3-2: a confiança precisa ser declarada antes do "Verificar" (portão do
// botão); fluxos só de teclado usam a tecla 's' ("Sei").
async function declararConfianca(usuario: ReturnType<typeof userEvent.setup>) {
  await usuario.click(screen.getByRole('button', { name: 'Sei' }))
}

beforeEach(() => {
  // embaralhamento determinístico: Fisher–Yates com random ~1 mantém a ordem original
  vi.spyOn(Math, 'random').mockReturnValue(0.999999)
  parametros.valor = new URLSearchParams()
  buscarMock.mockReset()
  buscarOpcionalMock.mockReset()
  enviarMock.mockReset()
  enviarMock.mockResolvedValue(undefined)
  let respostasFeitas = 0
  buscarMock.mockImplementation((caminho: string) => {
    if (caminho.includes('/respostas')) {
      respostasFeitas += 1
      return Promise.resolve(respostasFeitas === 1 ? RESULTADO_CERTO : RESULTADO_ERRADO)
    }
    if (caminho.includes('/dicas/')) {
      return Promise.resolve({ numero: 1, texto: 'Use println para imprimir.' })
    }
    if (caminho.includes('/tutor/travei')) {
      // E3-8: resposta offline do tutor (pergunta socrática).
      return Promise.resolve({
        modo: 'OFFLINE',
        mensagens: ['O que o enunciado pede exatamente?'],
      })
    }
    return Promise.resolve(MODULO)
  })
  buscarOpcionalMock
    .mockResolvedValueOnce(EXERCICIO_1)
    .mockResolvedValueOnce(EXERCICIO_2)
    .mockResolvedValueOnce(null)
})

afterEach(() => {
  vi.restoreAllMocks()
  vi.clearAllMocks()
})

describe('ExercicioPage', () => {
  it('joga uma sessão inteira até o resumo', async () => {
    const usuario = userEvent.setup()
    montar()

    expect(
      await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' }),
    ).toBeInTheDocument()
    expect(screen.getByText('Saída do código')).toBeInTheDocument()

    const verificar = screen.getByRole('button', { name: 'Verificar' })
    expect(verificar).toBeDisabled()

    await usuario.click(opcaoComTexto('3'))
    // E3-2: escolher a resposta não basta — a confiança portoa o "Verificar".
    expect(verificar).toBeDisabled()

    await declararConfianca(usuario)
    expect(verificar).toBeEnabled()

    await usuario.click(verificar)
    expect(await screen.findByRole('status')).toHaveTextContent(
      /Isso aí!|Na mosca!|Boa leitura do código!|Exato\.|Mandou bem!/,
    )

    const chamadaDeResposta = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/respostas'),
    )
    expect(chamadaDeResposta).toBeDefined()
    const [, opcoesDaRequisicao] = chamadaDeResposta as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({
      resposta: { id: 'B' },
      dicasUsadas: 0,
      tempoMs: expect.any(Number),
      confianca: 3,
    })

    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Complete a lacuna do código.' }),
    ).toBeInTheDocument()

    await usuario.click(opcaoComTexto('10'))
    await declararConfianca(usuario)
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    expect(await screen.findByRole('status')).toHaveTextContent('Resposta correta:')
    expect(screen.getByText('Conquista: Persistente')).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).toBeInTheDocument()
    expect(screen.getByText('1/2')).toBeInTheDocument()
    expect(screen.getByText('+25 XP')).toBeInTheDocument()
    expect(screen.getByRole('list', { name: 'Conquistas novas' })).toHaveTextContent(
      'Persistente',
    )
    expect(screen.getByRole('list', { name: 'Exercícios para revisão' })).toHaveTextContent(
      'Complete a lacuna do código.',
    )
  })

  it('no erro, o Continuar envia a autoexplicacao escolhida (E3-3)', async () => {
    const usuario = userEvent.setup()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })

    // Primeira resposta: certa — o bloco de reflexão nem aparece e o
    // "Continuar" não envia nada.
    await usuario.click(opcaoComTexto('3'))
    await declararConfianca(usuario)
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    await screen.findByRole('status')
    expect(screen.queryByText('Qual raciocínio explica seu engano?')).not.toBeInTheDocument()
    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    // Segunda resposta: errada — o painel pergunta o raciocínio; o
    // distrator escolhido gera a primeira opção de reflexão.
    await screen.findByRole('heading', { level: 1, name: 'Complete a lacuna do código.' })
    await usuario.click(opcaoComTexto('i'))
    await declararConfianca(usuario)
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    await screen.findByRole('status')
    expect(screen.getByText('Qual raciocínio explica seu engano?')).toBeInTheDocument()
    expect(screen.getByRole('radio', { name: /Caí na opção «i»/ })).toBeInTheDocument()

    await usuario.click(screen.getByRole('radio', { name: /Li com pressa/ }))
    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    const chamadaDeAutoexplicacao = enviarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/autoexplicacao'),
    )
    expect(chamadaDeAutoexplicacao).toBeDefined()
    expect(String(chamadaDeAutoexplicacao?.[0])).toBe('/api/exercicios/N1-M04-002/autoexplicacao')
    const [, opcoesDaRequisicao] = chamadaDeAutoexplicacao as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({ opcao: 'LEI_COM_PRESSA' })

    // A reflexão não bloqueia nada: a sessão segue para o resumo.
    expect(
      await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).toBeInTheDocument()
  })

  it('responde uma questão só com o teclado (atalhos 1–4, S e Enter)', async () => {
    const usuario = userEvent.setup()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })

    await usuario.keyboard('2')
    // E3-2: sem confiança, o "Verificar" continua desabilitado (botão e Enter).
    expect(screen.getByRole('button', { name: 'Verificar' })).toBeDisabled()

    await usuario.keyboard('s')
    expect(screen.getByRole('button', { name: 'Verificar' })).toBeEnabled()

    await usuario.keyboard('{Enter}')
    expect(await screen.findByRole('status')).toBeInTheDocument()

    await usuario.keyboard('{Enter}')
    expect(
      await screen.findByRole('heading', { level: 1, name: 'Complete a lacuna do código.' }),
    ).toBeInTheDocument()
  })

  it('pede dica pelo botão e mostra a faixa warning', async () => {
    const usuario = userEvent.setup()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })

    await usuario.click(screen.getByRole('button', { name: /Dica/ }))

    expect(await screen.findByText('Dica 1 de 3')).toBeInTheDocument()
    expect(screen.getByText('Use println para imprimir.')).toBeInTheDocument()
    expect(buscarMock).toHaveBeenCalledWith('/api/exercicios/N1-M04-001/dicas/1')
  })

  it('falha ao carregar o exercicio mostra o erro e Tentar de novo recarrega', async () => {
    const usuario = userEvent.setup()
    buscarOpcionalMock.mockReset()
    buscarOpcionalMock
      .mockRejectedValueOnce(
        new ErroDeApi(404, 'Módulo não encontrado', 'O código N1-M04 não existe.'),
      )
      .mockResolvedValueOnce(EXERCICIO_1)
    montar()

    expect(await screen.findByRole('alert')).toHaveTextContent('O código N1-M04 não existe.')

    await usuario.click(screen.getByRole('button', { name: 'Tentar de novo' }))
    expect(
      await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' }),
    ).toBeInTheDocument()
  })

  it('409 ao verificar mostra o alerta e deixa tentar de novo', async () => {
    const usuario = userEvent.setup()
    montar()
    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })
    await usuario.click(opcaoComTexto('3'))
    await declararConfianca(usuario)

    buscarMock.mockImplementationOnce(() =>
      Promise.reject(
        new ErroDeApi(409, 'Conflito', 'Já existe uma resposta para este exercício.'),
      ),
    )
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Já existe uma resposta para este exercício.',
    )

    // Resposta e confiança continuam: a segunda tentativa funciona.
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    expect(await screen.findByRole('status')).toBeInTheDocument()
  })

  it('abre a confirmação de saída com X e sai para a trilha', async () => {
    const usuario = userEvent.setup()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })

    await usuario.keyboard('x')
    expect(screen.getByRole('alertdialog')).toHaveTextContent('Sair da sessão?')
    expect(screen.getByText('O progresso das respostas já feitas fica salvo.')).toBeInTheDocument()

    await usuario.keyboard('{Escape}')
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()
    expect(navigateMock).not.toHaveBeenCalled()

    await usuario.keyboard('x')
    await usuario.click(screen.getByRole('button', { name: 'Sair' }))
    expect(navigateMock).toHaveBeenCalledWith('/')
  })

  function prepararChefe(modulo: ModuloDetalhe, acertos: number[], exercicios = 5) {
    parametros.valor = new URLSearchParams('fase=BOSS')
    buscarOpcionalMock.mockReset()
    for (let rodada = 0; rodada < exercicios; rodada++) {
      buscarOpcionalMock.mockResolvedValueOnce(EXERCICIO_CHEFE)
    }
    buscarOpcionalMock.mockResolvedValueOnce(null)
    buscarOpcionalMock.mockResolvedValueOnce(null)
    let respostasFeitas = 0
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho.includes('/respostas')) {
        respostasFeitas += 1
        return Promise.resolve(acertos.includes(respostasFeitas) ? RESULTADO_CERTO : RESULTADO_ERRADO)
      }
      if (caminho.includes('/dicas/')) {
        return Promise.resolve({ numero: 1, texto: 'Dica não deveria ser pedida no chefe.' })
      }
      return Promise.resolve(modulo)
    })
  }

  async function jogarRodadasDeChefe(
    usuario: ReturnType<typeof userEvent.setup>,
    vidasEsperadas?: string,
  ) {
    for (let rodada = 0; rodada < 5; rodada++) {
      expect(
        await screen.findByRole('heading', { level: 1, name: EXERCICIO_CHEFE.enunciado }),
      ).toBeInTheDocument()
      if (rodada === 0) {
        expect(screen.queryByRole('button', { name: /Dica/ })).not.toBeInTheDocument()
      }
      await usuario.keyboard('1')
      await usuario.keyboard('s') // E3-2: confiança antes do "Verificar".
      await usuario.keyboard('{Enter}')
      expect(await screen.findByRole('status')).toBeInTheDocument()
      if (rodada === 2 && vidasEsperadas) {
        expect(screen.getByLabelText(vidasEsperadas)).toBeInTheDocument()
      }
      await usuario.keyboard('{Enter}')
    }
  }

  it('enfrenta o chefe do módulo e vence com 5 de 5', async () => {
    const usuario = userEvent.setup()
    prepararChefe(MODULO_CHEFE, [1, 2, 3, 4, 5])
    montar()

    expect(await screen.findByRole('heading', { name: 'Chefe do módulo' })).toBeInTheDocument()
    expect(
      screen.getByText('5 questões seguidas. Sem dicas. 4 acertos para vencer.'),
    ).toBeInTheDocument()
    expect(screen.getByLabelText('Vidas: 5 de 5')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /Dica/ })).not.toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Enfrentar o chefe' }))
    await jogarRodadasDeChefe(usuario)

    expect(await screen.findByRole('heading', { level: 1, name: 'Chefe vencido!' })).toBeInTheDocument()
    expect(screen.getByText('+125 XP')).toBeInTheDocument()
    expect(screen.getByText(/5\/5 acertos/)).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Voltar à trilha' }))
    expect(navigateMock).toHaveBeenCalledWith('/')
  })

  it('na entrada do chefe ha saida honrosa: voltar à trilha', async () => {
    // Jorge (2027-01-01): quem não se sente seguro de enfrentar o chefe
    // precisa poder voltar (revisar erros ou escolher outra coisa) — o
    // cartão de entrada ganha o botão secundário "Voltar à trilha" (mesma
    // linguagem do chefe bloqueado).
    const usuario = userEvent.setup()
    prepararChefe(MODULO_CHEFE, [1, 2, 3, 4, 5])
    montar()

    expect(await screen.findByRole('heading', { name: 'Chefe do módulo' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Enfrentar o chefe' })).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Voltar à trilha' }))
    expect(navigateMock).toHaveBeenCalledWith('/')
  })

  it('reprova no chefe com 3 de 5 e mostra a mensagem de nova tentativa', async () => {
    const usuario = userEvent.setup()
    prepararChefe(MODULO_CHEFE, [1, 2, 4])
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Enfrentar o chefe' }))
    await jogarRodadasDeChefe(usuario, 'Vidas: 4 de 5')

    expect(
      await screen.findByRole('heading', { level: 1, name: 'O chefe resistiu desta vez' }),
    ).toBeInTheDocument()
    expect(screen.getByText('3/5 acertos — faltou pouco.')).toBeInTheDocument()
    expect(
      screen.getByText(
        'Você pode tentar de novo no dia seguinte ou depois de rever 5 itens do Caderno de erros.',
      ),
    ).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Tentar de novo' }))
    expect(
      await screen.findByRole('heading', { level: 1, name: 'O chefe resistiu desta vez' }),
    ).toBeInTheDocument()
    expect(screen.getByText('0/5 acertos — faltou pouco.')).toBeInTheDocument()
  })

  it('bloqueia o chefe quando o desempenho ainda não libera', async () => {
    const usuario = userEvent.setup()
    prepararChefe(MODULO_CHEFE_BLOQUEADO, [], 0)
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Enfrentar o chefe' }))

    expect(
      await screen.findByText('Acerte 80% dos exercícios deste módulo para liberar o chefe.'),
    ).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Voltar à trilha' })).toBeInTheDocument()
  })

  it('celebra a subida de nível e continua a sessão', async () => {
    const usuario = userEvent.setup()
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO_SUBIU)
      if (caminho.includes('/dicas/')) {
        return Promise.resolve({ numero: 1, texto: 'Use println para imprimir.' })
      }
      return Promise.resolve(MODULO)
    })
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })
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
      await screen.findByRole('heading', { level: 1, name: 'Complete a lacuna do código.' }),
    ).toBeInTheDocument()
  })

  it('revisitando o módulo com as questões regulares esgotadas mostra o cartão do chefe', async () => {
    const usuario = userEvent.setup()
    buscarOpcionalMock.mockReset()
    buscarOpcionalMock.mockResolvedValue(null)
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO_CERTO)
      return Promise.resolve(MODULO_CHEFE)
    })
    montar()

    expect(await screen.findByRole('heading', { name: 'Chefe do módulo' })).toBeInTheDocument()
    expect(
      screen.queryByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).not.toBeInTheDocument()
    expect(
      screen.getByText('5 questões seguidas. Sem dicas. 4 acertos para vencer.'),
    ).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Enfrentar o chefe' }))
    expect(navigateMock).toHaveBeenCalledWith('/modulos/N1-M04?fase=BOSS')
  })

  it('termina a sessão com o chefe pendente e mostra o banner para enfrentá-lo', async () => {
    const usuario = userEvent.setup()
    buscarOpcionalMock.mockReset()
    let buscas = 0
    buscarOpcionalMock.mockImplementation(() => {
      buscas += 1
      return Promise.resolve(buscas === 1 ? EXERCICIO_1 : null)
    })
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO_CERTO)
      return Promise.resolve(MODULO_CHEFE)
    })
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })
    await usuario.click(opcaoComTexto('3'))
    await declararConfianca(usuario)
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    await screen.findByRole('status')
    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).toBeInTheDocument()
    expect(screen.getByRole('heading', { name: 'Chefe do módulo liberado' })).toBeInTheDocument()
    expect(
      screen.getByText('Derrote o chefe para concluir o módulo e desbloquear o próximo.'),
    ).toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Enfrentar o chefe' }))
    expect(navigateMock).toHaveBeenCalledWith('/modulos/N1-M04?fase=BOSS')
  })

  it('liberar o chefe na última resposta atualiza o módulo: o banner aparece e Próxima sessão leva ao chefe', async () => {
    // Bug 2026-12-31 (relatado pelo Jorge): verificar() invalidava ['perfil']
    // e ['trilha'], mas não ['modulo'] — o detalhe do módulo ficava com dado
    // velho (bossLiberado=false) e o banner "Chefe do módulo liberado" nunca
    // aparecia; "Próxima sessão" remontava o mesmo resumo (botão morto).
    const usuario = userEvent.setup()
    buscarOpcionalMock.mockReset()
    buscarOpcionalMock.mockResolvedValueOnce(EXERCICIO_1).mockResolvedValue(null)
    let buscasDeModulo = 0
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO_CERTO)
      if (caminho.includes('/dicas/')) {
        return Promise.resolve({ numero: 1, texto: 'Use println para imprimir.' })
      }
      // 1ª busca (montagem): chefe ainda não liberado; o refetch disparado
      // pela resposta decisiva devolve o estado novo (chefe liberado no servidor).
      buscasDeModulo += 1
      return Promise.resolve(buscasDeModulo === 1 ? MODULO : MODULO_CHEFE)
    })
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })
    await usuario.click(opcaoComTexto('3'))
    await declararConfianca(usuario)
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    await screen.findByRole('status')
    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(
      await screen.findByRole('heading', { name: 'Chefe do módulo liberado' }),
    ).toBeInTheDocument()

    // "Próxima sessão" não pode remontar o mesmo resumo: leva ao cartão do chefe.
    await usuario.click(screen.getByRole('button', { name: 'Próxima sessão' }))
    expect(
      await screen.findByRole('heading', { level: 1, name: 'Chefe do módulo' }),
    ).toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: 'Sessão concluída' })).not.toBeInTheDocument()
  })

  it('joga um exercicio CODIGO: executar roda os casos visiveis e verificar envia o codigo', async () => {
    const usuario = userEvent.setup()
    buscarOpcionalMock.mockReset()
    buscarOpcionalMock.mockResolvedValueOnce(EXERCICIO_CODIGO).mockResolvedValue(null)
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho.includes('/execucoes')) return Promise.resolve(EXECUCAO_OK)
      if (caminho.includes('/respostas')) return Promise.resolve(RESULTADO_CODIGO)
      return Promise.resolve(MODULO)
    })
    montar()

    await screen.findByRole('heading', { level: 1, name: EXERCICIO_CODIGO.enunciado })
    const editor = await screen.findByLabelText('Editor de código')
    expect(editor).toHaveValue(EXERCICIO_CODIGO.esqueleto)

    // Executar: só os casos visíveis, sem XP.
    await usuario.click(await screen.findByRole('button', { name: 'Executar' }))
    expect(await screen.findByTestId('resultado-execucao')).toHaveTextContent('1 de 1')
    const chamadaExecucao = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/execucoes'),
    )
    expect(chamadaExecucao).toBeDefined()
    const [, opcoesExecucao] = chamadaExecucao as [string, RequestInit]
    expect(JSON.parse(String(opcoesExecucao.body))).toEqual({
      codigoFonte: EXERCICIO_CODIGO.esqueleto,
    })

    // Digitar descarta o resultado da execução anterior (o código mudou).
    await usuario.clear(editor)
    await usuario.type(editor, 'int n = le.nextInt(); System.out.println(n * 2);')
    expect(screen.queryByTestId('resultado-execucao')).not.toBeInTheDocument()

    // Verificar: envia codigoFonte (sem a chave resposta) e o feedback lista os casos.
    await declararConfianca(usuario)
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    expect(await screen.findByRole('status')).toHaveTextContent(
      /Isso aí!|Na mosca!|Boa leitura do código!|Exato\.|Mandou bem!/,
    )
    const chamadaResposta = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/respostas'),
    )
    expect(chamadaResposta).toBeDefined()
    const [, opcoesResposta] = chamadaResposta as [string, RequestInit]
    expect(JSON.parse(String(opcoesResposta.body))).toEqual({
      codigoFonte: 'int n = le.nextInt(); System.out.println(n * 2);',
      dicasUsadas: 0,
      tempoMs: expect.any(Number),
      confianca: 3,
    })
    expect(screen.getByText('Resultado dos casos')).toBeInTheDocument()
    expect(screen.getByText('Caso 1')).toBeInTheDocument()
    expect(screen.getByText('Caso 2')).toBeInTheDocument()
    // Acertou: a referência fica escondida (DECISOES passo 2.4).
    expect(screen.queryByText('Solução de referência')).not.toBeInTheDocument()

    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))
    expect(
      await screen.findByRole('heading', { level: 1, name: 'Sessão concluída' }),
    ).toBeInTheDocument()
    expect(screen.getByText('+30 XP')).toBeInTheDocument()
  })

  it('digitar no editor nao dispara os atalhos de teclado', async () => {
    const usuario = userEvent.setup()
    buscarOpcionalMock.mockReset()
    buscarOpcionalMock.mockResolvedValue(EXERCICIO_CODIGO)
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho.includes('/execucoes')) return Promise.resolve(EXECUCAO_OK)
      return Promise.resolve(MODULO)
    })
    montar()

    await screen.findByRole('heading', { level: 1, name: EXERCICIO_CODIGO.enunciado })
    const editor = await screen.findByLabelText('Editor de código')

    await usuario.click(editor)
    await usuario.keyboard('x')
    // Fora do editor, 'x' abriria a confirmação de saída; dentro, é só texto.
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument()

    await usuario.keyboard('d')
    // Fora do editor, 'd' pediria dica; dentro, nem chega a buscar no servidor.
    expect(buscarMock).not.toHaveBeenCalledWith('/api/exercicios/N1-M01-COD1/dicas/1')
    expect(screen.queryByText(/Dica \d+ de/)).not.toBeInTheDocument()
  })

  it('modo desafio do dia: deep link carrega o problema e Continuar volta para hoje', async () => {
    const usuario = userEvent.setup()
    parametros.valor = new URLSearchParams('exercicio=N1-M04-001')
    buscarOpcionalMock.mockReset()
    buscarOpcionalMock.mockResolvedValue(EXERCICIO_1)
    montar()

    // O header do modo desafio mostra o rótulo, não a barra de sessão.
    expect(screen.getByText('Desafio do dia')).toBeInTheDocument()
    expect(
      await screen.findByRole('heading', { level: 1, name: EXERCICIO_1.enunciado }),
    ).toBeInTheDocument()
    // O deep link busca pelo endpoint do exercício, não pelo /proximo.
    expect(buscarOpcionalMock).toHaveBeenCalledWith('/api/exercicios/N1-M04-001')

    await usuario.click(opcaoComTexto('3'))
    await declararConfianca(usuario)
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    await screen.findByRole('status')

    // Um problema só: Continuar invalida o desafio e volta para a dose de hoje.
    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))
    expect(navigateMock).toHaveBeenCalledWith('/hoje')
  })

  it('modo desafio: sair pelo X também volta para hoje', async () => {
    const usuario = userEvent.setup()
    parametros.valor = new URLSearchParams('exercicio=N1-M04-001')
    buscarOpcionalMock.mockReset()
    buscarOpcionalMock.mockResolvedValue(EXERCICIO_1)
    montar()

    await screen.findByRole('heading', { level: 1, name: EXERCICIO_1.enunciado })
    await usuario.click(screen.getByRole('button', { name: 'Sair da sessão' }))
    await usuario.click(screen.getByRole('button', { name: 'Sair' }))
    expect(navigateMock).toHaveBeenCalledWith('/hoje')
  })

  it('Travei pergunta ao tutor e mostra as perguntas socráticas (E3-8)', async () => {
    const usuario = userEvent.setup()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })

    await usuario.click(screen.getByRole('button', { name: /Travei/ }))

    expect(await screen.findByText('O que o enunciado pede exatamente?')).toBeInTheDocument()
    expect(screen.getByText('Curado')).toBeInTheDocument()

    const chamada = buscarMock.mock.calls.find(([caminho]) =>
      String(caminho).includes('/tutor/travei'),
    )
    expect(chamada).toBeDefined()
    const [, opcoesDaRequisicao] = chamada as [string, RequestInit]
    expect(JSON.parse(String(opcoesDaRequisicao.body))).toEqual({
      codigoExercicio: 'N1-M04-001',
    })
  })

  it('falha do tutor mostra o alerta sem travar o estudo (E3-8)', async () => {
    const usuario = userEvent.setup()
    // Rate limit (429) e afins: o erro aparece, mas o "Verificar" continua lá.
    buscarMock.mockImplementation((caminho: string) => {
      if (caminho.includes('/tutor/travei')) {
        return Promise.reject(
          new Error('Você fez muitas perguntas ao tutor em pouco tempo.'),
        )
      }
      return Promise.resolve(MODULO)
    })
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })
    await usuario.click(screen.getByRole('button', { name: /Travei/ }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Você fez muitas perguntas ao tutor em pouco tempo.',
    )
    expect(screen.getByRole('button', { name: 'Verificar' })).toBeInTheDocument()
  })

  it('Travei nao aparece em exercício de chefe (E3-8)', async () => {
    const usuario = userEvent.setup()
    parametros.valor = new URLSearchParams('fase=BOSS')
    buscarOpcionalMock.mockReset()
    buscarOpcionalMock.mockResolvedValueOnce(EXERCICIO_CHEFE)
    buscarMock.mockImplementation(() => Promise.resolve(MODULO_CHEFE))
    montar()

    await usuario.click(await screen.findByRole('button', { name: 'Enfrentar o chefe' }))
    await screen.findByRole('heading', { level: 1, name: EXERCICIO_CHEFE.enunciado })

    // Contrato do plano: boss não tem tutor (nem dica).
    expect(screen.queryByRole('button', { name: /Travei/ })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /Dica/ })).not.toBeInTheDocument()
  })
})
