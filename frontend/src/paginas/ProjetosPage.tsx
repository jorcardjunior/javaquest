import { useQuery } from '@tanstack/react-query'
import { Lock, Trophy } from 'lucide-react'
import { Link } from 'react-router-dom'
import { buscar } from '../api/cliente'
import type { ProjetoItem, ProjetoLista, StatusProjeto } from '../api/tipos'
import Chip from '../componentes/Chip'
import EstadoDeErro from '../componentes/EstadoDeErro'
import Esqueleto from '../componentes/Esqueleto'

const ROTULO_DE_STATUS: Record<StatusProjeto, string> = {
  BLOQUEADO: 'Bloqueado',
  DISPONIVEL: 'Disponível',
  EM_ANDAMENTO: 'Em andamento',
  CONCLUIDO: 'Concluído',
}

const TOM_DE_STATUS: Record<StatusProjeto, 'neutro' | 'primario' | 'info' | 'success'> = {
  BLOQUEADO: 'neutro',
  DISPONIVEL: 'primario',
  EM_ANDAMENTO: 'info',
  CONCLUIDO: 'success',
}

interface GrupoDeMundo {
  nivelCodigo: string
  nivelTitulo: string
  projetos: ProjetoItem[]
}

/** A lista chega ordenada por mundo e código; agrupa mantendo a ordem. */
function agruparPorMundo(itens: ProjetoItem[]): GrupoDeMundo[] {
  const grupos: GrupoDeMundo[] = []
  for (const item of itens) {
    let grupo = grupos.find((g) => g.nivelCodigo === item.nivelCodigo)
    if (!grupo) {
      grupo = { nivelCodigo: item.nivelCodigo, nivelTitulo: item.nivelTitulo, projetos: [] }
      grupos.push(grupo)
    }
    grupo.projetos.push(item)
  }
  return grupos
}

/**
 * Lista de mini-projetos guiados (doc 03 §11; doc 05 §4.5 — EVOLUCAO-3
 * E3-9): um projeto por mundo, agrupado por nível. O projeto é construído
 * pelo aluno na máquina dele — o site guia, registra e avalia. Sem XP e
 * sem streak (DECISOES).
 */
export function ProjetosPage() {
  const projetos = useQuery({
    queryKey: ['projetos'],
    queryFn: () => buscar<ProjetoLista>('/api/projetos'),
  })

  if (projetos.isPending) {
    return (
      <div aria-busy="true" className="flex flex-col gap-4">
        <Esqueleto className="h-24 w-full" />
        <Esqueleto className="h-32 w-full" />
        <Esqueleto className="h-32 w-full" />
      </div>
    )
  }

  if (projetos.isError) {
    return <EstadoDeErro aoTentarDeNovo={() => projetos.refetch()} />
  }

  const grupos = agruparPorMundo(projetos.data.projetos)

  return (
    <div className="flex flex-col gap-6">
      <header>
        <h1 className="text-2xl font-bold text-text">Projetos</h1>
        <p className="mt-1 text-base text-muted">
          Mini-projetos guiados: você constrói na sua máquina, o site guia passo a
          passo e avalia com o checklist do recrutador. Aqui não tem XP — o
          portfólio é a recompensa.
        </p>
        <p className="mt-1 text-sm text-muted">
          Cada mundo libera o projeto do próximo quando o chefe dele é concluído.
        </p>
      </header>

      {grupos.length === 0 ? (
        <p className="text-base text-muted">Nenhum projeto por aqui ainda.</p>
      ) : (
        grupos.map((grupo) => (
          <section
            key={grupo.nivelCodigo}
            aria-labelledby={`mundo-${grupo.nivelCodigo}`}
          >
            <h2
              id={`mundo-${grupo.nivelCodigo}`}
              className="text-lg font-bold text-text"
            >
              {grupo.nivelTitulo}
              <span className="ml-2 text-sm font-medium text-muted">
                {grupo.nivelCodigo}
              </span>
            </h2>
            <ul className="m-0 mt-3 flex list-none flex-col gap-3 p-0">
              {grupo.projetos.map((projeto) => (
                <li key={projeto.codigo}>
                  <CartaoDeProjeto projeto={projeto} />
                </li>
              ))}
            </ul>
          </section>
        ))
      )}
    </div>
  )
}

function CartaoDeProjeto({ projeto }: { projeto: ProjetoItem }) {
  return (
    <Link
      to={`/projetos/${projeto.codigo}`}
      className="flex flex-col gap-2 rounded-md border border-border bg-surface p-4 transition-colors hover:border-muted"
    >
      <div className="flex flex-wrap items-center gap-2">
        <p className="m-0 text-base font-semibold text-text">{projeto.titulo}</p>
        <Chip
          tom={TOM_DE_STATUS[projeto.status]}
          icone={
            projeto.status === 'BLOQUEADO' ? (
              <Lock className="size-3.5" aria-hidden="true" focusable="false" />
            ) : undefined
          }
        >
          {ROTULO_DE_STATUS[projeto.status]}
        </Chip>
        {projeto.prontoParaPortfolio && (
          <Chip
            tom="success"
            icone={
              <Trophy className="size-3.5" aria-hidden="true" focusable="false" />
            }
          >
            Pronto para o portfólio
          </Chip>
        )}
      </div>
      <p className="m-0 text-sm text-muted">{projeto.resumo}</p>
      <p className="m-0 text-sm font-medium text-muted">
        {projeto.passosConcluidos} de {projeto.totalPassos} passos concluídos
      </p>
    </Link>
  )
}

export default ProjetosPage