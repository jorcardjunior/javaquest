import { useQuery } from '@tanstack/react-query'
import { Briefcase, Lock, Swords, X } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { buscar } from '../api/cliente'
import type { ModuloDetalhe, NivelTrilha, StatusModulo, Trilha } from '../api/tipos'
import BarraDeProgresso from '../componentes/BarraDeProgresso'
import Botao from '../componentes/Botao'
import Chip from '../componentes/Chip'
import Esqueleto from '../componentes/Esqueleto'
import EstadoDeErro from '../componentes/EstadoDeErro'
import EstadoVazio from '../componentes/EstadoVazio'
import NoDaTrilha, { type EstadoDoNo, type NivelDaTrilha } from '../componentes/NoDaTrilha'

const ESTADOS: Record<StatusModulo, EstadoDoNo> = {
  BLOQUEADO: 'bloqueado',
  DISPONIVEL: 'disponivel',
  EM_ANDAMENTO: 'em_andamento',
  CONCLUIDO: 'concluido',
}

const NIVEIS: Record<string, NivelDaTrilha> = {
  N1: 'n1',
  N2: 'n2',
  N3: 'n3',
  N4: 'n4',
  N5: 'n5',
}

const CORES: Record<string, string> = {
  N1: 'bg-n1',
  N2: 'bg-n2',
  N3: 'bg-n3',
  N4: 'bg-n4',
  N5: 'bg-n5',
}

const TEXTOS: Record<string, string> = {
  N1: 'text-n1',
  N2: 'text-n2',
  N3: 'text-n3',
  N4: 'text-n4',
  N5: 'text-n5',
}

export function TrilhaPage() {
  const consulta = useQuery({
    queryKey: ['trilha'],
    queryFn: () => buscar<Trilha>('/api/trilha'),
  })
  const [moduloAberto, setModuloAberto] = useState<string | null>(null)

  if (consulta.isPending) {
    return (
      <div aria-busy="true" className="flex flex-col gap-4">
        <p className="text-base text-muted">Carregando sua trilha...</p>
        <Esqueleto className="h-40 w-full" />
        <Esqueleto className="h-40 w-full" />
      </div>
    )
  }

  if (consulta.isError) {
    return (
      <EstadoDeErro aoTentarDeNovo={() => consulta.refetch()} />
    )
  }

  const niveis = consulta.data.niveis
  if (niveis.length === 0) {
    return (
      <EstadoVazio
        titulo="Sua trilha está vazia"
        mensagem="Nenhum nível foi importado ainda."
      />
    )
  }

  return (
    <div className="flex flex-col gap-6">
      {niveis.map((nivel, indice) => (
        <Mundo
          key={nivel.codigo}
          nivel={nivel}
          requisito={nivel.status === 'BLOQUEADO' ? requisitoDoNivel(niveis, indice) : undefined}
          aoAbrir={setModuloAberto}
        />
      ))}
      {moduloAberto && (
        <FolhaDoModulo
          codigo={moduloAberto}
          niveis={niveis}
          aoFechar={() => setModuloAberto(null)}
        />
      )}
    </div>
  )
}

function requisitoDoNivel(niveis: NivelTrilha[], indice: number): string {
  const anterior = niveis[indice - 1]
  if (!anterior) {
    return 'Conclua o nível anterior para liberar.'
  }
  const chefe = anterior.modulos.find((modulo) => modulo.tipo === 'BOSS')
  return chefe
    ? `Conclua ${chefe.titulo} para liberar.`
    : `Conclua ${anterior.titulo} para liberar.`
}

