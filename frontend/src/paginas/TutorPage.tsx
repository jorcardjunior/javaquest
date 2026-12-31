import { useQuery, useQueryClient } from '@tanstack/react-query'
import { KeyRound, Sparkles } from 'lucide-react'
import { useState } from 'react'
import { buscar } from '../api/cliente'
import type { ConfiguracaoIa } from '../api/tipos'
import Botao from '../componentes/Botao'
import Chip from '../componentes/Chip'
import EstadoDeErro from '../componentes/EstadoDeErro'
import Esqueleto from '../componentes/Esqueleto'

/**
 * Aba Tutor (doc 03 §10; doc 05 §4.4 — pedido do Jorge, 2026-12-31):
 * explica como o tutor ajuda e deixa a pessoa ligar a própria IA
 * ("Minha IA" — URL/chave/modelo, qualquer provedor compatível com
 * OpenAI). A chave é write-only: o backend nunca a devolve; vazia, mantém
 * a atual. Prioridade no tutor: IA da pessoa > `.env` do site > offline.
 */
export function TutorPage() {
  const configuracao = useQuery({
    queryKey: ['tutor', 'configuracao'],
    queryFn: () => buscar<ConfiguracaoIa>('/api/tutor/configuracao'),
  })

  if (configuracao.isPending) {
    return (
      <div aria-busy="true" className="flex flex-col gap-4">
        <Esqueleto className="h-16 w-full" />
        <Esqueleto className="h-48 w-full" />
        <Esqueleto className="h-32 w-full" />
      </div>
    )
  }

  if (configuracao.isError) {
    return <EstadoDeErro aoTentarDeNovo={() => configuracao.refetch()} />
  }

  const dados = configuracao.data
  const suaIaLigada = Boolean(dados.apiUrl && dados.modelo)

  return (
    <div className="flex flex-col gap-6">
      <header className="flex flex-col gap-2">
        <h1 className="m-0 text-2xl font-bold text-text">Tutor</h1>
        <p className="m-0 text-base text-muted">
          Seu professor dentro do site: ele faz perguntas para destravar seu
          raciocínio — nunca entrega a resposta.
        </p>
      </header>

      <section
        aria-labelledby="titulo-status"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2
          id="titulo-status"
          className="flex items-center gap-2 text-lg font-bold text-text"
        >
          <Sparkles className="size-5 text-primary" aria-hidden="true" focusable="false" />
          Status do tutor
        </h2>
        {suaIaLigada ? (
          <div className="mt-3 flex flex-col gap-2">
            <Chip tom="success">Usando a sua IA</Chip>
            <p className="m-0 text-base text-text">
              <code className="rounded bg-surface-2 px-1.5 py-0.5 font-mono text-sm">
                {dados.apiUrl}
              </code>
              {' · modelo '}
              <code className="rounded bg-surface-2 px-1.5 py-0.5 font-mono text-sm">
                {dados.modelo}
              </code>
            </p>
            <p className="m-0 flex items-center gap-2 text-sm text-muted">
              <KeyRound className="size-4 shrink-0" aria-hidden="true" focusable="false" />
              {dados.chaveConfigurada
                ? 'Chave configurada.'
                : 'Sem chave — IA local (Ollama/LM Studio) não precisa.'}
            </p>
          </div>
        ) : dados.globalConfigurada ? (
          <p className="m-0 mt-3 text-base text-text">
            Você não ligou uma IA pessoal — o tutor usa a IA do site
            (configurada no .env do servidor).
          </p>
        ) : (
          <div className="mt-3 flex flex-col gap-2">
            <Chip tom="neutro">Sem IA ligada</Chip>
            <p className="m-0 text-base text-text">
              O tutor responde com perguntas curadas (modo offline) — o site
              funciona sempre. Ligue a sua IA abaixo para explicações com IA
              de verdade.
            </p>
          </div>
        )}
      </section>

      <section
        aria-labelledby="titulo-minha-ia"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-minha-ia" className="text-lg font-bold text-text">
          Minha IA
        </h2>
        <p className="mt-1 text-sm text-muted">
          Ligue a IA que você quiser — qualquer endpoint compatível com
          OpenAI (Ollama, LM Studio, LiteLLM, OpenAI, OpenRouter…). A sua IA
          tem prioridade sobre a do site.
        </p>
        <FormularioDeMinhaIa configuracao={dados} />
      </section>

      <section
        aria-labelledby="titulo-como-ajuda"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-como-ajuda" className="text-lg font-bold text-text">
          Como o tutor ajuda
        </h2>
        <ul className="m-0 mt-2 flex list-disc flex-col gap-1 pl-5 text-base text-text">
          <li>
            <strong>Travei</strong> (na tela do exercício): perguntas socráticas
            sobre o problema — nunca a resposta.
          </li>
          <li>
            <strong>Explique este erro</strong> (depois de errar): o engano
            explicado em linguagem simples.
          </li>
          <li>
            Limites e guardas: 10 perguntas por minuto; se a IA falhar, o
            tutor cai no modo offline; o teor da conversa nunca vai para log.
          </li>
        </ul>
      </section>
    </div>
  )
}

