import AcheOBug from './AcheOBug'
import Lacuna from './Lacuna'
import MultiplaEscolha from './MultiplaEscolha'
import OrdenarLinhas from './OrdenarLinhas'
import SaidaDoCodigo from './SaidaDoCodigo'
import VerdadeiroFalso from './VerdadeiroFalso'
import type { PropsDoTipo } from './comum'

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
    default:
      return <MultiplaEscolha {...props} />
  }
}

export default ConteudoDoExercicio
