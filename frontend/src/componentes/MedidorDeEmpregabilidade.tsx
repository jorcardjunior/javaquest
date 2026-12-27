import { Check, Circle } from 'lucide-react'
import type { ModuloResumo } from '../api/tipos'
import BarraDeProgresso from './BarraDeProgresso'

type Props = {
  /** Todos os módulos da trilha (com status), para saber quais estão concluídos. */
  modulos: ModuloResumo[]
}

type Habilidade = {
  nome: string
  /** Códigos dos módulos que treinam a habilidade; cobre quando TODOS concluídos. */
  modulos: string[]
}

/**
 * Habilidades de vaga júnior de Java/backend (doc 03, seção 8; pesquisa de
 * `docs/PLANO-EVOLUCAO.md` seção 2) mapeadas nos módulos da trilha. Medidor
 * só de frontend (doc 03 seção 9.5): sem endpoint, sem regra de jogo.
 */
const HABILIDADES: Habilidade[] = [
  { nome: 'Lógica de programação', modulos: ['N1-M01', 'N1-M02', 'N1-M03', 'N1-M04', 'N1-M05'] },
  { nome: 'Arrays, strings e métodos', modulos: ['N1-M06', 'N1-M07', 'N1-M08', 'N1-M09'] },
  { nome: 'Orientação a objetos', modulos: ['N2-M01', 'N2-M02', 'N2-M03', 'N2-M04'] },
  { nome: 'Exceções', modulos: ['N2-M05'] },
  { nome: 'Collections e generics', modulos: ['N2-M06', 'N2-M07'] },
  { nome: 'Streams, Optional e Java moderno', modulos: ['N2-M08', 'N2-M09'] },
  { nome: 'Algoritmos e entrevistas', modulos: ['N2-M10', 'N2-M11'] },
  { nome: 'REST e Spring Boot', modulos: ['N3-M01', 'N3-M02', 'N3-M03', 'N3-M06'] },
  { nome: 'JPA e SQL', modulos: ['N3-M04', 'N3-M05'] },
  { nome: 'Testes (JUnit e Mockito)', modulos: ['N3-M07'] },
  { nome: 'Git, Maven e Clean Code', modulos: ['N3-M08', 'N3-M09', 'N3-M10'] },
  { nome: 'Docker e CI/CD', modulos: ['N4-M08'] },
]

/**
 * Medidor de empregabilidade (doc 03, seção 9.5): módulos concluídos →
 * habilidades de vaga júnior → percentual coberto. Uma habilidade está
 * coberta quando TODOS os módulos do mapeamento estão concluídos.
 */
export function MedidorDeEmpregabilidade({ modulos }: Props) {
  const concluidos = new Set(
    modulos.filter((modulo) => modulo.status === 'CONCLUIDO').map((modulo) => modulo.codigo),
  )

  const situacao = HABILIDADES.map((habilidade) => {
    const quantidade = habilidade.modulos.filter((codigo) => concluidos.has(codigo)).length
    return { ...habilidade, quantidade, coberta: quantidade === habilidade.modulos.length }
  })

  const cobertas = situacao.filter((habilidade) => habilidade.coberta).length
  const percentual = Math.round((cobertas * 100) / situacao.length)

  return (
    <div className="mt-3 flex flex-col gap-4">
      <BarraDeProgresso
        valor={cobertas}
        max={situacao.length}
        rotulo="Habilidades de vaga júnior cobertas"
        texto={`${percentual}% coberto · ${cobertas} de ${situacao.length} habilidades`}
        versao="grossa"
      />
      <ul className="m-0 flex list-none flex-col gap-2 p-0">
        {situacao.map((habilidade) => (
          <li key={habilidade.nome} className="flex items-center gap-2 text-base">
            {habilidade.coberta ? (
              <Check className="size-5 shrink-0 text-success" aria-hidden="true" focusable="false" />
            ) : (
              <Circle className="size-5 shrink-0 text-muted" aria-hidden="true" focusable="false" />
            )}
            <span className={habilidade.coberta ? 'font-medium text-text' : 'text-muted'}>
              {habilidade.nome}
            </span>
            {!habilidade.coberta && (
              <span className="ml-auto shrink-0 text-sm text-muted">
                {habilidade.quantidade}/{habilidade.modulos.length}{' '}
                {habilidade.modulos.length === 1 ? 'módulo' : 'módulos'}
              </span>
            )}
          </li>
        ))}
      </ul>
    </div>
  )
}

export default MedidorDeEmpregabilidade
