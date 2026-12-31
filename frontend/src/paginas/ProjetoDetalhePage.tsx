import { useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowLeft, Check, Lock, Trophy } from 'lucide-react'
import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { buscar } from '../api/cliente'
import type { ProjetoChecklist, ProjetoDetalhe, StatusProjeto } from '../api/tipos'
import BarraDeProgresso from '../componentes/BarraDeProgresso'
import Botao from '../componentes/Botao'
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

const PERGUNTAS_DO_CHECKLIST: { campo: keyof ProjetoChecklist; rotulo: string }[] = [
  { campo: 'roda', rotulo: 'O projeto roda?' },
  { campo: 'temTestes', rotulo: 'Tem testes?' },
  { campo: 'readmeExplica', rotulo: 'O README explica?' },
]

/**
 * Detalhe de um mini-projeto guiado (doc 03 §11; doc 05 §4.5 — EVOLUCAO-3
 * E3-9): passos com orientação pura (não há gabarito), marcação em ordem
 * guiada e o checklist do recrutador. O projeto é construído na máquina
 * do aluno; aqui o site guia, registra e avalia.
 */
export function ProjetoDetalhePage() {
  const { codigo } = useParams<{ codigo: string }>()
  // A chave força remontar ao trocar de projeto: o rascunho do checklist
  // nunca vaza de um projeto para o outro.
  return <DetalheDeProjeto key={codigo} codigo={codigo ?? ''} />
}

function DetalheDeProjeto({ codigo }: { codigo: string }) {
  const clienteDeConsulta = useQueryClient()
  const detalhe = useQuery({
    queryKey: ['projeto', codigo],
    queryFn: () => buscar<ProjetoDetalhe>(`/api/projetos/${codigo}`),
  })
  const [enviandoPasso, setEnviandoPasso] = useState(false)
  const [erro, setErro] = useState<string | null>(null)

  if (detalhe.isPending) {
    return (
      <div aria-busy="true" className="flex flex-col gap-4">
        <Esqueleto className="h-24 w-full" />
        <Esqueleto className="h-32 w-full" />
        <Esqueleto className="h-32 w-full" />
      </div>
    )
  }

  if (detalhe.isError) {
    return <EstadoDeErro aoTentarDeNovo={() => detalhe.refetch()} />
  }

  const projeto = detalhe.data
  const bloqueado = projeto.status === 'BLOQUEADO'
  const concluidos = projeto.passos.filter((passo) => passo.concluido).length
  const todosPassosFeitos =
    projeto.passos.length > 0 && projeto.passos.every((passo) => passo.concluido)

  async function marcarPasso(ordem: number) {
    if (enviandoPasso) return
    setEnviandoPasso(true)
    setErro(null)
    try {
      await buscar(`/api/projetos/${codigo}/passos/${ordem}`, { method: 'POST' })
      await clienteDeConsulta.invalidateQueries({ queryKey: ['projeto', codigo] })
      await clienteDeConsulta.invalidateQueries({ queryKey: ['projetos'] })
    } catch (falha) {
      setErro(falha instanceof Error ? falha.message : 'Não consegui marcar o passo.')
    } finally {
      setEnviandoPasso(false)
    }
  }

  return (
    <div className="flex flex-col gap-6">
      <header className="flex flex-col gap-2">
        <Link
          to="/projetos"
          className="inline-flex items-center gap-1 text-sm font-medium text-muted transition-colors hover:text-text"
        >
          <ArrowLeft className="size-4" aria-hidden="true" focusable="false" />
          Voltar para projetos
        </Link>
        <div className="flex flex-wrap items-center gap-2">
          <h1 className="m-0 text-2xl font-bold text-text">{projeto.titulo}</h1>
          <Chip tom={TOM_DE_STATUS[projeto.status]}>
            {ROTULO_DE_STATUS[projeto.status]}
          </Chip>
        </div>
        <p className="m-0 text-sm text-muted">
          {projeto.nivelTitulo} · {projeto.nivelCodigo}
        </p>
        <p className="m-0 text-base text-muted">{projeto.resumo}</p>
      </header>

      {bloqueado && (
        <p className="m-0 flex items-center gap-2 rounded-md border border-warning/40 bg-surface p-3 text-base text-text">
          <Lock className="size-5 shrink-0 text-warning" aria-hidden="true" focusable="false" />
          Este projeto está em um mundo ainda bloqueado: conclua o chefe do
          mundo anterior para liberar.
        </p>
      )}

      {projeto.prontoParaPortfolio && (
        <p
          role="status"
          className="m-0 flex items-center gap-2 rounded-md border border-success/40 bg-surface p-3 text-base font-semibold text-success"
        >
          <Trophy className="size-5 shrink-0" aria-hidden="true" focusable="false" />
          Projeto concluído e avaliado — pronto para o portfólio!
        </p>
      )}
      {todosPassosFeitos && !projeto.prontoParaPortfolio && (
        <p className="m-0 rounded-md border border-border bg-surface p-3 text-base text-text">
          Passos concluídos! Falta responder o checklist do recrutador abaixo
          para marcar como pronto.
        </p>
      )}

      <BarraDeProgresso
        valor={concluidos}
        max={projeto.passos.length}
        rotulo="Passos do projeto"
        texto={`${concluidos} de ${projeto.passos.length} passos concluídos`}
        versao="fina"
      />

      {erro && (
        <p
          role="alert"
          className="m-0 rounded-md border border-danger bg-surface p-3 text-base text-danger"
        >
          {erro}
        </p>
      )}

      <section aria-labelledby="titulo-passos">
        <h2 id="titulo-passos" className="text-lg font-bold text-text">
          Passos
        </h2>
        <ol className="m-0 mt-3 flex list-none flex-col gap-3 p-0">
          {projeto.passos.map((passo) => (
            <li key={passo.ordem} className="rounded-md border border-border bg-surface p-4">
              <div className="flex items-start gap-3">
                {passo.concluido ? (
                  <span
                    className="mt-0.5 flex size-6 shrink-0 items-center justify-center rounded-full bg-success/15 text-success"
                    aria-hidden="true"
                  >
                    <Check className="size-4" aria-hidden="true" focusable="false" />
                  </span>
                ) : (
                  <span
                    className="mt-0.5 flex size-6 shrink-0 items-center justify-center rounded-full border border-border bg-bg text-sm font-semibold text-muted"
                    aria-hidden="true"
                  >
                    {passo.ordem}
                  </span>
                )}
                <div className="min-w-0 flex-1">
                  <p className="m-0 text-base font-semibold text-text">
                    Passo {passo.ordem}: {passo.titulo}
                  </p>
                  <p className="mt-1 text-base text-text">{passo.instrucao}</p>
                  <p className="mt-1 text-sm text-muted">Critério: {passo.criterio}</p>
                  <div className="mt-3">
                    <Botao
                      variante={passo.concluido ? 'secundario' : 'primario'}
                      disabled={passo.concluido || bloqueado || enviandoPasso}
                      onClick={() => void marcarPasso(passo.ordem)}
                    >
                      {passo.concluido ? 'Passo concluído' : 'Marcar passo'}
                    </Botao>
                  </div>
                </div>
              </div>
            </li>
          ))}
        </ol>
      </section>

      <section
        aria-labelledby="titulo-checklist"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-checklist" className="text-lg font-bold text-text">
          Checklist do recrutador
        </h2>
        <p className="mt-1 text-sm text-muted">
          As três perguntas que um recrutador faria sobre o seu projeto:
        </p>
        <ChecklistDoRecrutador
          codigo={codigo}
          checklist={projeto.checklist}
          bloqueado={bloqueado}
        />
      </section>
    </div>
  )
}

