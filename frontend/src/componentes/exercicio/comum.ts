import type { ExercicioDto, Opcao, RespostaEnviada, Resultado } from '../../api/tipos'

/** Propriedades comuns aos componentes dos 6 tipos de exercício. */
export interface PropsDoTipo {
  exercicio: ExercicioDto
  /** Opções já embaralhadas pelo pai (os ids A–D/V–F não mudam). */
  opcoes: Opcao[]
  resposta: RespostaEnviada | null
  /** Presente só depois de verificar; usado pelo feedback e pelos estados finais. */
  resultado?: Resultado | null
  travado: boolean
  aoEscolher: (resposta: RespostaEnviada) => void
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

/** Opção escolhida pelo id, para mostrar a resposta correta no feedback. */
export function opcaoPorId(opcoes: readonly Opcao[], id?: string): Opcao | undefined {
  return opcoes.find((opcao) => opcao.id === id)
}
