import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Lightbulb, X, Zap } from 'lucide-react'
import { useCallback, useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { buscar, enviar } from '../api/cliente'
import type {
  AutoexplicacaoRequest,
  CadernoItem,
  Dica,
  ExecucaoResultado,
  ExercicioDto,
  Opcao,
  RevisaoHoje,
  RespostaEnviada,
  RespostaRequest,
  Resultado,
} from '../api/tipos'
import BarraDeProgresso from '../componentes/BarraDeProgresso'
import BlocoDeCodigo from '../componentes/BlocoDeCodigo'
import Botao from '../componentes/Botao'
import Chip from '../componentes/Chip'
import DialogoSaida from '../componentes/DialogoSaida'
import EstadoDeErro from '../componentes/EstadoDeErro'
import Esqueleto from '../componentes/Esqueleto'
import Celebracao from '../componentes/Celebracao'
import ToastDeConquista from '../componentes/ToastDeConquista'
import ConteudoDoExercicio from '../componentes/exercicio/ConteudoDoExercicio'
import PainelDeFeedback from '../componentes/exercicio/PainelDeFeedback'
import ResumoDaSessao from '../componentes/exercicio/ResumoDaSessao'
import SeletorDeConfianca from '../componentes/exercicio/SeletorDeConfianca'
import { embaralhar } from '../componentes/exercicio/comum'
import { ROTULOS_DE_TIPO, TIPO_SEM_CODIGO_PROPRIO } from '../componentes/exercicio/rotulos'
import BotaoJorcardAI from '../layout/BotaoJorcardAI'
import { formatarData } from '../utils/formato'

/** Estado inicial das opções de um exercício (embaralhado no evento que o exibe). */
function respostaInicial(exercicio?: ExercicioDto): RespostaEnviada | null {
  if (!exercicio) return null
  return exercicio.tipo === 'ORDENAR_LINHAS' && exercicio.linhas
    ? { ordem: exercicio.linhas.map((_, posicao) => posicao) }
    : null
}

/**
 * Valor inicial do editor: CORRIJA (E3-5) abre preenchido com o código COM
 * BUG (o ponto de partida é consertá-lo); CODIGO abre no esqueleto (ou
 * vazio — fading, E3-4).
 */
function codigoFonteInicial(exercicio?: ExercicioDto): string {
  if (!exercicio) return ''
  return exercicio.tipo === 'CORRIJA'
    ? (exercicio.codigoFonte ?? '')
    : (exercicio.esqueleto ?? '')
}

type EstadoDaSessao = {
  itens: ExercicioDto[]
  opcoes: Opcao[]
  resposta: RespostaEnviada | null
}

/** Revisão de hoje e Caderno de erros (doc 04 §4.6). */
export function RevisaoPage() {
  const navigate = useNavigate()
  const clienteDeConsulta = useQueryClient()
  const hoje = useQuery({
    queryKey: ['revisao', 'hoje'],
    queryFn: () => buscar<RevisaoHoje>('/api/revisao/hoje'),
  })
  const caderno = useQuery({
    queryKey: ['revisao', 'caderno'],
    queryFn: () => buscar<CadernoItem[]>('/api/revisao/caderno'),
  })

  const [sessao, setSessao] = useState<EstadoDaSessao | null>(null)
  const [filtroModulo, setFiltroModulo] = useState('')
  const [filtroConceito, setFiltroConceito] = useState('')
  const [filtroCaixa, setFiltroCaixa] = useState('')

  function iniciarSessao() {
    const itens = hoje.data?.itens ?? []
    const primeiro = itens[0]
    setSessao({
      itens,
      opcoes: primeiro ? embaralhar(primeiro.opcoes ?? []) : [],
      resposta: respostaInicial(primeiro),
    })
  }

  function sairDaSessao() {
    setSessao(null)
    void clienteDeConsulta.invalidateQueries({ queryKey: ['revisao'] })
    void clienteDeConsulta.invalidateQueries({ queryKey: ['perfil'] })
  }

  if (sessao) {
    return <SessaoDeRevisao estado={sessao} aoSair={sairDaSessao} />
  }

  const todos = caderno.data ?? []
  const modulos = Array.from(new Set(todos.map((item) => item.moduloCodigo))).sort()
  const conceitos = Array.from(new Set(todos.flatMap((item) => item.conceitos))).sort()
  const caixas = Array.from(new Set(todos.map((item) => item.caixa))).sort((a, b) => a - b)
  const itensFiltrados = todos.filter(
    (item) =>
      (!filtroModulo || item.moduloCodigo === filtroModulo) &&
      (!filtroConceito || item.conceitos.includes(filtroConceito)) &&
      (!filtroCaixa || String(item.caixa) === filtroCaixa),
  )
  const filtroAtivo = Boolean(filtroModulo || filtroConceito || filtroCaixa)

  return (
    <div className="flex flex-col gap-6">
      <section
        aria-labelledby="titulo-revisao-de-hoje"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h1 id="titulo-revisao-de-hoje" className="text-xl font-bold text-text">
          Revisão de hoje
        </h1>

        {hoje.isPending && (
          <div className="mt-4 flex flex-col gap-3" aria-busy="true">
            <Esqueleto className="h-6 w-2/3" />
            <Esqueleto className="h-11 w-40" />
          </div>
        )}
        {hoje.isError && <div className="mt-4"><EstadoDeErro aoTentarDeNovo={() => hoje.refetch()} /></div>}

        {hoje.data &&
          (hoje.data.total > 0 ? (
            <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
              <p className="text-base text-text">
                <span className="font-semibold text-primary">{hoje.data.total}</span>{' '}
                {hoje.data.total === 1 ? 'item vencido' : 'itens vencidos'} esperando você.
              </p>
              <Botao onClick={iniciarSessao}>Revisar agora</Botao>
            </div>
          ) : (
            <p className="mt-4 text-base text-muted">Nada para revisar hoje. Volte amanhã!</p>
          ))}
      </section>

      <section
        aria-labelledby="titulo-caderno"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-caderno" className="text-xl font-bold text-text">
          Caderno de erros
        </h2>

        {caderno.isPending && (
          <div className="mt-4 flex flex-col gap-3" aria-busy="true">
            <Esqueleto className="h-11 w-full" />
            <Esqueleto className="h-20 w-full" />
          </div>
        )}
        {caderno.isError && (
          <div className="mt-4"><EstadoDeErro aoTentarDeNovo={() => caderno.refetch()} /></div>
        )}

        {caderno.data && (
          <>
            {todos.length === 0 ? (
              <p className="mt-4 text-base text-muted">Nenhum item em revisão ainda.</p>
            ) : (
              <>
                <div className="mt-4 flex flex-wrap items-end gap-3">
                  <label className="flex flex-col gap-1 text-sm text-muted">
                    Módulo
                    <select
                      value={filtroModulo}
                      onChange={(evento) => setFiltroModulo(evento.target.value)}
                      className="min-h-11 rounded-md border border-border bg-bg px-3 text-base text-text"
                    >
                      <option value="">Todos</option>
                      {modulos.map((modulo) => (
                        <option key={modulo} value={modulo}>
                          {modulo}
                        </option>
                      ))}
                    </select>
                  </label>
                  <label className="flex flex-col gap-1 text-sm text-muted">
                    Conceito
                    <select
                      value={filtroConceito}
                      onChange={(evento) => setFiltroConceito(evento.target.value)}
                      className="min-h-11 rounded-md border border-border bg-bg px-3 text-base text-text"
                    >
                      <option value="">Todos</option>
                      {conceitos.map((conceito) => (
                        <option key={conceito} value={conceito}>
                          {conceito}
                        </option>
                      ))}
                    </select>
                  </label>
                  <label className="flex flex-col gap-1 text-sm text-muted">
                    Caixa
                    <select
                      value={filtroCaixa}
                      onChange={(evento) => setFiltroCaixa(evento.target.value)}
                      className="min-h-11 rounded-md border border-border bg-bg px-3 text-base text-text"
                    >
                      <option value="">Todas</option>
                      {caixas.map((caixa) => (
                        <option key={caixa} value={String(caixa)}>
                          {caixa}
                        </option>
                      ))}
                    </select>
                  </label>
                  {filtroAtivo && (
                    <Botao
                      variante="fantasma"
                      onClick={() => {
                        setFiltroModulo('')
                        setFiltroConceito('')
                        setFiltroCaixa('')
                      }}
                    >
                      Limpar filtros
                    </Botao>
                  )}
                </div>

                {itensFiltrados.length === 0 ? (
                  <p className="mt-4 text-base text-muted">
                    Nenhum item com estes filtros.
                  </p>
                ) : (
                  <ul className="mt-4 flex flex-col gap-2">
                    {itensFiltrados.map((item) => (
                      <li key={item.exercicioCodigo}>
                        <button
                          type="button"
                          onClick={() => navigate(`/modulos/${item.moduloCodigo}`)}
                          className="flex min-h-11 w-full flex-col gap-2 rounded-md border border-border bg-bg p-3 text-left transition-colors hover:border-primary/60"
                        >
                          <span className="text-base text-text">{item.enunciado}</span>
                          <span className="flex flex-wrap items-center gap-2">
                            <Chip tom="neutro">{item.moduloCodigo}</Chip>
                            <Chip tom="warning">Caixa {item.caixa}</Chip>
                            {item.conceitos.map((conceito) => (
                              <Chip key={conceito} tom="info">
                                {conceito}
                              </Chip>
                            ))}
                            <span className="text-sm text-muted">
                              Revisa em {formatarData(item.proximaRevisao)}
                            </span>
                          </span>
                        </button>
                      </li>
                    ))}
                  </ul>
                )}
              </>
            )}
          </>
        )}
      </section>
    </div>
  )
}

function SessaoDeRevisao({
  estado,
  aoSair,
}: {
  estado: EstadoDaSessao
  aoSair: () => void
}) {
  const navigate = useNavigate()
  const clienteDeConsulta = useQueryClient()
  const { itens } = estado
  const [indice, setIndice] = useState(0)
  const exercicio = itens[indice] ?? null

  const [opcoes, setOpcoes] = useState<Opcao[]>(estado.opcoes)
  const [resposta, setResposta] = useState<RespostaEnviada | null>(estado.resposta)
  const [confianca, setConfianca] = useState<number | null>(null)
  const [resultado, setResultado] = useState<Resultado | null>(null)
  const [codigoFonte, setCodigoFonte] = useState(codigoFonteInicial(itens[0]))
  const [execucao, setExecucao] = useState<ExecucaoResultado | null>(null)
  const [executando, setExecutando] = useState(false)
  const [dicas, setDicas] = useState<Dica[]>([])
  const [dicaEmAndamento, setDicaEmAndamento] = useState(false)
  const [verificando, setVerificando] = useState(false)
  const [avisoDeAcao, setAvisoDeAcao] = useState<string | null>(null)
  const [confirmarSaida, setConfirmarSaida] = useState(false)

  const [respondidos, setRespondidos] = useState(0)
  const [acertos, setAcertos] = useState(0)
  const [xpDaSessao, setXpDaSessao] = useState(0)
  const [streak, setStreak] = useState(0)
  const [erros, setErros] = useState<string[]>([])
  const [conquistas, setConquistas] = useState<string[]>([])
  const [concluida, setConcluida] = useState(false)
  const [tempoDaSessao, setTempoDaSessao] = useState(0)
  const [celebracao, setCelebracao] = useState<{ titulo: string } | null>(null)
  const [conquistasNoToast, setConquistasNoToast] = useState<string[]>([])

  const esvaziarToast = useCallback(() => setConquistasNoToast([]), [])

  const inicioDaSessao = useRef(0)
  const inicioDoExercicio = useRef(0)

  useEffect(() => {
    inicioDaSessao.current = Date.now()
    inicioDoExercicio.current = Date.now()
  }, [])

  const travado = resultado !== null

  const verificar = useCallback(async () => {
    if (!exercicio || resultado || verificando) return
    // E3-2: a confiança é declarada antes do "Verificar" (portão do botão e
    // do atalho Enter); sem ela não se envia resposta.
    if (confianca === null) return
    const codificado = exercicio.tipo === 'CODIGO' || exercicio.tipo === 'CORRIJA'
    if (codificado) {
      // CODIGO/CORRIJA não têm "resposta" escolhida: o que se envia é o código (§4).
      if (codigoFonte.trim().length === 0) return
    } else if (!resposta) {
      return
    }
    setVerificando(true)
    setAvisoDeAcao(null)
    try {
      const tempoMs = Date.now() - inicioDoExercicio.current
      const pedido: RespostaRequest = codificado
        ? { codigoFonte, dicasUsadas: dicas.length, tempoMs, confianca }
        : { resposta: resposta ?? undefined, dicasUsadas: dicas.length, tempoMs, confianca }
      const r = await buscar<Resultado>(`/api/exercicios/${exercicio.codigo}/respostas`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(pedido),
      })
      setResultado(r)
      setRespondidos((valor) => valor + 1)
      if (r.correto) setAcertos((valor) => valor + 1)
      setXpDaSessao((valor) => valor + r.xpGanho)
      setStreak(r.streakAtual)
      if (r.entrouNaRevisao) setErros((valor) => [...valor, exercicio.enunciado])
      setConquistas((valor) =>
        Array.from(new Set([...valor, ...r.conquistasNovas.map((conquista) => conquista.titulo)])),
      )
      if (r.conquistasNovas.length > 0) {
        setConquistasNoToast(r.conquistasNovas.map((conquista) => conquista.titulo))
      }
      // A resposta muda streak/conquistas (perfil) e o progresso do módulo
      // (trilha): o header e a trilha precisam saber agora, não só na saída.
      void clienteDeConsulta.invalidateQueries({ queryKey: ['perfil'] })
      void clienteDeConsulta.invalidateQueries({ queryKey: ['trilha'] })
    } catch (erro) {
      setAvisoDeAcao(erro instanceof Error ? erro.message : 'Não consegui enviar a resposta.')
    } finally {
      setVerificando(false)
    }
  }, [
    exercicio,
    resposta,
    codigoFonte,
    confianca,
    resultado,
    verificando,
    dicas.length,
    clienteDeConsulta,
  ])

  /** POST /execucoes: roda o código só nos casos visíveis, sem XP (doc 05 §4.1). */
  const executar = useCallback(async () => {
    if (!exercicio
        || (exercicio.tipo !== 'CODIGO' && exercicio.tipo !== 'CORRIJA')
        || resultado || executando) return
    if (codigoFonte.trim().length === 0) return
    setExecutando(true)
    setAvisoDeAcao(null)
    try {
      const r = await buscar<ExecucaoResultado>(`/api/exercicios/${exercicio.codigo}/execucoes`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ codigoFonte }),
      })
      setExecucao(r)
    } catch (erro) {
      setAvisoDeAcao(erro instanceof Error ? erro.message : 'Não consegui executar o código.')
    } finally {
      setExecutando(false)
    }
  }, [exercicio, codigoFonte, resultado, executando])

  /**
   * E3-3: reflexão pós-erro — opcional e fire-and-forget: o POST não
   * bloqueia o "Continuar" e a falha dele não incomoda o estudo.
   */
  const autoexplicar = useCallback(
    (pedido: AutoexplicacaoRequest) => {
      if (!exercicio) return
      void enviar(`/api/exercicios/${exercicio.codigo}/autoexplicacao`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(pedido),
      }).catch(() => {
        // Reflexão é opcional: falha não interrompe a sessão.
      })
    },
    [exercicio],
  )

  /** Digitar no editor descarta o resultado da execução anterior: o código mudou. */
  const aoMudarCodigo = useCallback((codigo: string) => {
    setCodigoFonte(codigo)
    setExecucao(null)
  }, [])

  const pedirDica = useCallback(async () => {
    if (!exercicio || resultado || dicaEmAndamento) return
    const numero = dicas.length + 1
    if (numero > exercicio.dicasDisponiveis) return
    setDicaEmAndamento(true)
    setAvisoDeAcao(null)
    try {
      const dica = await buscar<Dica>(`/api/exercicios/${exercicio.codigo}/dicas/${numero}`)
      setDicas((valor) =>
        valor.some((item) => item.numero === dica.numero) ? valor : [...valor, dica],
      )
    } catch (erro) {
      setAvisoDeAcao(erro instanceof Error ? erro.message : 'Não consegui carregar a dica.')
    } finally {
      setDicaEmAndamento(false)
    }
  }, [exercicio, resultado, dicas, dicaEmAndamento])

  const avancar = useCallback(() => {
    if (indice + 1 >= itens.length) {
      setTempoDaSessao(Date.now() - inicioDaSessao.current)
      setConcluida(true)
      return
    }
    const proximo = itens[indice + 1]
    setOpcoes(embaralhar(proximo.opcoes ?? []))
    setResposta(respostaInicial(proximo))
    setResultado(null)
    setConfianca(null)
    setDicas([])
    setCodigoFonte(codigoFonteInicial(proximo))
    setExecucao(null)
    setExecutando(false)
    setAvisoDeAcao(null)
    inicioDoExercicio.current = Date.now()
    setIndice(indice + 1)
  }, [indice, itens])

  const continuar = useCallback(() => {
    if (resultado?.subiuDeNivel) {
      setCelebracao({ titulo: 'Subiu de nível!' })
      return
    }
    avancar()
  }, [resultado, avancar])

  function escolher(novaResposta: RespostaEnviada) {
    setResposta(novaResposta)
    setAvisoDeAcao(null)
  }

  useEffect(() => {
    if (!exercicio || concluida) return

    function escolherLocal(novaResposta: RespostaEnviada) {
      setResposta(novaResposta)
      setAvisoDeAcao(null)
    }

    function aoTeclar(evento: KeyboardEvent) {
      if (evento.repeat) return
      const alvo = evento.target as HTMLElement | null
      const emBotao = alvo?.tagName === 'BUTTON'

      if (evento.key === 'Escape') {
        if (confirmarSaida) setConfirmarSaida(false)
        return
      }
      if (confirmarSaida) return
      if (celebracao) return

      // Digitando no editor (o Monaco usa um textarea escondido), os
      // atalhos não podem disparar sair/dica/escolha de opção.
      if (
        alvo?.tagName === 'INPUT' ||
        alvo?.tagName === 'TEXTAREA' ||
        alvo?.isContentEditable === true ||
        Boolean(alvo?.closest('.monaco-editor'))
      ) {
        return
      }

      const letra = evento.key.toLowerCase()
      if (letra === 'x') {
        setConfirmarSaida(true)
        return
      }
      if (resultado) {
        if (evento.key === 'Enter' && !emBotao) void continuar()
        return
      }
      if (letra === 'd') {
        void pedirDica()
        return
      }
      // E3-2: confiança no teclado — primeiras letras dos rótulos.
      if (letra === 'n' || letra === 'm' || letra === 's') {
        setConfianca(letra === 'n' ? 1 : letra === 'm' ? 2 : 3)
        return
      }
      if (evento.key === 'Enter' && !emBotao && resposta && confianca !== null) {
        void verificar()
        return
      }
      if (evento.key >= '1' && evento.key <= '4') {
        const opcao = opcoes[Number(evento.key) - 1]
        if (opcao) escolherLocal({ id: opcao.id })
        return
      }
      if (letra === 'v' && opcoes.some((opcao) => opcao.id === 'V')) {
        escolherLocal({ id: 'V' })
        return
      }
      if (letra === 'f' && opcoes.some((opcao) => opcao.id === 'F')) {
        escolherLocal({ id: 'F' })
      }
    }

    window.addEventListener('keydown', aoTeclar)
    return () => window.removeEventListener('keydown', aoTeclar)
  }, [
    exercicio,
    concluida,
    confirmarSaida,
    celebracao,
    resultado,
    resposta,
    confianca,
    opcoes,
    continuar,
    pedirDica,
    verificar,
  ])

  if (concluida) {
    return (
      <div className="mx-auto w-full max-w-3xl px-4 py-6">
        <ResumoDaSessao
          acertos={acertos}
          total={respondidos}
          xpGanho={xpDaSessao}
          tempoMs={tempoDaSessao}
          streakAtual={streak}
          conquistas={conquistas}
          erros={erros}
          aoProximaSessao={aoSair}
          aoVoltarATrilha={() => navigate('/')}
        />
      </div>
    )
  }

  if (!exercicio) {
    return (
      <div className="mx-auto w-full max-w-3xl px-4 py-6">
        <EstadoDeErro titulo="A revisão esvaziou." aoTentarDeNovo={aoSair} />
      </div>
    )
  }

  const mostrarCodigoDaPagina =
    TIPO_SEM_CODIGO_PROPRIO.includes(exercicio.tipo) && Boolean(exercicio.codigoFonte)

  return (
    <div className="mx-auto flex w-full max-w-3xl flex-col gap-5 px-4 py-4">
      <header className="sticky top-0 z-10 -mx-4 flex items-center gap-3 border-b border-border bg-bg/95 px-4 py-3 backdrop-blur">
        <button
          type="button"
          aria-label="Sair da revisão"
          onClick={() => setConfirmarSaida(true)}
          className="inline-flex size-11 shrink-0 items-center justify-center rounded-md border border-border text-muted transition-colors hover:text-text"
        >
          <X className="size-5" aria-hidden="true" focusable="false" />
        </button>
        <p className="min-w-0 flex-1 truncate text-base font-semibold text-text">
          Revisão · {itens.length} {itens.length === 1 ? 'item' : 'itens'}
        </p>
        <div className="hidden w-40 sm:block">
          <BarraDeProgresso
            valor={respondidos}
            max={itens.length}
            rotulo="Progresso da revisão"
            versao="fina"
          />
        </div>
        <span className="shrink-0 text-sm font-semibold text-text">
          {respondidos}/{itens.length}
        </span>
        <span className="inline-flex shrink-0 items-center gap-1 text-sm font-semibold text-primary">
          <Zap className="size-4" aria-hidden="true" focusable="false" />
          <span className="sr-only">XP da sessão:</span>+{xpDaSessao} XP
        </span>
      </header>

      <div className="flex flex-wrap items-center gap-3">
        <Chip tom="info">{ROTULOS_DE_TIPO[exercicio.tipo]}</Chip>
        <span
          role="img"
          aria-label={`Dificuldade ${exercicio.dificuldade} de 5`}
          className="text-sm tracking-wide"
        >
          {[1, 2, 3, 4, 5].map((numero) => (
            <span
              key={numero}
              aria-hidden="true"
              className={numero <= exercicio.dificuldade ? 'text-primary' : 'text-muted'}
            >
              {numero <= exercicio.dificuldade ? '●' : '○'}
            </span>
          ))}
        </span>
      </div>

      <h1 className="text-xl font-bold text-text">{exercicio.enunciado}</h1>

      {mostrarCodigoDaPagina && exercicio.codigoFonte && (
        <BlocoDeCodigo codigo={exercicio.codigoFonte} rotulo="Código do programa" />
      )}

      <ConteudoDoExercicio
        exercicio={exercicio}
        opcoes={opcoes}
        resposta={resposta}
        resultado={resultado}
        travado={travado || verificando}
        aoEscolher={escolher}
        codigoFonte={codigoFonte}
        aoMudarCodigo={aoMudarCodigo}
        executando={executando}
        execucao={execucao}
        aoExecutar={executar}
      />

      {dicas.map((dica) => (
        <div
          key={dica.numero}
          className="rounded-md border border-warning/40 bg-warning/10 px-4 py-3"
        >
          <p className="text-sm font-semibold text-warning">
            Dica {dica.numero} de {exercicio.dicasDisponiveis}
          </p>
          <p className="mt-1 text-base text-text">{dica.texto}</p>
        </div>
      ))}

      {/* Anúncio para leitores de tela: a dica chega de forma assíncrona
          (busca no servidor) e precisa ser anunciada sem depender de
          foco — região viva persistente fora do fluxo visual. */}
      <div aria-live="polite" className="sr-only">
        {dicas.length > 0
          ? `Nova dica ${dicas[dicas.length - 1].numero} de ${exercicio.dicasDisponiveis}: ${
              dicas[dicas.length - 1].texto
            }`
          : ''}
      </div>

      {avisoDeAcao && (
        <p role="alert" className="rounded-md border border-danger bg-danger/10 px-4 py-3 text-sm text-danger">
          {avisoDeAcao}
        </p>
      )}

      {resultado ? (
        <PainelDeFeedback
          resultado={resultado}
          opcoes={opcoes}
          linhas={exercicio.linhas}
          codigoFonte={exercicio.codigoFonte}
          confianca={confianca}
          respostaEscolhida={resposta}
          aoAutoexplicar={autoexplicar}
          aoContinuar={continuar}
        />
      ) : (
        <div className="flex flex-col gap-3">
          {exercicio.dicasDisponiveis > dicas.length && (
            <Botao
              variante="secundario"
              onClick={() => void pedirDica()}
              disabled={dicaEmAndamento}
              className="self-start"
            >
              <span className="inline-flex items-center gap-2">
                <Lightbulb className="size-4" aria-hidden="true" focusable="false" />
                Dica (-25% XP)
              </span>
            </Botao>
          )}
          <SeletorDeConfianca valor={confianca} aoMudar={setConfianca} />
          <Botao
            onClick={() => void verificar()}
            disabled={
              (exercicio.tipo === 'CODIGO' || exercicio.tipo === 'CORRIJA'
                ? codigoFonte.trim().length === 0
                : !resposta) ||
              confianca === null
            }
            carregando={verificando}
            className="w-full"
          >
            Verificar
          </Botao>
        </div>
      )}

      {confirmarSaida && (
        <DialogoSaida aoConfirmar={aoSair} aoCancelar={() => setConfirmarSaida(false)} />
      )}

      {celebracao && (
        <Celebracao
          titulo={celebracao.titulo}
          xp={resultado?.xpGanho ?? 0}
          aoContinuar={() => {
            setCelebracao(null)
            avancar()
          }}
        />
      )}

      <ToastDeConquista titulos={conquistasNoToast} aoEsvaziar={esvaziarToast} />

      {/* Jorcard-AI (pedido do Jorge, 2027-01-01): a revisão também tem chat
          com contexto — o botão leva o código do exercício em revisão (a
          Layout não monta o botão genérico em /revisao — DECISOES). A key
          zera o estado ao trocar de exercício. */}
      <BotaoJorcardAI
        key={exercicio.codigo}
        codigoExercicio={exercicio.boss ? undefined : exercicio.codigo}
      />
    </div>
  )
}

export default RevisaoPage
