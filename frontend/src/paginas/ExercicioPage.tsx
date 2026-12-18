import { useQuery } from '@tanstack/react-query'
import { Lightbulb, X, Zap } from 'lucide-react'
import { useCallback, useEffect, useRef, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { buscar, buscarOpcional } from '../api/cliente'
import type { ErroDeApi } from '../api/cliente'
import type {
  Dica,
  ExercicioDto,
  ModuloDetalhe,
  Opcao,
  RespostaEnviada,
  RespostaRequest,
  Resultado,
  TipoExercicio,
} from '../api/tipos'
import BarraDeProgresso from '../componentes/BarraDeProgresso'
import BlocoDeCodigo from '../componentes/BlocoDeCodigo'
import Botao from '../componentes/Botao'
import Chip from '../componentes/Chip'
import EstadoDeErro from '../componentes/EstadoDeErro'
import Esqueleto from '../componentes/Esqueleto'
import AcheOBug from '../componentes/exercicio/AcheOBug'
import Lacuna from '../componentes/exercicio/Lacuna'
import MultiplaEscolha from '../componentes/exercicio/MultiplaEscolha'
import OrdenarLinhas from '../componentes/exercicio/OrdenarLinhas'
import PainelDeFeedback from '../componentes/exercicio/PainelDeFeedback'
import ResumoDaSessao from '../componentes/exercicio/ResumoDaSessao'
import SaidaDoCodigo from '../componentes/exercicio/SaidaDoCodigo'
import VerdadeiroFalso from '../componentes/exercicio/VerdadeiroFalso'
import { embaralhar } from '../componentes/exercicio/comum'
import type { PropsDoTipo } from '../componentes/exercicio/comum'

const ROTULOS_DE_TIPO: Record<TipoExercicio, string> = {
  MULTIPLA_ESCOLHA: 'Múltipla escolha',
  VERDADEIRO_FALSO: 'Verdadeiro ou falso',
  SAIDA_DO_CODIGO: 'Saída do código',
  LACUNA: 'Lacuna',
  ACHE_O_BUG: 'Ache o bug',
  ORDENAR_LINHAS: 'Ordenar linhas',
  CODIGO: 'Código',
}

const LIMITE_DE_SESSAO = 10

/** Tipos em que a página renderiza o código (os demais componentes já o mostram). */
const TIPO_SEM_CODIGO_PROPRIO: TipoExercicio[] = ['MULTIPLA_ESCOLHA', 'VERDADEIRO_FALSO']

function ConteudoDoExercicio(props: PropsDoTipo) {
  switch (props.exercicio.tipo) {
    case 'MULTIPLA_ESCOLHA':
      return <MultiplaEscolha {...props} />
    case 'VERDADEIRO_FALSO':
      return <VerdadeiroFalso {...props} />
    case 'SAIDA_DO_CODIGO':
      return <SaidaDoCodigo {...props} />
    case 'LACUNA':
      return <Lacuna {...props} />
    case 'ACHE_O_BUG':
      return <AcheOBug {...props} />
    case 'ORDENAR_LINHAS':
      return <OrdenarLinhas {...props} />
    default:
      return <MultiplaEscolha {...props} />
  }
}

function DialogoSaida({
  aoConfirmar,
  aoCancelar,
}: {
  aoConfirmar: () => void
  aoCancelar: () => void
}) {
  const primeiroBotao = useRef<HTMLButtonElement>(null)
  useEffect(() => {
    primeiroBotao.current?.focus()
  }, [])

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-bg/80 p-4">
      <div
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="titulo-saida"
        aria-describedby="texto-saida"
        className="w-full max-w-sm rounded-md border border-border bg-surface p-5 shadow-float"
      >
        <h2 id="titulo-saida" className="text-lg font-bold text-text">
          Sair da sessão?
        </h2>
        <p id="texto-saida" className="mt-2 text-sm text-muted">
          O progresso das respostas já feitas fica salvo.
        </p>
        <div className="mt-5 flex justify-end gap-3">
          <Botao ref={primeiroBotao} variante="secundario" onClick={aoCancelar}>
            Continuar aqui
          </Botao>
          <Botao variante="perigo" onClick={aoConfirmar}>
            Sair
          </Botao>
        </div>
      </div>
    </div>
  )
}

