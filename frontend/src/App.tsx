import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { lazy, Suspense } from 'react'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import Layout from './layout/Layout'

const HojePage = lazy(() => import('./paginas/HojePage'))
const TrilhaPage = lazy(() => import('./paginas/TrilhaPage'))
const RevisaoPage = lazy(() => import('./paginas/RevisaoPage'))
const PerfilPage = lazy(() => import('./paginas/PerfilPage'))
const ExercicioPage = lazy(() => import('./paginas/ExercicioPage'))

const clienteDeConsulta = new QueryClient({
  defaultOptions: { queries: { retry: 1, staleTime: 30_000 } },
})

function PaginaEmBreve({ titulo }: { titulo: string }) {
  return (
    <section className="flex min-h-48 flex-col items-center justify-center gap-2 text-center">
      <h1 className="text-2xl font-bold text-text">{titulo}</h1>
      <p className="text-base text-muted">Em breve.</p>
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
            <Route path="*" element={<PaginaEmBreve titulo="Página não encontrada" />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  )
}

export default App
