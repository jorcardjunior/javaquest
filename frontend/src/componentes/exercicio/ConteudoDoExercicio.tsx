import { lazy, Suspense } from 'react'
import AcheOBug from './AcheOBug'
import DiagnosticoDePilha from './DiagnosticoDePilha'
import Lacuna from './Lacuna'
import MultiplaEscolha from './MultiplaEscolha'
import OrdenarLinhas from './OrdenarLinhas'
import SaidaDoCodigo from './SaidaDoCodigo'
import VerdadeiroFalso from './VerdadeiroFalso'
import Esqueleto from '../Esqueleto'
import type { PropsDoTipo } from './comum'

// Lazy de propósito: o Monaco (~5 MB) só é baixado quando um exercício
// CODIGO/CORRIJA aparece — os outros tipos nem pagam por ele (DECISOES
// passo 2.4; CORRIJA usa o mesmo editor, E3-5).
const DesafioDeCodigo = lazy(() => import('./DesafioDeCodigo'))

export function ConteudoDoExercicio(props: PropsDoTipo) {
  switch (props.exercicio.tipo) {
    case 'MULTIPLA_ESCOLHA':
      return <MultiplaEscolha {...props} />
    case 'VERDADEIRO_FALSO':
      return <VerdadeiroFalso {...props} />
    case 'SAIDA_DO_CODIGO':
      return <SaidaDoCodigo {...props} />
    case 'LACUNA':
      return <Lacuna {...props} />
    case 'ACHE_O_BUG':
      return <AcheOBug {...props} />
    case 'ORDENAR_LINHAS':
      return <OrdenarLinhas {...props} />
    case 'DIAGNOSTICO':
      return <DiagnosticoDePilha {...props} />
    case 'CODIGO':
    case 'CORRIJA':
      return (
        <Suspense
          fallback={
            <div
              className="flex flex-col gap-4"
              aria-busy="true"
              aria-label="Carregando editor de código"
            >
              <Esqueleto className="h-64 w-full" />
            </div>
          }
        >
          <DesafioDeCodigo {...props} />
        </Suspense>
      )
    default:
      return <MultiplaEscolha {...props} />
  }
}

export default ConteudoDoExercicio
