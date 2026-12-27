import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { ErroDeApi } from '../api/cliente'
import type { ExercicioDto, ModuloDetalhe, Resultado } from '../api/tipos'
import ExercicioPage from './ExercicioPage'

const { navigateMock, buscarMock, buscarOpcionalMock, parametros } = vi.hoisted(() => ({
  navigateMock: vi.fn(),
  buscarMock: vi.fn(),
  buscarOpcionalMock: vi.fn(),
  parametros: { valor: new URLSearchParams() },
}))

vi.mock('react-router-dom', () => ({
  useNavigate: () => navigateMock,
  useParams: () => ({ codigo: 'N1-M04' }),
  useSearchParams: () => [parametros.valor, vi.fn()] as const,
}))

vi.mock('../api/cliente', () => ({
  buscar: buscarMock,
  buscarOpcional: buscarOpcionalMock,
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
    <QueryClientProvider client={cliente}>
      <ExercicioPage />
    </QueryClientProvider>,
  )
}

function opcaoComTexto(texto: string): HTMLElement {
  const opcao = screen
    .getAllByRole('button')
    .find((botao) => (botao.getAttribute('aria-label') ?? '').endsWith(`) ${texto}`))
  if (!opcao) throw new Error(`opção "${texto}" não encontrada`)
  return opcao
}

beforeEach(() => {
  // embaralhamento determinístico: Fisher–Yates com random ~1 mantém a ordem original
  vi.spyOn(Math, 'random').mockReturnValue(0.999999)
  parametros.valor = new URLSearchParams()
  buscarMock.mockReset()
  buscarOpcionalMock.mockReset()
  let respostasFeitas = 0
  buscarMock.mockImplementation((caminho: string) => {
    if (caminho.includes('/respostas')) {
      respostasFeitas += 1
      return Promise.resolve(respostasFeitas === 1 ? RESULTADO_CERTO : RESULTADO_ERRADO)
    }
    if (caminho.includes('/dicas/')) {
      return Promise.resolve({ numero: 1, texto: 'Use println para imprimir.' })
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
    })

    await usuario.click(screen.getByRole('button', { name: 'Continuar' }))

    expect(
      await screen.findByRole('heading', { level: 1, name: 'Complete a lacuna do código.' }),
    ).toBeInTheDocument()

    await usuario.click(opcaoComTexto('10'))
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

  it('responde uma questão só com o teclado (atalhos 1–4 e Enter)', async () => {
    const usuario = userEvent.setup()
    montar()

    await screen.findByRole('heading', { level: 1, name: 'O que o programa imprime?' })

    await usuario.keyboard('2')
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

    buscarMock.mockImplementationOnce(() =>
      Promise.reject(
        new ErroDeApi(409, 'Conflito', 'Já existe uma resposta para este exercício.'),
      ),
    )
    await usuario.click(screen.getByRole('button', { name: 'Verificar' }))
    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Já existe uma resposta para este exercício.',
    )

    // A resposta continua selecionada: a segunda tentativa funciona.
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
})
