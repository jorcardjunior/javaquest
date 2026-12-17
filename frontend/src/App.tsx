import { useEffect, useState } from 'react'

type Saude = { status: string; banco: string }

function App() {
  const [saude, setSaude] = useState<Saude | null>(null)
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    let ativo = true
    fetch('/api/saude')
      .then((res) => {
        if (!res.ok) {
          throw new Error(`HTTP ${res.status}`)
        }
        return res.json() as Promise<Saude>
      })
      .then((dados) => {
        if (ativo) {
          setSaude(dados)
          setErro(null)
        }
      })
      .catch(() => {
        if (ativo) {
          setErro('indisponivel')
        }
      })
    return () => {
      ativo = false
    }
  }, [])

  return (
    <main className="mx-auto flex min-h-full max-w-3xl flex-col items-center justify-center gap-4 p-6 text-center">
      <h1 className="text-4xl font-bold tracking-tight">JavaQuest</h1>
      <p className="text-lg text-slate-300">
        API: {erro ? 'erro' : (saude?.status ?? '...')}
      </p>
      <p className="text-sm text-slate-400">
        Banco: {erro ? 'erro' : (saude?.banco ?? '...')}
      </p>
    </main>
  )
}

export default App