function Mundo({
  nivel,
  requisito,
  aoAbrir,
}: {
  nivel: NivelTrilha
  requisito?: string
  aoAbrir: (codigo: string) => void
}) {
  const bloqueado = nivel.status === 'BLOQUEADO'
  const corDoNivel = NIVEIS[nivel.codigo] ?? 'n1'

  return (
    <section
      aria-labelledby={`mundo-${nivel.codigo}`}
      className={`rounded-md border border-border bg-surface p-4 ${bloqueado ? 'opacity-85' : ''}`}
    >
      <p className={`text-sm font-semibold uppercase ${TEXTOS[nivel.codigo] ?? 'text-muted'}`}>
        Mundo {nivel.ordem} · {nivel.faixa}
      </p>
      <h2 id={`mundo-${nivel.codigo}`} className="text-xl font-bold text-text">
        {nivel.titulo}
      </h2>

      <div className="mt-3">
        <BarraDeProgresso
          valor={nivel.modulosConcluidos}
          max={nivel.totalModulos}
          rotulo={`Módulos concluídos no mundo ${nivel.ordem}`}
          texto={`${nivel.modulosConcluidos} de ${nivel.totalModulos} módulos`}
          versao="grossa"
          cor={CORES[nivel.codigo] ?? 'bg-primary'}
        />
      </div>

      {requisito && (
        <p className="mt-3 flex items-center gap-2 text-sm text-warning">
          <Lock className="size-4 shrink-0" aria-hidden="true" focusable="false" />
          {requisito}
        </p>
      )}

      <ol className="mt-4 flex flex-col gap-2">
        {nivel.modulos.map((modulo, indice) => (
          <li key={modulo.codigo} className={indice % 2 === 1 ? 'ml-12 self-start' : 'self-start'}>
            <NoDaTrilha
              codigo={curto(modulo.codigo)}
              estado={ESTADOS[modulo.status]}
              nivel={corDoNivel}
              boss={modulo.tipo === 'BOSS'}
              progresso={modulo.percentualAcerto}
              aoClicar={() => aoAbrir(modulo.codigo)}
            />
          </li>
        ))}
      </ol>
    </section>
  )
}

function curto(codigo: string): string {
  return codigo.split('-').slice(1).join('-') || codigo
}

