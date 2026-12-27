import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Swords } from 'lucide-react'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { buscar } from '../api/cliente'
import type {
  CartaoResultado,
  CartoesHoje,
  ModuloDetalhe,
  RecapSemanal,
  RevisaoHoje,
  Trilha,
} from '../api/tipos'
import BarraDeProgresso from '../componentes/BarraDeProgresso'
import Botao from '../componentes/Botao'
import CartaoDeTeoria from '../componentes/CartaoDeTeoria'
import Chip from '../componentes/Chip'
import EstadoDeErro from '../componentes/EstadoDeErro'
import Esqueleto from '../componentes/Esqueleto'

/**
 * Modo dia a dia (doc 03, seção 9.5; doc 05, seção 4): a dose de hoje
 * composta por chamadas existentes — cartões de teoria (`/api/cartoes/hoje`),
 * revisão de exercícios (`/api/revisao/hoje`), prática do módulo em andamento
 * (`/api/trilha` + `/api/modulos/{codigo}`), desafio do dia (o chefe quando
 * liberado) e o resumo semanal (`/api/recap/semanal`).
 */
export function HojePage() {
  const navigate = useNavigate()

  const cartoes = useQuery({
    queryKey: ['cartoes', 'hoje'],
    queryFn: () => buscar<CartoesHoje>('/api/cartoes/hoje'),
  })
  const revisao = useQuery({
    queryKey: ['revisao', 'hoje'],
    queryFn: () => buscar<RevisaoHoje>('/api/revisao/hoje'),
  })
  const trilha = useQuery({
    queryKey: ['trilha'],
    queryFn: () => buscar<Trilha>('/api/trilha'),
  })
  const recap = useQuery({
    queryKey: ['recap', 'semanal'],
    queryFn: () => buscar<RecapSemanal>('/api/recap/semanal'),
  })

  // O módulo-alvo da prática: o em andamento; sem nenhum, o primeiro disponível
  // (na ordem da trilha). O desafio do dia é o chefe dele quando liberado.
  const modulos = trilha.data?.niveis.flatMap((nivel) => nivel.modulos) ?? []
  const emAndamento = modulos.find((modulo) => modulo.status === 'EM_ANDAMENTO')
  const disponivel = modulos.find((modulo) => modulo.status === 'DISPONIVEL')
  const moduloAlvo = emAndamento ?? disponivel

  const detalheDoAlvo = useQuery({
    queryKey: ['modulo', moduloAlvo?.codigo ?? ''],
    queryFn: () => buscar<ModuloDetalhe>(`/api/modulos/${moduloAlvo?.codigo}`),
    enabled: Boolean(moduloAlvo),
  })
  const chefePendente =
    Boolean(detalheDoAlvo.data?.bossLiberado) && !detalheDoAlvo.data?.bossAprovado

  return (
    <div className="flex flex-col gap-6">
      <header>
        <h1 className="text-2xl font-bold text-text">Seu dia de hoje</h1>
        <p className="mt-1 text-base text-muted">
          Cartões de teoria, revisão e prática — a dose diária que faz o estudo colar.
        </p>
      </header>

      <section
        aria-labelledby="titulo-cartoes-hoje"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-cartoes-hoje" className="text-xl font-bold text-text">
          Cartões de teoria
        </h2>

        {cartoes.isPending && (
          <div className="mt-4 flex flex-col gap-3" aria-busy="true">
            <Esqueleto className="h-6 w-2/3" />
            <Esqueleto className="h-32 w-full" />
          </div>
        )}
        {cartoes.isError && (
          <div className="mt-4">
            <EstadoDeErro aoTentarDeNovo={() => cartoes.refetch()} />
          </div>
        )}
        {cartoes.data && cartoes.data.total === 0 && (
          <p className="mt-4 text-base text-muted">Sem cartões de teoria por hoje.</p>
        )}
        {cartoes.data && cartoes.data.total > 0 && (
          <div className="mt-4">
            <SessaoDeCartoes dose={cartoes.data} />
          </div>
        )}
      </section>

      <section
        aria-labelledby="titulo-revisao-hoje"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-revisao-hoje" className="text-xl font-bold text-text">
          Revisão de exercícios
        </h2>

        {revisao.isPending && (
          <div className="mt-4" aria-busy="true">
            <Esqueleto className="h-11 w-40" />
          </div>
        )}
        {revisao.isError && (
          <div className="mt-4">
            <EstadoDeErro aoTentarDeNovo={() => revisao.refetch()} />
          </div>
        )}
        {revisao.data &&
          (revisao.data.total > 0 ? (
            <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
              <p className="text-base text-text">
                <span className="font-semibold text-primary">{revisao.data.total}</span>{' '}
                {revisao.data.total === 1 ? 'item vencido' : 'itens vencidos'} esperando você.
              </p>
              <Botao onClick={() => navigate('/revisao')}>Revisar agora</Botao>
            </div>
          ) : (
            <p className="mt-4 text-base text-muted">Nada para revisar hoje. Volte amanhã!</p>
          ))}
      </section>

      <section
        aria-labelledby="titulo-pratica-hoje"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-pratica-hoje" className="text-xl font-bold text-text">
          Prática de hoje
        </h2>

        {trilha.isPending && (
          <div className="mt-4" aria-busy="true">
            <Esqueleto className="h-11 w-full" />
          </div>
        )}
        {trilha.isError && (
          <div className="mt-4">
            <EstadoDeErro aoTentarDeNovo={() => trilha.refetch()} />
          </div>
        )}
        {trilha.data && !moduloAlvo && (
          <p className="mt-4 text-base text-muted">
            Nenhum módulo disponível para praticar agora.
          </p>
        )}
        {moduloAlvo && (
          <div className="mt-4 flex flex-col gap-3">
            <p className="text-base text-text">
              <span className="font-semibold text-primary">
                {emAndamento ? 'Módulo em andamento' : 'Próximo módulo'}:
              </span>{' '}
              {moduloAlvo.titulo}{' '}
              <span className="text-sm text-muted">({moduloAlvo.codigo})</span>
            </p>
            <div className="flex flex-wrap gap-3">
              <Botao onClick={() => navigate(`/modulos/${moduloAlvo.codigo}`)}>
                Praticar
              </Botao>
              {chefePendente && (
                <Botao
                  variante="secundario"
                  onClick={() => navigate(`/modulos/${moduloAlvo.codigo}?fase=BOSS`)}
                >
                  <Swords className="size-4" aria-hidden="true" focusable="false" />
                  Enfrentar o chefe
                </Botao>
              )}
            </div>
            {chefePendente && (
              <p className="text-sm text-muted">
                O chefe do módulo está liberado — derrote-o para concluir o módulo.
              </p>
            )}
          </div>
        )}
      </section>

      <section
        aria-labelledby="titulo-recap-hoje"
        className="rounded-md border border-border bg-surface p-4"
      >
        <h2 id="titulo-recap-hoje" className="text-xl font-bold text-text">
          Resumo da semana
        </h2>

        {recap.isPending && (
          <div className="mt-4" aria-busy="true">
            <Esqueleto className="h-11 w-full" />
          </div>
        )}
        {recap.isError && (
          <div className="mt-4">
            <EstadoDeErro aoTentarDeNovo={() => recap.refetch()} />
          </div>
        )}
        {recap.data && recap.data.respondidas === 0 && (
          <p className="mt-4 text-base text-muted">
            Sem respostas nos últimos 7 dias. Responda exercícios para ver seu resumo aqui.
          </p>
        )}
        {recap.data && recap.data.respondidas > 0 && (
          <div className="mt-4 flex flex-col gap-3">
            <p className="text-base text-text">
              <span className="font-semibold text-primary">{recap.data.respondidas}</span>{' '}
              respostas ·{' '}
              <span className="font-semibold text-success">{recap.data.acertos}</span> acertos ·{' '}
              <span className="font-semibold text-text">
                {recap.data.percentualAcerto ?? 0}%
              </span>{' '}
              de acerto
            </p>
            <p className="text-sm text-muted">
              Semana anterior: {recap.data.anterior.respondidas}{' '}
              {recap.data.anterior.respondidas === 1 ? 'resposta' : 'respostas'}
              {recap.data.anterior.percentualAcerto != null &&
                ` · ${recap.data.anterior.percentualAcerto}% de acerto`}
            </p>
            {(recap.data.destaqueForte || recap.data.destaqueFraco) && (
              <div className="flex flex-wrap gap-2">
                {recap.data.destaqueForte && (
                  <Chip tom="success">
                    Forte: {recap.data.destaqueForte.titulo} (
                    {recap.data.destaqueForte.percentual ?? 0}%)
                  </Chip>
                )}
                {recap.data.destaqueFraco && (
                  <Chip tom="warning">
                    Fraco: {recap.data.destaqueFraco.titulo} (
                    {recap.data.destaqueFraco.percentual ?? 0}%)
                  </Chip>
                )}
              </div>
            )}
            {recap.data.destaqueFraco && (
              <p className="text-sm text-text">
                Foco da próxima semana:{' '}
                <span className="font-semibold">{recap.data.destaqueFraco.titulo}</span>.
              </p>
            )}
            {recap.data.porModulo.length > 0 && (
              <ul className="m-0 flex list-none flex-col gap-1 p-0">
                {recap.data.porModulo.map((linha) => (
                  <li
                    key={linha.codigo}
                    className="flex items-center justify-between gap-2 text-sm text-muted"
                  >
                    <span className="truncate">
                      {linha.codigo} · {linha.titulo}
                    </span>
                    <span className="shrink-0">
                      {linha.respondidas}{' '}
                      {linha.respondidas === 1 ? 'resposta' : 'respostas'} ·{' '}
                      {linha.percentual}%
                    </span>
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}
      </section>
    </div>
  )
}

/**
 * Sessão da dose de cartões: roda sobre um retrato tirado no montagem
 * (`useState(dose.itens)`), então um refetch da query (ex.: ao voltar para a
 * aba) não reordena a fila no meio do jogo.
 */
function SessaoDeCartoes({ dose }: { dose: CartoesHoje }) {
  const clienteDeConsulta = useQueryClient()
  const [fila] = useState(dose.itens)
  const [indice, setIndice] = useState(0)
  const [resultado, setResultado] = useState<CartaoResultado | null>(null)
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)

  const cartaoAtual = indice < fila.length ? fila[indice] : null

  async function declarar(acertou: boolean) {
    if (!cartaoAtual || enviando) return
    setEnviando(true)
    setErro(null)
    try {
      const r = await buscar<CartaoResultado>(`/api/cartoes/${cartaoAtual.codigo}/resposta`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ acertou }),
      })
      setResultado(r)
      // Responder cartão conta como dia de estudo (doc 03 seção 9.4):
      // a sequência no topo da página pode ter mudado.
      void clienteDeConsulta.invalidateQueries({ queryKey: ['perfil'] })
    } catch (falha) {
      setErro(falha instanceof Error ? falha.message : 'Não consegui registrar sua resposta.')
    } finally {
      setEnviando(false)
    }
  }

  function proximoCartao() {
    setResultado(null)
    setErro(null)
    setIndice((valor) => valor + 1)
  }

  if (!cartaoAtual) {
    return (
      <p className="text-base font-semibold text-success">
        Dose de cartões concluída! Amanhã tem mais.
      </p>
    )
  }

  return (
    <div className="flex flex-col gap-3">
      <BarraDeProgresso
        valor={indice + (resultado ? 1 : 0)}
        max={fila.length}
        rotulo="Dose de cartões de hoje"
        texto={`Cartão ${indice + 1} de ${fila.length}`}
        versao="fina"
      />
      <CartaoDeTeoria
        key={cartaoAtual.codigo}
        cartao={cartaoAtual}
        resultado={resultado}
        enviando={enviando}
        erro={erro}
        aoDeclarar={(acertou) => void declarar(acertou)}
        aoProximo={proximoCartao}
      />
    </div>
  )
}

export default HojePage
