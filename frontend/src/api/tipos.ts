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
  | 'DIAGNOSTICO'
  | 'CORRIJA'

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
  /** Onde o conteúdo aparece em vaga real (doc 03 §9.3); ausente quando o módulo não declara. */
  contextoMercado?: string | null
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
  /** Esqueleto para o usuário completar (CODIGO — doc 05 §4). */
  esqueleto?: string
  /** Etapas do algoritmo para o aluno ordenar antes de codar (CODIGO — E3-4, sem correção). */
  etapas?: string[]
  /** Pilha de execução real do código com bug (DIAGNOSTICO — E3-5, doc 05 §4). */
  pilha?: string
  /** Traço passo a passo do SAIDA_DO_CODIGO (E3-6, doc 05 §4, sem correção). */
  rastreio?: PassoRastreio[]
  /** Casos visíveis do exercício CODIGO/CORRIJA (entrada → saída esperada). */
  casosVisiveis?: CasoVisivel[]
}

/** Um passo do traço de SAIDA_DO_CODIGO (doc 05 §4 — EVOLUCAO-3 E3-6). */
export interface PassoRastreio {
  /** Linha (1-based) do `codigoFonte` executada no passo. */
  linha: number
  /** O que aconteceu no passo. */
  explicacao: string
  /** Valores das variáveis em escopo depois de a linha executar. */
  estado: EstadoVariavel[]
  /** Tudo que foi impresso até o passo (string vazia vale). */
  saidaAcumulada: string
}

/** Valor de uma variável em um passo do traço. */
export interface EstadoVariavel {
  variavel: string
  valor: string
}

/** Caso de teste visível (doc 05 §4): `entrada` vai no stdin, `saidaEsperada` sai no stdout. */
export interface CasoVisivel {
  entrada: string
  saidaEsperada: string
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
  /** Dias consecutivos com acerto no desafio do dia (E3-7, doc 05 §4.3). */
  sequenciaDesafios: number
  conquistas: Conquista[]
}

export interface RevisaoHoje {
  total: number
  itens: ExercicioDto[]
}

/**
 * Desafio do dia (doc 05 §4.3 — EVOLUCAO-3 E3-7): o problema de síntese de
 * hoje, o status de hoje e a sequência de desafios. A resposta nunca vem
 * aqui (R9): só sai pelo POST de respostas depois de responder.
 */
export interface DesafioDoDia {
  exercicio: ExercicioDto
  moduloCodigo: string
  respondidoHoje: boolean
  acertouHoje: boolean
  sequenciaDesafios: number
}

/**
 * Cartão de teoria na dose de hoje (doc 05 §4). A resposta nunca vem aqui
 * (R9): só é revelada no `CartaoResultado`, depois da declaração.
 */
export interface CartaoHoje {
  codigo: string
  moduloCodigo: string
  pergunta: string
  conceitos: string[]
  novo: boolean
  caixa?: number | null
  proximaRevisao?: string | null
}

export interface CartoesHoje {
  total: number
  itens: CartaoHoje[]
}

/** Resultado da autoavaliação (doc 05 §4): a resposta aparece só aqui. */
export interface CartaoResultado {
  codigo: string
  correto: boolean
  resposta: string
  caixa: number
  dominado: boolean
  proximaRevisao?: string | null
  streakAtual: number
}

/** Resumo semanal (doc 05 §4): últimos 7 dias (inclusive hoje) vs os 7 anteriores. */
export interface RecapSemanal {
  inicio: string
  fim: string
  respondidas: number
  acertos: number
  percentualAcerto?: number | null
  porModulo: RecapPorModulo[]
  destaqueForte?: RecapDestaque | null
  destaqueFraco?: RecapDestaque | null
  anterior: RecapPeriodoAnterior
}

export interface RecapPorModulo {
  codigo: string
  titulo: string
  respondidas: number
  acertos: number
  percentual: number
}

export interface RecapDestaque {
  codigo: string
  titulo: string
  percentual?: number | null
}