function FolhaDoModulo({
  codigo,
  niveis,
  aoFechar,
}: {
  codigo: string
  niveis: NivelTrilha[]
  aoFechar: () => void
}) {
  const navigate = useNavigate()
  const consulta = useQuery({
    queryKey: ['modulo', codigo],
    queryFn: () => buscar<ModuloDetalhe>(`/api/modulos/${codigo}`),
  })

  const indiceNivel = niveis.findIndex((nivel) =>
    nivel.modulos.some((modulo) => modulo.codigo === codigo),
  )
  const nivel = indiceNivel >= 0 ? niveis[indiceNivel] : undefined
  const modulos = nivel?.modulos ?? []
  const indiceModulo = modulos.findIndex((modulo) => modulo.codigo === codigo)
  const modulo = indiceModulo >= 0 ? modulos[indiceModulo] : undefined
  const anterior = indiceModulo > 0 ? modulos[indiceModulo - 1] : undefined
  const requisito =
    modulo?.status === 'BLOQUEADO'
      ? anterior
        ? `Conclua ${anterior.titulo} para liberar.`
        : requisitoDoNivel(niveis, indiceNivel)
      : undefined

  // Diálogo acessível (doc 04 seção 6): o foco entra na folha ao abrir,
  // Tab/Shift+Tab circulam só dentro dela, Escape fecha e, ao fechar, o
  // foco volta para o nó que abriu a folha.
  const folha = useRef<HTMLDivElement>(null)
  useEffect(() => {
    const quemAbriu = document.activeElement as HTMLElement | null

    function aoPressionar(evento: KeyboardEvent) {
      if (evento.key === 'Escape') {
        aoFechar()
        return
      }
      if (evento.key !== 'Tab' || !folha.current) return

      const focaveis = Array.from(
        folha.current.querySelectorAll<HTMLElement>(
          'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])',
        ),
      ).filter((elemento) => !elemento.hasAttribute('disabled'))
      if (focaveis.length === 0) return

      const primeiro = focaveis[0]
      const ultimo = focaveis[focaveis.length - 1]
      const ativo = document.activeElement
      const dentroDaFolha = ativo instanceof HTMLElement && folha.current.contains(ativo)

      if (evento.shiftKey) {
        if (!dentroDaFolha || ativo === primeiro) {
          evento.preventDefault()
          ultimo.focus()
        }
      } else if (!dentroDaFolha || ativo === ultimo) {
        evento.preventDefault()
        primeiro.focus()
      }
    }

    folha.current?.focus()
    window.addEventListener('keydown', aoPressionar)
    return () => {
      window.removeEventListener('keydown', aoPressionar)
      quemAbriu?.focus()
    }
  }, [aoFechar])

  const detalhe = consulta.data

  return (
    <div
      className="fixed inset-0 z-20 flex items-end justify-center bg-black/60 sm:items-center sm:p-4"
      onClick={aoFechar}
    >
      <div
        ref={folha}
        role="dialog"
        tabIndex={-1}
        aria-modal="true"
        aria-labelledby="titulo-da-folha"
        onClick={(evento) => evento.stopPropagation()}
        className="max-h-[85vh] w-full max-w-lg overflow-y-auto rounded-t-lg border border-border bg-surface p-4 shadow-float sm:rounded-lg"
      >
        <div className="flex items-start justify-between gap-3">
          <div>
            <p className="text-sm font-semibold uppercase text-muted">{codigo}</p>
            <h2 id="titulo-da-folha" className="text-xl font-bold text-text">
              {detalhe ? detalhe.titulo : 'Carregando...'}
            </h2>
          </div>
          <Botao variante="fantasma" onClick={aoFechar} aria-label="Fechar">
            <X className="size-5" aria-hidden="true" focusable="false" />
          </Botao>
        </div>

        {consulta.isPending && <Esqueleto className="mt-4 h-24 w-full" />}
        {consulta.isError && <EstadoDeErro aoTentarDeNovo={() => consulta.refetch()} />}

        {requisito && (
          <p className="mt-4 flex items-center gap-2 text-sm text-warning">
            <Lock className="size-4 shrink-0" aria-hidden="true" focusable="false" />
            {requisito}
          </p>
        )}

        {detalhe && (
          <div className="mt-4 flex flex-col gap-4">
            <div>
              <p className="text-sm font-semibold uppercase text-muted">Tópicos</p>
              <p className="mt-1 text-base text-muted">{detalhe.descricao}</p>
            </div>

            {detalhe.contextoMercado && (
              <div className="rounded-md border border-info/40 bg-info/10 p-3">
                <p className="flex items-center gap-2 text-sm font-semibold uppercase text-info">
                  <Briefcase className="size-4 shrink-0" aria-hidden="true" focusable="false" />
                  Contexto de mercado
                </p>
                <p className="mt-1 text-base text-text">{detalhe.contextoMercado}</p>
              </div>
            )}

            <BarraDeProgresso
              valor={detalhe.respondidos}
              max={detalhe.totalRegulares}
              rotulo="Exercícios respondidos"
              texto={`${detalhe.respondidos} de ${detalhe.totalRegulares} exercícios · ${detalhe.percentualAcerto}% de acerto`}
              versao="grossa"
            />

            <div className="flex flex-wrap items-center gap-2">
              <Chip tom={detalhe.status === 'CONCLUIDO' ? 'success' : 'neutro'}>
                {rotuloDoStatus(detalhe.status)}
              </Chip>
              {detalhe.bossLiberado && !detalhe.bossAprovado && (
                <Chip tom="warning">
                  <Swords className="size-4" aria-hidden="true" focusable="false" />
                  Chefe liberado
                </Chip>
              )}
            </div>

            <div className="flex flex-wrap gap-2">
              {!requisito && (
                <Botao onClick={() => navigate(`/modulos/${codigo}`)}>
                  {detalhe.respondidos > 0 ? 'Continuar' : 'Começar'}
                </Botao>
              )}
              {detalhe.bossLiberado && !detalhe.bossAprovado && (
                <Botao variante="secundario" onClick={() => navigate(`/modulos/${codigo}?fase=BOSS`)}>
                  Enfrentar o chefe
                </Botao>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  )
}

function rotuloDoStatus(status: StatusModulo): string {
  const rotulos: Record<StatusModulo, string> = {
    BLOQUEADO: 'Bloqueado',
    DISPONIVEL: 'Disponível',
    EM_ANDAMENTO: 'Em andamento',
    CONCLUIDO: 'Concluído',
  }
  return rotulos[status]
}

export default TrilhaPage