export function ExercicioPage() {
  const { codigo: codigoModulo = '' } = useParams<{ codigo: string }>()
  const navigate = useNavigate()

  const modulo = useQuery({
    queryKey: ['modulo', codigoModulo],
    queryFn: () => buscar<ModuloDetalhe>(`/api/modulos/${codigoModulo}`),
  })
  const limite = Math.min(LIMITE_DE_SESSAO, modulo.data?.totalRegulares ?? LIMITE_DE_SESSAO)

  const [exercicio, setExercicio] = useState<ExercicioDto | null>(null)
  const [opcoes, setOpcoes] = useState<Opcao[]>([])
  const [resposta, setResposta] = useState<RespostaEnviada | null>(null)
  const [resultado, setResultado] = useState<Resultado | null>(null)
  const [dicas, setDicas] = useState<Dica[]>([])
  const [dicaEmAndamento, setDicaEmAndamento] = useState(false)
  const [verificando, setVerificando] = useState(false)
  const [carregando, setCarregando] = useState(true)
  const [erroDeCarga, setErroDeCarga] = useState<ErroDeApi | null>(null)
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

  const [rodada, setRodada] = useState(0)
  const inicioDaSessao = useRef(0)
  const inicioDoExercicio = useRef(0)

  const travado = resultado !== null

  useEffect(() => {
    let ativo = true
    if (inicioDaSessao.current === 0) inicioDaSessao.current = Date.now()
    buscarOpcional<ExercicioDto>(`/api/modulos/${codigoModulo}/proximo`)
      .then((proximo) => {
        if (!ativo) return
        if (!proximo) {
          setTempoDaSessao(Date.now() - inicioDaSessao.current)
          setExercicio(null)
          setConcluida(true)
          setCarregando(false)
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
        setDicas([])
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
  }, [codigoModulo, rodada])

  const verificar = useCallback(async () => {
    if (!exercicio || !resposta || resultado || verificando) return
    setVerificando(true)
    setAvisoDeAcao(null)
    try {
      const pedido: RespostaRequest = {
        resposta,
        dicasUsadas: dicas.length,
        tempoMs: Date.now() - inicioDoExercicio.current,
      }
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
    } catch (erro) {
      setAvisoDeAcao(erro instanceof Error ? erro.message : 'Não consegui enviar a resposta.')
    } finally {
      setVerificando(false)
    }
  }, [exercicio, resposta, resultado, verificando, dicas.length])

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

  const continuar = useCallback(() => {
    setCarregando(true)
    setRodada((valor) => valor + 1)
  }, [])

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
      if (evento.key === 'Enter' && !emBotao && resposta) {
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
    resultado,
    resposta,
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
    setCarregando(true)
    setRodada((valor) => valor + 1)
  }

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
          aoProximaSessao={reiniciarSessao}
          aoVoltarATrilha={() => navigate('/')}
        />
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
        <div className="min-w-0 flex-1">
          <BarraDeProgresso
            valor={respondidos}
            max={limite}
            rotulo="Progresso da sessão"
            versao="fina"
          />
        </div>
        <span className="shrink-0 text-sm font-semibold text-text">
          {respondidos}/{limite}
        </span>
        <span className="inline-flex shrink-0 items-center gap-1 text-sm font-semibold text-primary">
          <Zap className="size-4" aria-hidden="true" focusable="false" />
          <span className="sr-only">XP da sessão:</span>+{xpDaSessao} XP
        </span>
      </header>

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
            travado={travado}
            aoEscolher={escolher}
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
              <Botao
                onClick={() => void verificar()}
                disabled={!resposta}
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
          aoConfirmar={() => navigate('/')}
          aoCancelar={() => setConfirmarSaida(false)}
        />
      )}
    </div>
  )
}

export default ExercicioPage
