import { Check, MessageCircleQuestionMark, X } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import { buscar } from '../../api/cliente'
import type {
  AutoexplicacaoRequest,
  ExplicarErroRequest,
  Opcao,
  RespostaEnviada,
  Resultado,
  TutorDto,
} from '../../api/tipos'
import BlocoDeCodigo from '../BlocoDeCodigo'
import Botao from '../Botao'
import RespostaDoTutor from './RespostaDoTutor'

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

type OpcaoDeAutoexplicacao = { codigo: string; rotulo: string }

/**
 * E3-3: "Qual raciocínio explica seu engano?" — opções geradas dos
 * distratores reais do exercício (o texto da opção errada que o usuário
 * escolheu) + razões metacognitivas genéricas. Tipos sem `opcoes`
 * (CODIGO, ORDENAR_LINHAS) ficam só com o texto livre.
 */
function gerarOpcoesDeAutoexplicacao(
  opcoes: Opcao[],
  respostaEscolhida: RespostaEnviada | null | undefined,
): OpcaoDeAutoexplicacao[] {
  if (opcoes.length === 0) return []
  const genericos: OpcaoDeAutoexplicacao[] = [
    { codigo: 'LEI_COM_PRESSA', rotulo: 'Li com pressa e deixei passar uma condição do enunciado.' },
    { codigo: 'CONCEITO_ERRADO', rotulo: 'Apliquei um conceito errado sem perceber.' },
    { codigo: 'NAO_REVISEI', rotulo: 'Achei que sabia e não revisei minha resposta passo a passo.' },
  ]
  const id = respostaEscolhida?.id
  const texto = id ? opcoes.find((opcao) => opcao.id === id)?.texto : undefined
  if (!id || !texto) return genericos
  return [
    {
      codigo: 'OPCAO_ESCOLHIDA',
      rotulo: `Caí na opção «${texto}» — pareceu certa, mas não conferi os detalhes.`,
    },
    ...genericos,
  ]
}

