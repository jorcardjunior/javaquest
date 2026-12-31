import type { TipoExercicio } from '../../api/tipos'

export const ROTULOS_DE_TIPO: Record<TipoExercicio, string> = {
  MULTIPLA_ESCOLHA: 'Múltipla escolha',
  VERDADEIRO_FALSO: 'Verdadeiro ou falso',
  SAIDA_DO_CODIGO: 'Saída do código',
  LACUNA: 'Lacuna',
  ACHE_O_BUG: 'Ache o bug',
  ORDENAR_LINHAS: 'Ordenar linhas',
  CODIGO: 'Escreva o código',
  DIAGNOSTICO: 'Diagnóstico do erro',
  CORRIJA: 'Corrija o código',
}

/** Tipos em que a página renderiza o código (os demais componentes já o mostram). */
export const TIPO_SEM_CODIGO_PROPRIO: TipoExercicio[] = ['MULTIPLA_ESCOLHA', 'VERDADEIRO_FALSO']
