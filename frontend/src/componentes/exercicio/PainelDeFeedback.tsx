import { Check, X } from 'lucide-react'
import { useEffect, useRef } from 'react'
import type { Opcao, Resultado } from '../../api/tipos'
import BlocoDeCodigo from '../BlocoDeCodigo'
import Botao from '../Botao'

const ACERTOS = ['Isso aí!', 'Na mosca!', 'Boa leitura do código!', 'Exato.', 'Mandou bem!']
const ERROS = ['Quase!', 'Boa tentativa.', 'Olha só este detalhe.', 'Quase lá.', 'Vale rever esta parte.']

const ROTULOS_DE_CONFIANCA: Record<number, string> = {
  1: 'Não sei',
  2: 'Mais ou menos',
  3: 'Sei',
}

/** Linha de calibração: confiança declarada × resultado (metacognição — E3-2). */
function fraseDeCalibracao(confianca: number, correto: boolean): string {
  if (correto) {
    if (confianca === 3) return 'Confiança com razão — é assim que se estuda.'
    if (confianca === 2) return 'O equilíbrio entre duvidar e confiar.'
    return 'Acertou mesmo duvidando — confie no que você estuda.'
  }
  if (confianca === 3) return 'Errou achando que sabia — releia a explicação com calma.'
  if (confianca === 2) return 'Veja onde a sua segurança escorregou nesta questão.'
  return 'Você sabia que não sabia — e agora sabe o porquê. Isso é metacognição.'
}

type Props = {
  resultado: Resultado
  opcoes: Opcao[]
  linhas?: string[]
  codigoFonte?: string
  /** Confiança declarada antes do "Verificar" (EVOLUCAO-3 E3-2); null = não declarada. */
  confianca?: number | null
  aoContinuar: () => void
}

/** Primeira linha em que o código corrigido difere do original (para destacar). */
function primeiraLinhaDiferente(original: string, corrigido: string): number | undefined {
  const a = original.split('\n')
  const b = corrigido.split('\n')
  for (let i = 0; i < Math.max(a.length, b.length); i++) {
    if (a[i] !== b[i]) return i + 1
  }
  return undefined
}

/** Frase estável: mesma entrada, mesma frase (sem aleatoriedade durante o render). */
function fraseEstavel(frases: readonly string[], entrada: string): string {
  let soma = 0
  for (const letra of entrada) soma += letra.charCodeAt(0)
  return frases[soma % frases.length]
}

export function PainelDeFeedback({
  resultado,
  opcoes,
  linhas = [],
  codigoFonte,
  confianca,
  aoContinuar,
}: Props) {
  const botao = useRef<HTMLButtonElement>(null)
  useEffect(() => {
    botao.current?.focus()
  }, [])

  const frases = resultado.correto ? ACERTOS : ERROS
  const frase = fraseEstavel(frases, resultado.explicacao)

  const certa = resultado.respostaCorreta
  let textoCorreto = ''
  if (certa?.ordem) {
    textoCorreto = certa.ordem.map((indice) => linhas[indice]).join('\n')
  } else if (certa?.id) {
    textoCorreto = opcoes.find((opcao) => opcao.id === certa.id)?.texto ?? certa.id
  }

  return (
    <div
      role="status"
      aria-live="polite"
      className={[
        'rounded-md border p-4 shadow-float',
        resultado.correto ? 'border-success bg-success/10' : 'border-danger bg-danger/10',
      ].join(' ')}
    >
      <div className="flex items-center gap-3">
        {resultado.correto ? (
          <Check className="size-6 shrink-0 text-success" aria-hidden="true" focusable="false" />
        ) : (
          <X className="size-6 shrink-0 text-danger" aria-hidden="true" focusable="false" />
        )}
        <p className="text-lg font-semibold text-text">{frase}</p>
        {resultado.xpGanho > 0 && (
          <span className="ml-auto text-sm font-semibold text-primary">
            +{resultado.xpGanho} XP
          </span>
        )}
      </div>

      <div className="mt-3 flex flex-col gap-3">
        {!resultado.correto && textoCorreto && (
          <div>
            <p className="text-sm font-semibold uppercase text-muted">Resposta correta:</p>
            <p className="mt-1 whitespace-pre-wrap rounded border border-success/40 bg-surface px-3 py-2 text-text">
              {textoCorreto}
            </p>
          </div>
        )}

        <p className="text-base text-muted">{resultado.explicacao}</p>

        {typeof confianca === 'number' && ROTULOS_DE_CONFIANCA[confianca] && (
          <p className="text-sm text-muted">
            <span className="font-semibold text-text">Calibração:</span> você se declara
            «{ROTULOS_DE_CONFIANCA[confianca]}». {fraseDeCalibracao(confianca, resultado.correto)}
          </p>
        )}

        {resultado.resultadosPorCaso && resultado.resultadosPorCaso.length > 0 && (
          <div>
            <p className="text-sm font-semibold uppercase text-muted">Resultado dos casos</p>
            <ul className="m-0 mt-1 flex list-none flex-col gap-1 p-0">
              {resultado.resultadosPorCaso.map((caso) => (
                <li key={caso.numero} className="flex items-center gap-2 text-sm text-text">
                  {caso.passou ? (
                    <Check
                      className="size-4 shrink-0 text-success"
                      aria-hidden="true"
                      focusable="false"
                    />
                  ) : (
                    <X
                      className="size-4 shrink-0 text-danger"
                      aria-hidden="true"
                      focusable="false"
                    />
                  )}
                  <span>Caso {caso.numero}</span>
                  {!caso.passou && caso.mensagem && (
                    <span className="text-danger">— {caso.mensagem}</span>
                  )}
                </li>
              ))}
            </ul>
          </div>
        )}

        {!resultado.correto && resultado.codigoCorrigido && (
          <div>
            <p className="text-sm font-semibold uppercase text-muted">Código corrigido</p>
            <BlocoDeCodigo
              codigo={resultado.codigoCorrigido}
              rotulo="Código corrigido"
              linhaDestacada={
                codigoFonte
                  ? primeiraLinhaDiferente(codigoFonte, resultado.codigoCorrigido)
                  : undefined
              }
              className="mt-1"
            />
          </div>
        )}

        {/* A referência só aparece no erro: no acerto, quem estuda já tem a
            solução própria na tela (padrão do codigoCorrigido; DECISOES 2.4). */}
        {!resultado.correto && resultado.codigoReferencia && (
          <div>
            <p className="text-sm font-semibold uppercase text-muted">Solução de referência</p>
            <BlocoDeCodigo
              codigo={resultado.codigoReferencia}
              rotulo="Solução de referência"
              className="mt-1"
            />
          </div>
        )}

        {resultado.entrouNaRevisao && (
          <p className="text-sm text-warning">Este exercício volta na revisão de amanhã.</p>
        )}
      </div>

      <div className="mt-4 flex justify-end">
        <Botao ref={botao} onClick={aoContinuar}>
          Continuar
        </Botao>
      </div>
    </div>
  )
}

export default PainelDeFeedback