export interface RecapPeriodoAnterior {
  respondidas: number
  percentualAcerto?: number | null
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

/** Autoexplicação após erro (doc 05 §4.2 — EVOLUCAO-3 E3-3): pelo menos um entre opcao/texto. */
export interface AutoexplicacaoRequest {
  /** Código curto do raciocínio escolhido (≤ 64 caracteres). */
  opcao?: string
  /** Texto livre (≤ 2000 caracteres). */
  texto?: string
}

export interface RespostaRequest {
  /** A resposta (id/ordem); ausente para CODIGO, que envia `codigoFonte`. */
  resposta?: RespostaEnviada
  dicasUsadas: number
  tempoMs?: number
  /** O programa do usuário (CODIGO: 1 a 10000 caracteres — doc 05 §4). */
  codigoFonte?: string
  /** Confiança declarada antes do "Verificar" (1 a 3 — doc 05 §4.2, EVOLUCAO-3 E3-2). */
  confianca?: number
}

/** Resultado de um caso (doc 05 §4.1): caso oculto traz só numero/passou (+mensagem ao falhar). */
export interface ResultadoCaso {
  numero: number
  passou: boolean
  entrada?: string
  saidaEsperada?: string
  saidaUsuario?: string
  tempoMs?: number
  memoriaKb?: number
  mensagem?: string
}

/** Resposta de `POST /execucoes` (doc 05 §4.1): roda o código só nos casos visíveis. */
export interface ExecucaoResultado {
  compilou: boolean
  erroCompilacao?: string
  resultados: ResultadoCaso[]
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
  /** Resultado por caso (CODIGO — todos os casos; ocultos só com numero/passou). */
  resultadosPorCaso?: ResultadoCaso[]
  /** Solução de referência (CODIGO — só depois de responder, R9). */
  codigoReferencia?: string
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

/** Quem respondeu o tutor (doc 05 §4.4 — EVOLUCAO-3 E3-8). */
export type TutorModo = 'OFFLINE' | 'IA'

/**
 * Resposta do tutor (doc 05 §4.4): 1 a 3 mensagens. "Travei" traz perguntas
 * socráticas; "explique este erro" traz a explicação do engano. Nunca traz a
 * resposta antes de o usuário responder (R9).
 */
export interface TutorDto {
  modo: TutorModo
  mensagens: string[]
}

/** "Travei" (doc 05 §4.4): `mensagem` opcional, ≤ 500 caracteres. */
export interface TraveiRequest {
  codigoExercicio: string
  mensagem?: string
}

/** "Explique este erro" (doc 05 §4.4): `respostaEnviada` opcional, ≤ 2000. */
export interface ExplicarErroRequest {
  codigoExercicio: string
  respostaEnviada?: string
}

/**
 * "Minha IA" — configuração de IA por pessoa (doc 05 §4.4 — aba Tutor,
 * pedido do Jorge, 2026-12-31). A chave nunca volta (write-only): só sai se
 * existe (`chaveConfigurada`). `globalConfigurada` = o `.env` do site tem IA
 * (URL + modelo). Prioridade no tutor: IA da pessoa > `.env` > offline.
 */
export interface ConfiguracaoIa {
  apiUrl: string | null
  modelo: string | null
  chaveConfigurada: boolean
  globalConfigurada: boolean
}

/** Corpo do PUT /api/tutor/configuracao: `apiKey` vazia mantém a chave atual. */
export interface ConfiguracaoIaRequest {
  apiUrl: string
  modelo: string
  apiKey?: string
}

/** Status de um mini-projeto guiado (doc 05 §4.5 — EVOLUCAO-3 E3-9). */
export type StatusProjeto = 'BLOQUEADO' | 'DISPONIVEL' | 'EM_ANDAMENTO' | 'CONCLUIDO'

/** Projeto na lista chapa (o frontend agrupa por mundo). */
export interface ProjetoItem {
  codigo: string
  nivelCodigo: string
  nivelTitulo: string
  titulo: string
  resumo: string
  status: StatusProjeto
  totalPassos: number
  passosConcluidos: number
  prontoParaPortfolio: boolean
}

/** Resposta de `GET /api/projetos` (doc 05 §4.5). */
export interface ProjetoLista {
  projetos: ProjetoItem[]
}

/** Um passo do projeto (orientação pura — não há gabarito). */
export interface ProjetoPasso {
  ordem: number
  titulo: string
  instrucao: string
  criterio: string
  concluido: boolean
}

/** Checklist do recrutador (doc 03 §11): roda? tem teste? README explica? */
export interface ProjetoChecklist {
  roda: boolean
  temTestes: boolean
  readmeExplica: boolean
}

/** Resposta de `GET /api/projetos/{codigo}` (doc 05 §4.5). */
export interface ProjetoDetalhe {
  codigo: string
  nivelCodigo: string
  nivelTitulo: string
  titulo: string
  resumo: string
  status: StatusProjeto
  passos: ProjetoPasso[]
  checklist: ProjetoChecklist
  prontoParaPortfolio: boolean
}

/** Resposta das mutações: marcar passo ou responder o checklist (doc 05 §4.5). */
export interface ProjetoProgresso {
  codigo: string
  status: StatusProjeto
  totalPassos: number
  passosConcluidos: number
  concluido: boolean
  checklist: ProjetoChecklist
  prontoParaPortfolio: boolean
}
