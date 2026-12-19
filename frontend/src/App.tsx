import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import Layout from './layout/Layout'
import ExercicioPage from './paginas/ExercicioPage'
import PerfilPage from './paginas/PerfilPage'
import RevisaoPage from './paginas/RevisaoPage'
import TrilhaPage from './paginas/TrilhaPage'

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

function App() {
  return (
    <QueryClientProvider client={clienteDeConsulta}>
      <BrowserRouter>
        <Routes>
          <Route element={<Layout />}>
            <Route path="/" element={<TrilhaPage />} />
            <Route path="/revisao" element={<RevisaoPage />} />
            <Route path="/perfil" element={<PerfilPage />} />
            <Route path="/modulos/:codigo" element={<ExercicioPage />} />
            <Route path="*" element={<PaginaEmBreve titulo="Página não encontrada" />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  )
}

export default App
