import { Briefcase, Flame, GraduationCap, Map, RotateCcw, Sun, User, Zap } from 'lucide-react'
import { NavLink, Outlet, useLocation } from 'react-router-dom'
import { buscar } from '../api/cliente'
import type { Perfil, RevisaoHoje } from '../api/tipos'
import Chip from '../componentes/Chip'
import { useQuery } from '@tanstack/react-query'
import BotaoJorcardAI from './BotaoJorcardAI'

const ITENS_DE_NAVEGACAO = [
  { para: '/hoje', rotulo: 'Hoje', icone: Sun },
  { para: '/', rotulo: 'Trilha', icone: Map },
  { para: '/revisao', rotulo: 'Revisão', icone: RotateCcw },
  { para: '/projetos', rotulo: 'Projetos', icone: Briefcase },
  { para: '/tutor', rotulo: 'Tutor', icone: GraduationCap },
  { para: '/perfil', rotulo: 'Perfil', icone: User },
]

export function Layout() {
  const { pathname } = useLocation()

  // Na tela de exercício a barra e a navegação ficam escondidas (doc 04 §4.2).
  if (pathname.startsWith('/modulos/')) {
    return (
      <main className="min-h-dvh bg-bg">
        <Outlet />
      </main>
    )
  }

  return <InterfacePadrao />
}

function InterfacePadrao() {
  const { pathname } = useLocation()
  const perfil = useQuery({ queryKey: ['perfil'], queryFn: () => buscar<Perfil>('/api/perfil') })
  const revisao = useQuery({
    queryKey: ['revisao', 'hoje'],
    queryFn: () => buscar<RevisaoHoje>('/api/revisao/hoje'),
  })

  const totalDeRevisao = revisao.data?.total ?? 0
  const itens = ITENS_DE_NAVEGACAO.map((item) =>
    item.para === '/revisao' && totalDeRevisao > 0
      ? { ...item, rotulo: `Revisão (${totalDeRevisao})` }
      : item,
  )

  return (
    <div className="flex min-h-screen bg-bg">
      <aside className="hidden w-60 shrink-0 border-r border-border lg:block">
        <div className="sticky top-0 flex h-screen flex-col gap-6 p-4">
          <p className="px-2 text-xl font-bold text-text">JavaQuest</p>
          <nav aria-label="Navegação principal">
            <ul className="flex flex-col gap-1">
              {itens.map(({ para, rotulo, icone: Icone }) => (
                <li key={para}>
                  <NavLink
                    to={para}
                    className={({ isActive }) =>
                      `flex min-h-11 items-center gap-3 rounded-md px-3 text-base font-medium transition-colors ${
                        isActive
                          ? 'bg-surface-2 text-primary'
                          : 'text-muted hover:bg-surface-2 hover:text-text'
                      }`
                    }
                  >
                    <Icone className="size-5" aria-hidden="true" focusable="false" />
                    {rotulo}
                  </NavLink>
                </li>
              ))}
            </ul>
          </nav>
        </div>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-10 border-b border-border bg-bg/95 backdrop-blur">
          <div className="mx-auto flex h-14 max-w-[960px] items-center justify-between gap-4 px-4 sm:px-6">
            <span className="text-lg font-bold text-text lg:hidden">JavaQuest</span>
            <span className="hidden lg:block" aria-hidden="true" />
            <div className="flex items-center gap-4 text-base">
              <span className="inline-flex items-center gap-1 font-semibold text-primary">
                <Zap className="size-4" aria-hidden="true" focusable="false" />
                <span className="sr-only">Experiência total:</span>
                {perfil.data ? perfil.data.xpTotal.toLocaleString('pt-BR') : '—'}
              </span>
              <span className="inline-flex items-center gap-1 font-semibold text-warning">
                <Flame className="size-4" aria-hidden="true" focusable="false" />
                <span className="sr-only">Dias seguidos:</span>
                {perfil.data ? perfil.data.streakAtual : '—'}
              </span>
              <Chip tom="primario">
                Nível {perfil.data ? perfil.data.nivelJogador : '—'}
              </Chip>
            </div>
          </div>
        </header>

        <main className="flex-1 px-4 pb-24 pt-6 sm:px-6 lg:pb-10">
          <div className="mx-auto w-full max-w-[960px]">
            <Outlet />
          </div>
        </main>
      </div>

      <nav
        aria-label="Navegação principal"
        className="fixed inset-x-0 bottom-0 z-10 border-t border-border bg-bg lg:hidden"
      >
        <ul className="mx-auto flex max-w-[960px]">
          {itens.map(({ para, rotulo, icone: Icone }) => (
            <li key={para} className="flex-1">
              <NavLink
                to={para}
                className={({ isActive }) =>
                  `flex min-h-14 flex-col items-center justify-center gap-0.5 px-2 text-sm font-medium transition-colors ${
                    isActive ? 'text-primary' : 'text-muted'
                  }`
                }
              >
                <Icone className="size-5" aria-hidden="true" focusable="false" />
                {rotulo}
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>

      {/* Jorcard-AI (pedido do Jorge, 2027-01-01): some na propria pagina /tutor
          e na /revisao — lá a página monta o botão com o código do exercício
          em revisão (DECISOES 2027-01-01). */}
      {pathname !== '/tutor' && !pathname.startsWith('/revisao') && <BotaoJorcardAI />}
    </div>
  )
}

export default Layout
