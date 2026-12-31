import type {
  ExecucaoResultado,
  ExercicioDto,
  Opcao,
  RespostaEnviada,
  Resultado,
} from '../../api/tipos'

/** Propriedades comuns aos componentes dos 9 tipos de exercício. */
export interface PropsDoTipo {
  exercicio: ExercicioDto
  /** Opções já embaralhadas pelo pai (os ids A–D/V–F não mudam). */
  opcoes: Opcao[]
  resposta: RespostaEnviada | null
  /** Presente só depois de verificar; usado pelo feedback e pelos estados finais. */
  resultado?: Resultado | null
  travado: boolean
  aoEscolher: (resposta: RespostaEnviada) => void

  /** O programa em escrita (começa no esqueleto; no CORRIJA, no código com bug) — só CODIGO/CORRIJA (doc 05 §4). */
  codigoFonte?: string
  aoMudarCodigo?: (codigo: string) => void
  /** POST /execucoes em andamento — só CODIGO/CORRIJA (§4.1). */
  executando?: boolean
  /** Resultado da última execução — só CODIGO/CORRIJA (§4.1). */
  execucao?: ExecucaoResultado | null
  aoExecutar?: () => void
}

/** Embaralhamento (Fisher–Yates) das opções a cada exibição. */
export function embaralhar<T>(itens: readonly T[]): T[] {
  const copia = [...itens]
  for (let i = copia.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    const atual = copia[i]
    copia[i] = copia[j]
    copia[j] = atual
  }
  return copia
}
