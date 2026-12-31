import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import type { TutorDto } from '../../api/tipos'
import { RespostaDoTutor } from './RespostaDoTutor'

const RESPOSTA: TutorDto = {
  modo: 'OFFLINE',
  mensagens: ['O que o enunciado pede exatamente?', 'Qual e o primeiro passo?'],
}

describe('RespostaDoTutor', () => {
  it('nao renderiza nada sem resposta, carregamento ou erro', () => {
    const { container } = render(
      <RespostaDoTutor titulo="Tutor" resposta={null} carregando={false} erro={null} />,
    )
    expect(container).toBeEmptyDOMElement()
  })

  it('mostra "pensando" enquanto carrega', () => {
    render(<RespostaDoTutor titulo="Tutor" resposta={null} carregando erro={null} />)
    expect(screen.getByRole('status')).toHaveTextContent('O tutor está pensando…')
  })

  it('mostra a falha como alerta (ex.: rate limit)', () => {
    render(
      <RespostaDoTutor
        titulo="Tutor"
        resposta={null}
        carregando={false}
        erro='Você fez muitas perguntas ao tutor em pouco tempo.'
      />,
    )
    expect(screen.getByRole('alert')).toHaveTextContent(
      'Você fez muitas perguntas ao tutor em pouco tempo.',
    )
  })

  it('mostra titulo, badge de curado e as mensagens da resposta', () => {
    render(
      <RespostaDoTutor
        titulo="Entendendo o engano"
        resposta={RESPOSTA}
        carregando={false}
        erro={null}
      />,
    )
    expect(screen.getByText('Entendendo o engano')).toBeInTheDocument()
    expect(screen.getByText('Curado')).toBeInTheDocument()
    expect(screen.getByText('O que o enunciado pede exatamente?')).toBeInTheDocument()
    expect(screen.getByText('Qual e o primeiro passo?')).toBeInTheDocument()
  })

  it('badge diz IA quando o modo e IA', () => {
    render(
      <RespostaDoTutor
        titulo="Tutor"
        resposta={{ modo: 'IA', mensagens: ['Pense no que o laço faz.'] }}
        carregando={false}
        erro={null}
      />,
    )
    expect(screen.getByText('IA')).toBeInTheDocument()
    expect(screen.queryByText('Curado')).not.toBeInTheDocument()
  })
})