/**
 * Rascunho local do formulário + PUT único. A chave nunca volta do backend
 * (write-only): o campo começa vazio — vazia, a chave atual é mantida.
 */
function FormularioDeMinhaIa({ configuracao }: { configuracao: ConfiguracaoIa }) {
  const clienteDeConsulta = useQueryClient()
  const [apiUrl, setApiUrl] = useState(configuracao.apiUrl ?? '')
  const [modelo, setModelo] = useState(configuracao.modelo ?? '')
  const [apiKey, setApiKey] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [mensagem, setMensagem] = useState<string | null>(null)
  const [erro, setErro] = useState<string | null>(null)

  async function salvar() {
    if (enviando) return
    setEnviando(true)
    setMensagem(null)
    setErro(null)
    try {
      await buscar('/api/tutor/configuracao', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ apiUrl, modelo, apiKey }),
      })
      setMensagem('IA salva — o tutor já passa a usá-la.')
      setApiKey('')
      await clienteDeConsulta.invalidateQueries({ queryKey: ['tutor', 'configuracao'] })
    } catch (falha) {
      setErro(falha instanceof Error ? falha.message : 'Não consegui salvar a IA.')
    } finally {
      setEnviando(false)
    }
  }

  const estiloCampo =
    'min-h-11 w-full rounded-md border border-border bg-bg px-3 py-2 text-base text-text placeholder:text-muted focus:border-primary'

  return (
    <div className="mt-3 flex flex-col gap-4">
      <div className="flex flex-col gap-1">
        <label htmlFor="tutor-api-url" className="text-base font-medium text-text">
          URL da IA
        </label>
        <input
          id="tutor-api-url"
          type="text"
          value={apiUrl}
          disabled={enviando}
          onChange={(evento) => setApiUrl(evento.target.value)}
          placeholder="http://localhost:11434/v1"
          className={estiloCampo}
        />
        <p className="m-0 text-sm text-muted">
          Ex. Ollama <code>http://localhost:11434/v1</code> · LM Studio{' '}
          <code>http://localhost:1234/v1</code> · LiteLLM{' '}
          <code>http://localhost:4000/v1</code>
        </p>
      </div>
      <div className="flex flex-col gap-1">
        <label htmlFor="tutor-modelo" className="text-base font-medium text-text">
          Modelo
        </label>
        <input
          id="tutor-modelo"
          type="text"
          value={modelo}
          disabled={enviando}
          onChange={(evento) => setModelo(evento.target.value)}
          placeholder="llama3.2"
          className={estiloCampo}
        />
      </div>
      <div className="flex flex-col gap-1">
        <label htmlFor="tutor-chave" className="text-base font-medium text-text">
          Chave <span className="font-normal text-muted">(opcional)</span>
        </label>
        <input
          id="tutor-chave"
          type="password"
          value={apiKey}
          disabled={enviando}
          onChange={(evento) => setApiKey(evento.target.value)}
          placeholder={
            configuracao.chaveConfigurada
              ? 'chave salva — deixe vazio para manter'
              : 'opcional — IA local (Ollama/LM Studio) não precisa'
          }
          className={estiloCampo}
        />
        <p className="m-0 text-sm text-muted">
          A chave é write-only: fica no banco do site, nunca volta para a tela
          nem vai para log.
        </p>
      </div>
      <div>
        <Botao variante="primario" disabled={enviando} onClick={() => void salvar()}>
          Salvar minha IA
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

export default TutorPage
