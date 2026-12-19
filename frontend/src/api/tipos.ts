export type StatusModulo = 'BLOQUEADO' | 'DISPONIVEL' | 'EM_ANDAMENTO' | 'CONCLUIDO'
export type TipoModulo = 'NORMAL' | 'BOSS'
export type TipoExercicio =
  | 'MULTIPLA_ESCOLHA'
  | 'VERDADEIRO_FALSO'
  | 'SAIDA_DO_CODIGO'
  | 'LACUNA'
  | 'ACHE_O_BUG'
  | 'ORDENAR_LINHAS'
  | 'CODIGO'

export interface ModuloResumo {
  codigo: string
  ordem: number
  tipo: TipoModulo
  titulo: string
  status: StatusModulo
  respondidos: number
  totalRegulares: number
  percentualAcerto: number
  bossLiberado: boolean
}

export interface NivelTrilha {
  codigo: string
  ordem: number
  titulo: string
  subtitulo: string
  cor: string
  faixa: string
  status: StatusModulo
  modulosConcluidos: number
  totalModulos: number
  modulos: ModuloResumo[]
}

export interface Trilha {
  niveis: NivelTrilha[]
}

export interface ModuloDetalhe {
  codigo: string
  titulo: string
  descricao: string
  status: StatusModulo
  respondidos: number
  totalRegulares: number
  percentualAcerto: number
  bossLiberado: boolean
  bossAprovado: boolean
}

export interface Opcao {
  id: string
  texto: string
}

export interface ExercicioDto {
  codigo: string
  tipo: TipoExercicio
  dificuldade: number
  boss: boolean
  enunciado: string
  codigoFonte?: string
  trecho?: string
  linguagem?: string
  opcoes?: Opcao[]
  linhas?: string[]
  dicasDisponiveis: number
  conceitos?: string[]
}

export interface Conquista {
  codigo: string
  titulo: string
  descricao: string
  icone: string
  obtidaEm?: string
}

export interface Perfil {
  nome: string
  xpTotal: number
  nivelJogador: number
  xpNivelAtual: number
  xpProximoNivel: number
  streakAtual: number
  maiorStreak: number
  metaDiaria: number
  respondidasHoje: number
  conquistas: Conquista[]
}

export interface RevisaoHoje {
  total: number
  itens: ExercicioDto[]
}

/** Item do Caderno de erros (doc 05 §4). */
export interface CadernoItem {
  exercicioCodigo: string
  moduloCodigo: string
  enunciado: string
  conceitos: string[]
  caixa: number
  proximaRevisao: string
}

/** O que o usuário enviou: a opção escolhida ou a ordem das linhas (doc 05 §4). */
export interface RespostaEnviada {
  id?: string
  ordem?: number[]
}

export interface RespostaRequest {
  resposta: RespostaEnviada
  dicasUsadas: number
  tempoMs?: number
}

/** Resultado de uma resposta, só depois que o usuário enviou (doc 05 §4). */
export interface Resultado {
  correto: boolean
  respostaCorreta?: RespostaEnviada
  explicacao: string
  saidaEsperada?: string
  codigoCorrigido?: string
  linhaDoBug?: string
  xpGanho: number
  xpTotal: number
  nivelJogador: number
  subiuDeNivel: boolean
  streakAtual: number
  conquistasNovas: Conquista[]
  moduloConcluido: boolean
  bossLiberado: boolean
  entrouNaRevisao: boolean
}

export interface Dica {
  numero: number
  texto: string
}

export interface ProblemDetail {
  type?: string
  title?: string
  status?: number
  detail?: string
}
