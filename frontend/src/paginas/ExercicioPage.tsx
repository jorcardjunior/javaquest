import { useQuery, useQueryClient } from '@tanstack/react-query'
import { LifeBuoy, Lightbulb, Swords, X, Zap } from 'lucide-react'
import { useCallback, useEffect, useRef, useState } from 'react'
import { useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { buscar, buscarOpcional, enviar } from '../api/cliente'
import type { ErroDeApi } from '../api/cliente'
import type {
  AutoexplicacaoRequest,
  Dica,
  ExecucaoResultado,
  ExercicioDto,
  ModuloDetalhe,
  Opcao,
  RespostaEnviada,
  RespostaRequest,
  Resultado,
  TutorDto,
  TraveiRequest,
} from '../api/tipos'
import BarraDeProgresso from '../componentes/BarraDeProgresso'
import BlocoDeCodigo from '../componentes/BlocoDeCodigo'
import Botao from '../componentes/Botao'
import Celebracao, { Confete } from '../componentes/Celebracao'
import Chip from '../componentes/Chip'
import DialogoSaida from '../componentes/DialogoSaida'
import EstadoDeErro from '../componentes/EstadoDeErro'
import Esqueleto from '../componentes/Esqueleto'
import ToastDeConquista from '../componentes/ToastDeConquista'
import ConteudoDoExercicio from '../componentes/exercicio/ConteudoDoExercicio'
import PainelDeFeedback from '../componentes/exercicio/PainelDeFeedback'
import RespostaDoTutor from '../componentes/exercicio/RespostaDoTutor'
import BotaoJorcardAI from '../layout/BotaoJorcardAI'
import ResumoDaSessao from '../componentes/exercicio/ResumoDaSessao'
import SeletorDeConfianca from '../componentes/exercicio/SeletorDeConfianca'
import { ROTULOS_DE_TIPO, TIPO_SEM_CODIGO_PROPRIO } from '../componentes/exercicio/rotulos'
import { embaralhar } from '../componentes/exercicio/comum'

const LIMITE_DE_SESSAO = 10

const CORES_NIVEL: Record<string, string> = {
  N1: 'bg-n1',
  N2: 'bg-n2',
  N3: 'bg-n3',
  N4: 'bg-n4',
  N5: 'bg-n5',
}

function CartaoEntradaBoss({
  corNivel,
  codigo,
  titulo,
  descricao,
  vidas,
  aoEnfrentar,
  aoVoltar,
}: {
  corNivel: string
  codigo: string
  titulo: string
  descricao: string
  vidas: number
  aoEnfrentar: () => void
  aoVoltar: () => void
}) {
  return (
    <section
      aria-labelledby="titulo-entrada-boss"
      className="mx-auto w-full max-w-3xl rounded-md border border-border bg-surface p-6"
    >
      <div className="flex items-center gap-3">
        <span
          className={`inline-flex size-12 items-center justify-center rounded-md ${corNivel}`}
        >
          <Swords className="size-6 text-bg" aria-hidden="true" focusable="false" />
        </span>
        <div className="min-w-0">
          <p className="text-sm text-muted">{codigo}</p>
          <h1 id="titulo-entrada-boss" className="text-xl font-bold text-text">
            {titulo}
          </h1>
        </div>
      </div>
      <p className="mt-4 text-base text-text">{descricao}</p>
      <ul
        aria-label={`Vidas: ${vidas} de ${vidas}`}
        className="m-0 mt-4 flex list-none gap-2 p-0"
      >
        {Array.from({ length: vidas }, (_, indice) => (
          <li key={indice} aria-hidden="true" className="size-3 rounded-full bg-danger" />
        ))}
      </ul>
      <Botao className="mt-6 w-full" onClick={aoEnfrentar}>
        Enfrentar o chefe
      </Botao>
      {/* Saída honrosa (pedido do Jorge, 2027-01-01): quem não se sente
          seguro de enfrentar precisa poder voltar — mesma linguagem do
          chefe bloqueado, que já tem este botão. */}
      <Botao variante="secundario" className="mt-2 w-full" onClick={aoVoltar}>
        Voltar à trilha
      </Botao>
    </section>
  )
}

export function ExercicioPage() {
  const { codigo: codigoModulo = '' } = useParams<{ codigo: string }>()
  const [parametrosDeBusca] = useSearchParams()
  // Modo desafio do dia (E3-7, doc 05 §4.3): ?exercicio={codigo} abre o deep
  // link do desafio — um problema só, sem sessão. Ele tem precedência sobre
  // ?fase=BOSS (os dois nunca vêm juntos nos links do app).
  const codigoDoDesafio = parametrosDeBusca.get('exercicio')
  const emDesafio = codigoDoDesafio !== null
  const emBoss = !emDesafio && parametrosDeBusca.get('fase') === 'BOSS'
  const navigate = useNavigate()
  const clienteDeConsulta = useQueryClient()

  const modulo = useQuery({
    queryKey: ['modulo', codigoModulo],
    queryFn: () => buscar<ModuloDetalhe>(`/api/modulos/${codigoModulo}`),
  })
  const bossDeNivel = codigoModulo.endsWith('-BOSS')
  const totalBoss = bossDeNivel ? 10 : 5
  const acertosNecessarios = bossDeNivel ? 7 : 4
  const limite = emBoss
    ? totalBoss
    : Math.min(LIMITE_DE_SESSAO, modulo.data?.totalRegulares ?? LIMITE_DE_SESSAO)

  const [exercicio, setExercicio] = useState<ExercicioDto | null>(null)
  const [opcoes, setOpcoes] = useState<Opcao[]>([])
  const [resposta, setResposta] = useState<RespostaEnviada | null>(null)
  const [confianca, setConfianca] = useState<number | null>(null)
  const [resultado, setResultado] = useState<Resultado | null>(null)
  const [codigoFonte, setCodigoFonte] = useState('')
  const [execucao, setExecucao] = useState<ExecucaoResultado | null>(null)
  const [executando, setExecutando] = useState(false)
  const [dicas, setDicas] = useState<Dica[]>([])
  const [dicaEmAndamento, setDicaEmAndamento] = useState(false)
  // E3-8: tutor "Travei" (perguntas socráticas — nunca a resposta; boss não tem).
  const [traveiEmAndamento, setTraveiEmAndamento] = useState(false)
  const [respostaDoTutor, setRespostaDoTutor] = useState<TutorDto | null>(null)
  const [erroDoTutor, setErroDoTutor] = useState<string | null>(null)
  const [verificando, setVerificando] = useState(false)
  const [carregando, setCarregando] = useState(true)
  const [erroDeCarga, setErroDeCarga] = useState<ErroDeApi | null>(null)
  const [avisoDeAcao, setAvisoDeAcao] = useState<string | null>(null)
  const [confirmarSaida, setConfirmarSaida] = useState(false)
  const [bossIniciado, setBossIniciado] = useState(false)
  const [semProximo, setSemProximo] = useState(false)
  const [celebracao, setCelebracao] = useState<{ titulo: string } | null>(null)
  const [conquistasNoToast, setConquistasNoToast] = useState<string[]>([])

  const [respondidos, setRespondidos] = useState(0)
  const [acertos, setAcertos] = useState(0)
  const [xpDaSessao, setXpDaSessao] = useState(0)
  const [streak, setStreak] = useState(0)
  const [erros, setErros] = useState<string[]>([])
  const [conquistas, setConquistas] = useState<string[]>([])
  const [concluida, setConcluida] = useState(false)
  const [tempoDaSessao, setTempoDaSessao] = useState(0)

  const [rodada, setRodada] = useState(0)
  const inicioDaSessao = useRef(0)
  const inicioDoExercicio = useRef(0)

  const travado = resultado !== null

  useEffect(() => {
    if (emBoss && !bossIniciado) return
    let ativo = true
    if (inicioDaSessao.current === 0) inicioDaSessao.current = Date.now()
    // Deep link do desafio (E3-7): o endpoint do exercício pelo código; na
    // sessão normal, o próximo do módulo.
    const caminhoDoExercicio = emDesafio
      ? `/api/exercicios/${codigoDoDesafio}`
      : `/api/modulos/${codigoModulo}/proximo${emBoss ? '?fase=BOSS' : ''}`
    buscarOpcional<ExercicioDto>(caminhoDoExercicio)
      .then((proximo) => {
        if (!ativo) return
        if (!proximo) {
          setTempoDaSessao(Date.now() - inicioDaSessao.current)
          setExercicio(null)
          setCarregando(false)
          setSemProximo(true)
          if (!emBoss) setConcluida(true)
          return
        }
        inicioDoExercicio.current = Date.now()
        setExercicio(proximo)
        setOpcoes(embaralhar(proximo.opcoes ?? []))
        setResposta(
          proximo.tipo === 'ORDENAR_LINHAS' && proximo.linhas
            ? { ordem: proximo.linhas.map((_, indice) => indice) }
            : null,
        )
        setResultado(null)
        setConfianca(null)
        setDicas([])
        // E3-8: a pergunta ao tutor é do exercício anterior — some ao trocar.
        setRespostaDoTutor(null)
        setErroDoTutor(null)
        // CORRIJA (E3-5): o editor abre preenchido com o código COM BUG;
        // CODIGO abre no esqueleto (ou vazio — fading, E3-4).
        setCodigoFonte(
          proximo.tipo === 'CORRIJA'
            ? (proximo.codigoFonte ?? '')
            : (proximo.esqueleto ?? ''),
        )
        setExecucao(null)
        setExecutando(false)
        setCarregando(false)
      })
      .catch((erro: unknown) => {
        if (!ativo) return
        setErroDeCarga(erro as ErroDeApi)
        setCarregando(false)
      })
    return () => {
      ativo = false
    }
  }, [codigoModulo, rodada, emBoss, bossIniciado, emDesafio, codigoDoDesafio])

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
      // A resposta muda streak/conquistas (perfil), o progresso do módulo
      // (trilha) e pode liberar o chefe exatamente nesta resposta: o detalhe
      // do módulo alimenta o banner "Chefe liberado" desta página, então os
      // três caches precisam saber agora, não só na saída (bug 2026-12-31:
      // sem ['modulo'], o banner nunca aparecia e "Próxima sessão" remontava
      // o mesmo resumo — botão morto para quem concluía os regulares).
      void clienteDeConsulta.invalidateQueries({ queryKey: ['perfil'] })
      void clienteDeConsulta.invalidateQueries({ queryKey: ['trilha'] })
      void clienteDeConsulta.invalidateQueries({ queryKey: ['modulo'] })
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
    if (!exercicio || exercicio.boss || resultado || dicaEmAndamento) return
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

  /**
   * E3-8: "Travei" (doc 05 §4.4) — perguntas socráticas sobre o exercício,
   * nunca a resposta. Boss não tem tutor (contrato do plano).
   */
  const pedirTravei = useCallback(async () => {
    if (!exercicio || exercicio.boss || traveiEmAndamento) return
    setTraveiEmAndamento(true)
    setErroDoTutor(null)
    try {
      const pedido: TraveiRequest = { codigoExercicio: exercicio.codigo }
      const resposta = await buscar<TutorDto>('/api/tutor/travei', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(pedido),
      })
      setRespostaDoTutor(resposta)
    } catch (erro) {
      setErroDoTutor(erro instanceof Error ? erro.message : 'Não consegui falar com o tutor.')
    } finally {
      setTraveiEmAndamento(false)
    }
  }, [exercicio, traveiEmAndamento])

  const avancar = useCallback(() => {
    setCarregando(true)
    setRodada((valor) => valor + 1)
  }, [])

  /** Sai do modo desafio: o status de hoje muda, a query do dia precisa saber. */
  const voltarAoDesafio = useCallback(() => {
    void clienteDeConsulta.invalidateQueries({ queryKey: ['desafio'] })
    navigate('/hoje')
  }, [clienteDeConsulta, navigate])

  const esvaziarToast = useCallback(() => setConquistasNoToast([]), [])

  const continuar = useCallback(() => {
    // Um problema só por dia: depois de responder (ou desistir), volta para a
    // dose de hoje — a query do desafio é invalidada para o status atualizar.
    if (emDesafio) {
      voltarAoDesafio()
      return
    }
    if (resultado?.subiuDeNivel) {
      setCelebracao({ titulo: 'Subiu de nível!' })
      return
    }
    avancar()
  }, [resultado, avancar, emDesafio, voltarAoDesafio])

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

  function reiniciarSessao() {
    inicioDaSessao.current = Date.now()
    setRespondidos(0)
    setAcertos(0)
    setXpDaSessao(0)
    setStreak(0)
    setErros([])
    setConquistas([])
    setConcluida(false)
    setTempoDaSessao(0)
    setErroDeCarga(null)
    setSemProximo(false)
    setCarregando(true)
    setRodada((valor) => valor + 1)
  }

  const restantes = Math.max(0, totalBoss - (respondidos - acertos))
  let desfecho: 'vitoria' | 'derrota' | 'bloqueado' | null = null
  if (emBoss && semProximo && !modulo.isPending) {
    if (respondidos === 0) {
      if (!modulo.data?.bossLiberado) desfecho = 'bloqueado'
      else if (modulo.data.bossAprovado) desfecho = 'vitoria'
      else desfecho = 'derrota'
    } else if (acertos >= acertosNecessarios) {
      desfecho = 'vitoria'
    } else {
      desfecho = 'derrota'
    }
  }

  if (desfecho === 'vitoria') {
    return (
      <div className="mx-auto w-full max-w-3xl px-4 py-6">
        <Confete />
        <section className="relative z-50 flex flex-col items-center gap-4 rounded-md border border-warning/40 bg-surface p-6 text-center">
          <span className="inline-flex size-14 items-center justify-center rounded-md bg-primary">
            <Swords className="size-7 text-bg" aria-hidden="true" focusable="false" />
          </span>
          <h1 className="text-2xl font-bold text-text">Chefe vencido!</h1>
          <p className="text-base text-text">
            <span className="font-semibold text-primary">+{xpDaSessao} XP</span>
            {' · '}
            {acertos}/{totalBoss} acertos
          </p>
          <Botao onClick={() => navigate('/')}>Voltar à trilha</Botao>
        </section>
      </div>
    )
  }

  if (desfecho === 'derrota') {
    return (
      <div className="mx-auto w-full max-w-3xl px-4 py-6">
        <section className="flex flex-col items-center gap-4 rounded-md border border-border bg-surface p-6 text-center">
          <span className="inline-flex size-14 items-center justify-center rounded-md bg-surface-2">
            <Swords className="size-7 text-muted" aria-hidden="true" focusable="false" />
          </span>
          <h1 className="text-2xl font-bold text-text">O chefe resistiu desta vez</h1>
          <p className="text-base text-text">
            {acertos}/{totalBoss} acertos — faltou pouco.
          </p>
          <p className="text-base text-muted">
            Você pode tentar de novo no dia seguinte ou depois de rever 5 itens do Caderno de
            erros.
          </p>
          <div className="flex flex-wrap justify-center gap-3">
            <Botao onClick={reiniciarSessao}>Tentar de novo</Botao>
            <Botao variante="secundario" onClick={() => navigate('/')}>
              Voltar à trilha
            </Botao>
          </div>
        </section>
      </div>
    )
  }

  if (desfecho === 'bloqueado') {
    return (
      <div className="mx-auto w-full max-w-3xl px-4 py-6">
        <section className="flex flex-col items-center gap-4 rounded-md border border-border bg-surface p-6 text-center">
          <span className="inline-flex size-14 items-center justify-center rounded-md bg-surface-2">
            <Swords className="size-7 text-muted" aria-hidden="true" focusable="false" />
          </span>
          <h1 className="text-2xl font-bold text-text">Chefe bloqueado</h1>
          <p className="text-base text-muted">
            {bossDeNivel
              ? 'Conclua todos os módulos deste nível para liberar o chefe.'
              : 'Acerte 80% dos exercícios deste módulo para liberar o chefe.'}
          </p>
          <Botao variante="secundario" onClick={() => navigate('/')}>
            Voltar à trilha
          </Botao>
        </section>
      </div>
    )
  }

  const nivelDaTrilha = codigoModulo.slice(0, 2)
  const corDoNivel = CORES_NIVEL[nivelDaTrilha] ?? 'bg-surface-2'
  const tituloChefe = bossDeNivel ? 'Chefe do nível' : 'Chefe do módulo'
  const descricaoChefe = `${totalBoss} questões seguidas. Sem dicas. ${acertosNecessarios} acertos para vencer.`
  const chefePendente =
    !bossDeNivel && Boolean(modulo.data?.bossLiberado) && !modulo.data?.bossAprovado

  // Questões regulares esgotadas: o módulo só conclui depois do chefe. Em vez
  // de um resumo vazio, guiar direto para a luta (navega para a fase BOSS já
  // iniciada — o cartão de entrada mostraria as mesmas regras uma segunda vez).
  function irParaChefe() {
    setConcluida(false)
    setSemProximo(false)
    setBossIniciado(true)
    setCarregando(true)
    navigate(`/modulos/${codigoModulo}?fase=BOSS`)
  }

  if (concluida) {
    if (chefePendente && respondidos === 0) {
      return (
        <CartaoEntradaBoss
          corNivel={corDoNivel}
          codigo={codigoModulo}
          titulo={tituloChefe}
          descricao={descricaoChefe}
          vidas={totalBoss}
          aoEnfrentar={irParaChefe}
          aoVoltar={() => navigate('/')}
        />
      )
    }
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
          aoProximaSessao={reiniciarSessao}
          aoVoltarATrilha={() => navigate('/')}
        />
        {chefePendente && respondidos > 0 && (
          <section
            aria-labelledby="titulo-chefe-pendente"
            className="mt-4 rounded-md border border-border bg-surface p-4"
          >
            <h2 id="titulo-chefe-pendente" className="text-base font-semibold text-text">
              {tituloChefe} liberado
            </h2>
            <p className="mt-1 text-sm text-muted">
              Derrote o chefe para concluir o módulo e desbloquear o próximo.
            </p>
            <Botao className="mt-3" onClick={irParaChefe}>
              Enfrentar o chefe
            </Botao>
          </section>
        )}
      </div>
    )
  }

  if (erroDeCarga) {
    return (
      <div className="mx-auto w-full max-w-3xl px-4 py-6">
        <EstadoDeErro
          titulo={erroDeCarga.message}
          aoTentarDeNovo={() => {
            setErroDeCarga(null)
            setCarregando(true)
            setRodada((valor) => valor + 1)
          }}
        />
      </div>
    )
  }

  if (emBoss && !bossIniciado) {
    return (
      <CartaoEntradaBoss
        corNivel={corDoNivel}
        codigo={codigoModulo}
        titulo={tituloChefe}
        descricao={descricaoChefe}
        vidas={totalBoss}
        aoEnfrentar={() => {
          setBossIniciado(true)
          setCarregando(true)
        }}
        aoVoltar={() => navigate('/')}
      />
    )
  }

  const mostrarCodigoDaPagina =
    exercicio !== null &&
    TIPO_SEM_CODIGO_PROPRIO.includes(exercicio.tipo) &&
    Boolean(exercicio.codigoFonte)

  return (
    <div className="mx-auto flex w-full max-w-3xl flex-col gap-5 px-4 py-4">
      <header className="sticky top-0 z-10 -mx-4 flex items-center gap-3 border-b border-border bg-bg/95 px-4 py-3 backdrop-blur">
        <button
          type="button"
          aria-label="Sair da sessão"
          onClick={() => setConfirmarSaida(true)}
          className="inline-flex size-11 shrink-0 items-center justify-center rounded-md border border-border text-muted transition-colors hover:text-text"
        >
          <X className="size-5" aria-hidden="true" focusable="false" />
        </button>
        {emDesafio ? (
          <p className="min-w-0 flex-1 truncate text-sm font-semibold text-text">
            Desafio do dia
          </p>
        ) : (
          <div className="min-w-0 flex-1">
            <BarraDeProgresso
              valor={respondidos}
              max={limite}
              rotulo="Progresso da sessão"
              versao="fina"
            />
          </div>
        )}
        {!emDesafio && (
          <span className="shrink-0 text-sm font-semibold text-text">
            {respondidos}/{limite}
          </span>
        )}
        <span className="inline-flex shrink-0 items-center gap-1 text-sm font-semibold text-primary">
          <Zap className="size-4" aria-hidden="true" focusable="false" />
          <span className="sr-only">XP da sessão:</span>+{xpDaSessao} XP
        </span>
      </header>

      {emBoss && bossIniciado && (
        <ul
          aria-label={`Vidas: ${restantes} de ${totalBoss}`}
          className="m-0 flex list-none items-center gap-2 p-0"
        >
          {Array.from({ length: totalBoss }, (_, indice) => (
            <li
              key={indice}
              aria-hidden="true"
              className={`size-3 rounded-full ${
                indice < restantes ? 'bg-danger' : 'bg-surface-2'
              }`}
            />
          ))}
        </ul>
      )}

      {carregando || !exercicio ? (
        <div className="flex flex-col gap-4" aria-busy="true" aria-label="Carregando exercício">
          <Esqueleto className="h-8 w-2/3" />
          <Esqueleto className="h-6 w-full" />
          <Esqueleto className="h-44 w-full" />
          <Esqueleto className="h-12 w-full" />
        </div>
      ) : (
        <>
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

          {/* E3-8: resposta do tutor "Travei" (assíncrona, como a dica). */}
          <RespostaDoTutor
            titulo="Tutor"
            resposta={respostaDoTutor}
            carregando={traveiEmAndamento}
            erro={erroDoTutor}
          />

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
              codigoExercicio={exercicio.codigo}
              aoContinuar={continuar}
            />
          ) : (
            <div className="flex flex-col gap-3">
              {!exercicio.boss && exercicio.dicasDisponiveis > dicas.length && (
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
              {/* E3-8: "Travei" — tutor socrático; boss não tem tutor. */}
              {!exercicio.boss && (
                <Botao
                  variante="secundario"
                  onClick={() => void pedirTravei()}
                  disabled={traveiEmAndamento}
                  className="self-start"
                >
                  <span className="inline-flex items-center gap-2">
                    <LifeBuoy className="size-4" aria-hidden="true" focusable="false" />
                    Travei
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
        </>
      )}

      {confirmarSaida && (
        <DialogoSaida
          aoConfirmar={() => {
            if (emDesafio) {
              voltarAoDesafio()
              return
            }
            navigate('/')
          }}
          aoCancelar={() => setConfirmarSaida(false)}
        />
      )}

      {celebracao && (
        <Celebracao
          titulo={celebracao.titulo}
          xp={resultado?.xpGanho ?? 0}
          aoContinuar={() => {
            setCelebracao(null)
            if (emDesafio) {
              voltarAoDesafio()
              return
            }
            avancar()
          }}
        />
      )}

      <ToastDeConquista titulos={conquistasNoToast} aoEsvaziar={esvaziarToast} />

      {/* Jorcard-AI (pedido do Jorge, 2027-01-01): no boss nao tem tutor —
          sem codigo o botao leva a /tutor (contrato DECISOES). A key zero o
          estado ao trocar de exercicio (a pergunta e do exercicio anterior). */}
      <BotaoJorcardAI
        key={exercicio ? exercicio.codigo : 'sem-exercicio'}
        codigoExercicio={exercicio && !exercicio.boss ? exercicio.codigo : undefined}
      />
    </div>
  )
}

export default ExercicioPage
