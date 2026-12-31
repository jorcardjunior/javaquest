import { useQuery } from '@tanstack/react-query'
import { Flame, Lock, Target, Trophy } from 'lucide-react'
import { useMemo } from 'react'
import { Link } from 'react-router-dom'
import { buscar } from '../api/cliente'
import type { Perfil, ProjetoLista, Trilha } from '../api/tipos'
import BarraDeProgresso from '../componentes/BarraDeProgresso'
import Chip from '../componentes/Chip'
import EstadoDeErro from '../componentes/EstadoDeErro'
import Esqueleto from '../componentes/Esqueleto'
import MedidorDeEmpregabilidade from '../componentes/MedidorDeEmpregabilidade'

function pluralDeDias(quantidade: number): string {
  return quantidade === 1 ? 'dia' : 'dias'
}

/** Perfil do jogador: nível, streak, meta diária, estatísticas e conquistas (doc 04 §4.7). */
export function PerfilPage() {
  const perfil = useQuery({
    queryKey: ['perfil'],
    queryFn: () => buscar<Perfil>('/api/perfil'),
  })
  const trilha = useQuery({
    queryKey: ['trilha'],
    queryFn: () => buscar<Trilha>('/api/trilha'),
  })
  const projetos = useQuery({
    queryKey: ['projetos'],
    queryFn: () => buscar<ProjetoLista>('/api/projetos'),
  })

  const estatisticas = useMemo(() => {
    const modulos = (trilha.data?.niveis ?? []).flatMap((nivel) => nivel.modulos)
    const respondidos = modulos.reduce((soma, modulo) => soma + modulo.respondidos, 0)
    const acertos = modulos.reduce(
      (soma, modulo) =>
        soma + Math.round((modulo.percentualAcerto / 100) * modulo.respondidos),
      0,
    )
    const percentual = respondidos > 0 ? Math.round((acertos / respondidos) * 100) : 0
    return { respondidos, percentual }
  }, [trilha.data])

  if (perfil.isPending) {
    return (
      <div aria-busy="true" className="flex flex-col gap-4">
        <Esqueleto className="h-40 w-full" />
        <Esqueleto className="h-64 w-full" />
      </div>
    )
  }

  if (perfil.isError) {
    return <EstadoDeErro aoTentarDeNovo={() => perfil.refetch()} />
  }

  const p = perfil.data
  const progressoMeta = p.metaDiaria > 0 ? Math.min(p.respondidasHoje / p.metaDiaria, 1) : 0
  const conquistas = p.conquistas
  // Só os não bloqueados (doc 03 §11): o mundo bloqueado não é spoiler de
  // progresso — ele aparece na página Projetos com o aviso de desbloqueio.
  const liberados = (projetos.data?.projetos ?? []).filter(
    (projeto) => projeto.status !== 'BLOQUEADO',
  )

  return (
    <div className="flex flex-col gap-6">
      <header className="rounded-md border border-border bg-surface p-4">
        <h1 className="text-2xl font-bold text-text">Perfil</h1>
        <p className="mt-2 text-base text-text">
          <span className="font-semibold">{p.nome}</span> · Nível {p.nivelJogador}
        </p>
        <p className="text-sm text-muted">{p.xpTotal.toLocaleString('pt-BR')} XP no total</p>
        <div className="mt-3">
          <BarraDeProgresso
            valor={p.xpNivelAtual}
            max={p.xpProximoNivel}
            rotulo="XP do próximo nível"
            texto={`${p.xpNivelAtual} / ${p.xpProximoNivel} XP`}
            versao="grossa"
          />
        </div>
      </header>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <section
          aria-labelledby="titulo-streak"
          className="rounded-md border border-border bg-surface p-4"
        >
          <h2 id="titulo-streak" className="text-lg font-bold text-text">
            Sequência
          </h2>
          <p className="mt-3 flex items-center gap-2 text-base text-text">
            <Flame className="size-5 text-primary" aria-hidden="true" focusable="false" />
            Sequência atual: {p.streakAtual} {pluralDeDias(p.streakAtual)}
          </p>
          <p className="mt-1 flex items-center gap-2 text-base text-text">
            <Target className="size-5 text-primary" aria-hidden="true" focusable="false" />
            Desafios seguidos: {p.sequenciaDesafios} {pluralDeDias(p.sequenciaDesafios)}
          </p>
          <p className="mt-1 text-sm text-muted">
            Recorde: {p.maiorStreak} {pluralDeDias(p.maiorStreak)}
          </p>
        </section>

        <section
          aria-labelledby="titulo-meta"
          className="rounded-md border border-border bg-surface p-4"
        >
          <h2 id="titulo-meta" className="text-lg font-bold text-text">
            Meta de hoje
          </h2>
          <div
            role="progressbar"
            aria-label="Meta de hoje"
            aria-valuemin={0}
            aria-valuemax={p.metaDiaria}
            aria-valuenow={p.respondidasHoje}
            aria-valuetext={`${p.respondidasHoje} de ${p.metaDiaria} exercícios`}
            className="relative mx-auto mt-3 size-24"
          >
            <svg
              viewBox="0 0 36 36"
              className="size-24 -rotate-90"
              aria-hidden="true"
              focusable="false"
            >
              <circle
                cx="18"
                cy="18"
                r="15.9"
                fill="none"
                strokeWidth="3"
                className="stroke-surface-2"
              />
              <circle
                cx="18"
                cy="18"
                r="15.9"
                fill="none"
                strokeWidth="3"
                strokeLinecap="round"
                pathLength={100}
                strokeDasharray={`${progressoMeta * 100} 100`}
                className="stroke-primary"
              />
            </svg>
            <span className="absolute inset-0 flex items-center justify-center text-sm font-semibold text-text">
              {p.respondidasHoje}/{p.metaDiaria}
            </span>
          </div>
          <p className="mt-3 text-center text-sm text-muted">exercícios por dia</p>
        </section>
      </div>

      <section
        aria-labelledby="titulo-estatisticas"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-estatisticas" className="text-lg font-bold text-text">
          Estatísticas
        </h2>
        {trilha.isPending ? (
          <div className="mt-3" aria-busy="true">
            <Esqueleto className="h-20 w-full" />
          </div>
        ) : trilha.isError ? (
          <p className="mt-3 text-sm text-muted">Sem dados da trilha no momento.</p>
        ) : (
          <div className="mt-3 grid grid-cols-2 gap-3">
            <div className="rounded-md border border-border bg-bg p-3">
              <p className="text-sm text-muted">Exercícios respondidos</p>
              <p className="mt-1 text-2xl font-bold text-text">{estatisticas.respondidos}</p>
            </div>
            <div className="rounded-md border border-border bg-bg p-3">
              <p className="text-sm text-muted">Aproveitamento</p>
              <p className="mt-1 text-2xl font-bold text-text">
                {estatisticas.percentual}% de acerto
              </p>
            </div>
          </div>
        )}
      </section>

      <section
        aria-labelledby="titulo-projetos"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-projetos" className="text-lg font-bold text-text">
          Meus projetos
        </h2>
        {projetos.isPending ? (
          <div className="mt-3" aria-busy="true">
            <Esqueleto className="h-16 w-full" />
          </div>
        ) : projetos.isError ? (
          <p className="mt-3 text-sm text-muted">Sem dados de projetos no momento.</p>
        ) : liberados.length === 0 ? (
          <p className="mt-3 text-base text-muted">
            Nenhum projeto liberado ainda — conclua módulos da trilha para abrir
            novos mundos.
          </p>
        ) : (
          <ul className="m-0 mt-3 flex list-none flex-col gap-2 p-0">
            {liberados.map((projeto) => (
              <li key={projeto.codigo}>
                <Link
                  to={`/projetos/${projeto.codigo}`}
                  className="flex min-h-11 flex-wrap items-center gap-2 rounded-md border border-border bg-bg px-3 py-2 transition-colors hover:border-muted"
                >
                  <span className="text-base font-semibold text-text">
                    {projeto.titulo}
                  </span>
                  <span className="text-sm text-muted">{projeto.nivelTitulo}</span>
                  <span className="ml-auto text-sm text-muted">
                    {projeto.passosConcluidos}/{projeto.totalPassos} passos
                  </span>
                  {projeto.prontoParaPortfolio && (
                    <Chip tom="success">Pronto para o portfólio</Chip>
                  )}
                </Link>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section
        aria-labelledby="titulo-medidor"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-medidor" className="text-lg font-bold text-text">
          Medidor de empregabilidade
        </h2>
        <p className="mt-1 text-sm text-muted">
          O quanto a trilha já cobre do que vaga júnior de Java pede.
        </p>
        {trilha.isPending ? (
          <div className="mt-3" aria-busy="true">
            <Esqueleto className="h-20 w-full" />
          </div>
        ) : trilha.isError ? (
          <p className="mt-3 text-sm text-muted">Sem dados da trilha no momento.</p>
        ) : (
          <MedidorDeEmpregabilidade
            modulos={(trilha.data?.niveis ?? []).flatMap((nivel) => nivel.modulos)}
          />
        )}
      </section>

      <section
        aria-labelledby="titulo-conquistas"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-conquistas" className="text-lg font-bold text-text">
          Conquistas
        </h2>
        {conquistas.length === 0 ? (
          <p className="mt-3 text-base text-muted">Nenhuma conquista ainda.</p>
        ) : (
          <ul aria-label="Conquistas" className="m-0 mt-3 grid list-none grid-cols-1 gap-3 p-0 sm:grid-cols-2">
            {conquistas.map((conquista) => {
              const obtida = Boolean(conquista.obtidaEm)
              return (
                <li
                  key={conquista.codigo}
                  className={`rounded-md border p-3 ${
                    obtida ? 'border-warning/40 bg-warning/10' : 'border-border bg-bg opacity-85'
                  }`}
                >
                  <div className="flex items-start gap-3">
                    {obtida ? (
                      <Trophy
                        className="mt-0.5 size-5 shrink-0 text-warning"
                        aria-hidden="true"
                        focusable="false"
                      />
                    ) : (
                      <Lock
                        className="mt-0.5 size-5 shrink-0 text-muted"
                        aria-hidden="true"
                        focusable="false"
                      />
                    )}
                    <div className="min-w-0">
                      <p className="text-base font-semibold text-text">{conquista.titulo}</p>
                      <p className="text-sm text-muted">{conquista.descricao}</p>
                      <p
                        className={`mt-1 text-xs font-medium ${obtida ? 'text-warning' : 'text-muted'}`}
                      >
                        {obtida && conquista.obtidaEm
                          ? `Obtida em ${new Date(conquista.obtidaEm).toLocaleDateString('pt-BR')}`
                          : 'Bloqueada'}
                      </p>
                    </div>
                  </div>
                </li>
              )
            })}
          </ul>
        )}
      </section>
    </div>
  )
}

export default PerfilPage