/**
 * Rascunho local das três perguntas + botão único de salvar: o backend
 * exige as três booleanas de uma vez (corpo parcial seria 422).
 */
function ChecklistDoRecrutador({
  codigo,
  checklist,
  bloqueado,
}: {
  codigo: string
  checklist: ProjetoChecklist
  bloqueado: boolean
}) {
  const clienteDeConsulta = useQueryClient()
  const [respostas, setRespostas] = useState<ProjetoChecklist>(checklist)
  const [enviando, setEnviando] = useState(false)
  const [mensagem, setMensagem] = useState<string | null>(null)
  const [erro, setErro] = useState<string | null>(null)

  async function salvar() {
    if (enviando) return
    setEnviando(true)
    setMensagem(null)
    setErro(null)
    try {
      await buscar(`/api/projetos/${codigo}/checklist`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(respostas),
      })
      setMensagem('Checklist salvo.')
      await clienteDeConsulta.invalidateQueries({ queryKey: ['projeto', codigo] })
      await clienteDeConsulta.invalidateQueries({ queryKey: ['projetos'] })
    } catch (falha) {
      setErro(falha instanceof Error ? falha.message : 'Não consegui salvar o checklist.')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="mt-3 flex flex-col gap-3">
      <ul className="m-0 flex list-none flex-col gap-1 p-0">
        {PERGUNTAS_DO_CHECKLIST.map(({ campo, rotulo }) => (
          <li key={campo}>
            <label className="flex min-h-11 items-center gap-2 text-base text-text">
              <input
                type="checkbox"
                checked={respostas[campo]}
                disabled={bloqueado || enviando}
                onChange={(evento) =>
                  setRespostas((atual) => ({ ...atual, [campo]: evento.target.checked }))
                }
              />
              {rotulo}
            </label>
          </li>
        ))}
      </ul>
      <div>
        <Botao
          variante="secundario"
          disabled={bloqueado || enviando}
          onClick={() => void salvar()}
        >
          Salvar checklist
        </Botao>
      </div>
      {mensagem && (
        <p role="status" className="m-0 text-base font-semibold text-success">
          {mensagem}
        </p>
      )}
      {erro && (
        <p role="alert" className="m-0 text-base text-danger">
          {erro}
        </p>
      )}
    </div>
  )
}

export default ProjetoDetalhePage