type Props = {
  resultado: Resultado
  opcoes: Opcao[]
  linhas?: string[]
  codigoFonte?: string
  /** Confiança declarada antes do "Verificar" (EVOLUCAO-3 E3-2); null = não declarada. */
  confianca?: number | null
  /** A resposta que o usuário escolheu (E3-3: reflexão gerada do distrator real). */
  respostaEscolhida?: RespostaEnviada | null
  /** Envio opcional da reflexão (no "Continuar"; fire-and-forget na página). */
  aoAutoexplicar?: (pedido: AutoexplicacaoRequest) => void
  /**
   * Código do exercício (E3-8): habilita "explique este erro" — o servidor
   * exige tentativa prévia no exercício (R9: erroComum/explicacao são
   * gabarito; sem tentativa responde 409).
   */
  codigoExercicio?: string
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
  respostaEscolhida,
  aoAutoexplicar,
  codigoExercicio,
  aoContinuar,
}: Props) {
  const botao = useRef<HTMLButtonElement>(null)
  // E3-3: reflexão opcional após o erro (estado local do painel).
  const [opcaoAutoexplicacao, setOpcaoAutoexplicacao] = useState<string | null>(null)
  const [textoAutoexplicacao, setTextoAutoexplicacao] = useState('')
  // E3-8: "explique este erro" (estado local do painel).
  const [explicacaoEmAndamento, setExplicacaoEmAndamento] = useState(false)
  const [respostaDoTutor, setRespostaDoTutor] = useState<TutorDto | null>(null)
  const [erroDoTutor, setErroDoTutor] = useState<string | null>(null)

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

  const opcoesDeAutoexplicacao = gerarOpcoesDeAutoexplicacao(opcoes, respostaEscolhida)

  // E3-3: o "Continuar" também envia a reflexão (opcional, fire-and-forget).
  function aoClicarContinuar() {
    const texto = textoAutoexplicacao.trim()
    if (!resultado.correto && (opcaoAutoexplicacao !== null || texto.length > 0)) {
      aoAutoexplicar?.({
        opcao: opcaoAutoexplicacao ?? undefined,
        texto: texto.length > 0 ? texto : undefined,
      })
    }
    aoContinuar()
  }

  /**
   * E3-8: "explique este erro" — pede ao tutor a explicação do engano
   * (doc 05 §4.4). A resposta que o usuário enviou ancora a explicação:
   * o id escolhido (tipos de alternativa) ou o código-fonte (CODIGO/CORRIJA),
   * cortado em 2000 caracteres (limite do contrato).
   */
  async function pedirExplicacao() {
    if (!codigoExercicio || explicacaoEmAndamento) return
    setExplicacaoEmAndamento(true)
    setErroDoTutor(null)
    try {
      const textoDaResposta = respostaEscolhida?.id ?? codigoFonte
      const pedido: ExplicarErroRequest = {
        codigoExercicio,
        respostaEnviada: textoDaResposta ? textoDaResposta.slice(0, 2000) : undefined,
      }
      const resposta = await buscar<TutorDto>('/api/tutor/explicar-erro', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(pedido),
      })
      setRespostaDoTutor(resposta)
    } catch (erro) {
      setErroDoTutor(erro instanceof Error ? erro.message : 'Não consegui falar com o tutor.')
    } finally {
      setExplicacaoEmAndamento(false)
    }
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

        {!resultado.correto && (
          <div className="rounded-md border border-border bg-surface p-3">
            <p className="m-0 text-sm font-semibold text-text">
              Qual raciocínio explica seu engano?
            </p>
            {opcoesDeAutoexplicacao.length > 0 && (
              <div className="mt-2 flex flex-col gap-1.5">
                {opcoesDeAutoexplicacao.map((opcao) => (
                  <label key={opcao.codigo} className="flex items-start gap-2 text-sm text-text">
                    <input
                      type="radio"
                      name="autoexplicacao"
                      value={opcao.codigo}
                      checked={opcaoAutoexplicacao === opcao.codigo}
                      onChange={() => setOpcaoAutoexplicacao(opcao.codigo)}
                      className="mt-1 shrink-0"
                    />
                    <span>{opcao.rotulo}</span>
                  </label>
                ))}
              </div>
            )}
            <label className="mt-2 flex flex-col gap-1 text-sm text-muted">
              Explique com suas palavras (opcional)
              <textarea
                value={textoAutoexplicacao}
                onChange={(evento) => setTextoAutoexplicacao(evento.target.value)}
                rows={2}
                maxLength={2000}
                placeholder="o que exatamente você pensou na hora?"
                className="rounded-md border border-border bg-bg px-3 py-2 text-base text-text placeholder:text-muted focus:border-primary"
              />
            </label>
          </div>
        )}

        {/* E3-8: "explique este erro" — só depois de responder (R9: o servidor
            exige tentativa prévia; sem ela responde 409 tutor_responda_primeiro). */}
        {!resultado.correto && codigoExercicio && (
          <div className="flex flex-col gap-2">
            <Botao
              variante="secundario"
              onClick={() => void pedirExplicacao()}
              disabled={explicacaoEmAndamento}
              className="self-start"
            >
              <span className="inline-flex items-center gap-2">
                <MessageCircleQuestionMark
                  className="size-4"
                  aria-hidden="true"
                  focusable="false"
                />
                Explique este erro
              </span>
            </Botao>
            <RespostaDoTutor
              titulo="Entendendo o engano"
              resposta={respostaDoTutor}
              carregando={explicacaoEmAndamento}
              erro={erroDoTutor}
            />
          </div>
        )}
      </div>

      <div className="mt-4 flex justify-end">
        <Botao ref={botao} onClick={aoClicarContinuar}>
          Continuar
        </Botao>
      </div>
    </div>
  )
}

export default PainelDeFeedback
