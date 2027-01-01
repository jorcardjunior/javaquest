import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { lazy, Suspense } from 'react'
import { BrowserRouter, Link, Route, Routes } from 'react-router-dom'
import Layout from './layout/Layout'
import { ChatTutorProvider } from './layout/ChatTutorProvider'

const HojePage = lazy(() => import('./paginas/HojePage'))
const TrilhaPage = lazy(() => import('./paginas/TrilhaPage'))
const RevisaoPage = lazy(() => import('./paginas/RevisaoPage'))
const ProjetosPage = lazy(() => import('./paginas/ProjetosPage'))
const ProjetoDetalhePage = lazy(() => import('./paginas/ProjetoDetalhePage'))
const TutorPage = lazy(() => import('./paginas/TutorPage'))
const PerfilPage = lazy(() => import('./paginas/PerfilPage'))
const ExercicioPage = lazy(() => import('./paginas/ExercicioPage'))

const clienteDeConsulta = new QueryClient({
  defaultOptions: { queries: { retry: 1, staleTime: 30_000 } },
})

function PaginaNaoEncontrada({ titulo }: { titulo: string }) {
  return (
    <section className="flex min-h-48 flex-col items-center justify-center gap-2 text-center">
      <h1 className="text-2xl font-bold text-text">{titulo}</h1>
      <p className="text-base text-muted">
        O endereço que você abriu não existe. Volte pela Trilha e continue de onde parou.
      </p>
      <Link
        to="/"
        className="mt-2 inline-flex min-h-11 items-center rounded-md border border-border bg-surface px-4 text-base font-semibold text-primary transition-colors hover:bg-surface-2"
      >
        Ir para a Trilha
      </Link>
    </section>
  )
}

function Carregando() {
  return (
    <div className="flex min-h-48 items-center justify-center" role="status">
      <p className="text-base text-muted">Carregando…</p>
    </div>
  )
}

function App() {
  return (
    <QueryClientProvider client={clienteDeConsulta}>
      <BrowserRouter>
        <ChatTutorProvider>
        <Routes>
          <Route element={<Layout />}>
            <Route
              path="/hoje"
              element={
                <Suspense fallback={<Carregando />}>
                  <HojePage />
                </Suspense>
              }
            />
            <Route
              path="/"
              element={
                <Suspense fallback={<Carregando />}>
                  <TrilhaPage />
                </Suspense>
              }
            />
            <Route
              path="/revisao"
              element={
                <Suspense fallback={<Carregando />}>
                  <RevisaoPage />
                </Suspense>
              }
            />
            <Route
              path="/projetos"
              element={
                <Suspense fallback={<Carregando />}>
                  <ProjetosPage />
                </Suspense>
              }
            />
            <Route
              path="/projetos/:codigo"
              element={
                <Suspense fallback={<Carregando />}>
                  <ProjetoDetalhePage />
                </Suspense>
              }
            />
            <Route
              path="/tutor"
              element={
                <Suspense fallback={<Carregando />}>
                  <TutorPage />
                </Suspense>
              }
            />
            <Route
              path="/perfil"
              element={
                <Suspense fallback={<Carregando />}>
                  <PerfilPage />
                </Suspense>
              }
            />
            <Route
              path="/modulos/:codigo"
              element={
                <Suspense fallback={<Carregando />}>
                  <ExercicioPage />
                </Suspense>
              }
            />
            <Route path="*" element={<PaginaNaoEncontrada titulo="Página não encontrada" />} />
          </Route>
        </Routes>
        </ChatTutorProvider>
      </BrowserRouter>
    </QueryClientProvider>
  )
}

export default App
