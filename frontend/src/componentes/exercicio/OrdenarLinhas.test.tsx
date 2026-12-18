import { fireEvent, render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { ExercicioDto } from '../../api/tipos'
import OrdenarLinhas from './OrdenarLinhas'

const LINHAS = [
  '        }',
  '        int soma = 0;',
  '        System.out.println(soma);',
  '            soma += i;',
  '        for (int i = 1; i <= 3; i++) {',
]

const EXERCICIO: ExercicioDto = {
  codigo: 'N1-M04-003',
  tipo: 'ORDENAR_LINHAS',
  dificuldade: 2,
  boss: false,
  enunciado: 'Coloque as linhas na ordem certa para o programa imprimir 6.',
  codigoFonte:
    'public class Main {\n    public static void main(String[] args) {\n        //__LINHAS__\n    }\n}',
  linhas: LINHAS,
  dicasDisponiveis: 3,
}

function montar(resposta: { ordem: number[] } | null = null, travado = false) {
  const aoEscolher = vi.fn()
  const retorno = render(
    <OrdenarLinhas
      exercicio={EXERCICIO}
      opcoes={[]}
      resposta={resposta}
      resultado={null}
      travado={travado}
      aoEscolher={aoEscolher}
    />,
  )
  return { ...retorno, aoEscolher }
}

function itensDaLista() {
  const lista = screen.getByRole('list', { name: 'Linhas em ordem' })
  return within(lista).getAllByRole('listitem')
}

describe('OrdenarLinhas', () => {
  it('mostra a moldura do código e as linhas na ordem servida', () => {
    montar()

    expect(screen.getByText('public class Main {')).toBeInTheDocument()
    expect(screen.queryByText('//__LINHAS__')).not.toBeInTheDocument()

    const itens = itensDaLista()
    expect(itens).toHaveLength(5)
    expect(itens[0]).toHaveTextContent('}')
    expect(itens[1]).toHaveTextContent('int soma = 0;')
    expect(screen.getByRole('button', { name: 'Subir linha 1' })).toBeDisabled()
    expect(screen.getByRole('button', { name: 'Descer linha 1' })).toBeEnabled()
  })

  it('move a linha com os botões subir/descer', async () => {
    const usuario = userEvent.setup()
    const { aoEscolher, rerender } = montar()

    await usuario.click(screen.getByRole('button', { name: 'Descer linha 1' }))
    expect(aoEscolher).toHaveBeenCalledWith({ ordem: [1, 0, 2, 3, 4] })

    rerender(
      <OrdenarLinhas
        exercicio={EXERCICIO}
        opcoes={[]}
        resposta={{ ordem: [1, 0, 2, 3, 4] }}
        resultado={null}
        travado={false}
        aoEscolher={aoEscolher}
      />,
    )

    const itens = itensDaLista()
    expect(itens[0]).toHaveTextContent('int soma = 0;')
    expect(itens[1]).toHaveTextContent('}')
  })

  it('reordena ao arrastar e soltar (pointer)', () => {
    const { aoEscolher } = montar()
    const itens = itensDaLista()

    fireEvent.dragStart(itens[0])
    fireEvent.drop(itens[2])

    expect(aoEscolher).toHaveBeenCalledWith({ ordem: [1, 2, 0, 3, 4] })
  })

  it('fica travado depois de verificar', () => {
    montar(null, true)

    expect(screen.getByRole('button', { name: 'Subir linha 2' })).toBeDisabled()
    expect(screen.getByRole('button', { name: 'Descer linha 2' })).toBeDisabled()
    expect(itensDaLista()[0].draggable).toBe(false)
  })
})
