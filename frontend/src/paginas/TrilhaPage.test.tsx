import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { Trilha } from '../api/tipos'
import TrilhaPage from './TrilhaPage'

const TRILHA: Trilha = {
  niveis: [
    {
      codigo: 'N1',
      ordem: 1,
      titulo: 'Fundamentos de Lógica',
      subtitulo: 'Lógica de programação',
      cor: '#34D399',
      faixa: 'Iniciante',
      status: 'EM_ANDAMENTO',
      modulosConcluidos: 1,
      totalModulos: 4,
      modulos: [
        {
          codigo: 'N1-M01',
          ordem: 1,
          tipo: 'NORMAL',
          titulo: 'Variáveis e tipos',
          status: 'CONCLUIDO',
          respondidos: 2,
          totalRegulares: 2,
          percentualAcerto: 100,
          bossLiberado: true,
        },
        {
          codigo: 'N1-M02',
          ordem: 2,
          tipo: 'NORMAL',
          titulo: 'Operadores',
          status: 'DISPONIVEL',
          respondidos: 0,
          totalRegulares: 2,
          percentualAcerto: 0,
          bossLiberado: false,
        },
        {
          codigo: 'N1-M03',
          ordem: 3,
          tipo: 'NORMAL',
          titulo: 'Condicionais',
          status: 'EM_ANDAMENTO',
          respondidos: 1,
          totalRegulares: 2,
          percentualAcerto: 50,
          bossLiberado: false,
        },
        {
          codigo: 'N1-BOSS',
          ordem: 4,
          tipo: 'BOSS',
          titulo: 'Chefe: Guardião da Lógica',
          status: 'BLOQUEADO',
          respondidos: 0,
          totalRegulares: 0,
          percentualAcerto: 0,
          bossLiberado: false,
        },
      ],
    },
    {
      codigo: 'N2',
      ordem: 2,
      titulo: 'Core Java',
      subtitulo: 'Orientação a objetos',
      cor: '#38BDF8',
      faixa: 'Iniciante → Júnior',
      status: 'BLOQUEADO',
      modulosConcluidos: 0,
      totalModulos: 4,
      modulos: [
        {
          codigo: 'N2-M01',
          ordem: 1,
          tipo: 'NORMAL',
          titulo: 'Classes e objetos',
          status: 'BLOQUEADO',
          respondidos: 0,
          totalRegulares: 2,
          percentualAcerto: 0,
          bossLiberado: false,
        },
      ],
    },
  ],
}

function resposta(dados: unknown, status = 200) {
  return {
    ok: status >= 200 && status < 300,
    status,
    json: () => Promise.resolve(dados),
  }
}

function travarFetch(como: (caminho: string) => unknown) {
  vi.stubGlobal(
    'fetch',
    vi.fn((caminho: string) => Promise.resolve(como(caminho))),
  )
}

function renderizar() {
  const cliente = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={cliente}>
      <MemoryRouter initialEntries={['/']}>
        <TrilhaPage />
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  travarFetch((caminho) => {
    if (caminho.includes('/api/trilha')) {
      return resposta(TRILHA)
    }
    return resposta({})
  })
})

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('TrilhaPage', () => {
  it('mostra os quatro estados do no da trilha', async () => {
    renderizar()

    expect(
      await screen.findByRole('button', { name: 'M01, concluido' }),
    ).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'M02, disponivel' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: '50% M03, em andamento' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'M01, bloqueado' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Chefe do mundo, bloqueado' })).toBeInTheDocument()

    expect(screen.getByRole('heading', { name: 'Fundamentos de Lógica' })).toBeInTheDocument()
    expect(screen.getByText('1 de 4 módulos')).toBeInTheDocument()
    expect(screen.getByText('Core Java')).toBeInTheDocument()
    expect(screen.getByText('Conclua Chefe: Guardião da Lógica para liberar.')).toBeInTheDocument()
  })

  it('mostra o estado de erro da API e permite tentar de novo', async () => {
    const usuario = userEvent.setup()
    let falhar = true
    travarFetch((caminho) => {
      if (falhar) {
        return Promise.reject(new Error('sem rede'))
      }
      if (caminho.includes('/api/trilha')) {
        return resposta(TRILHA)
      }
      return resposta({})
    })

    renderizar()

    const alerta = await screen.findByRole('alert')
    expect(alerta).toHaveTextContent('Não consegui falar com o servidor')

    falhar = false
    await usuario.click(screen.getByRole('button', { name: 'Tentar de novo' }))

    expect(await screen.findByRole('heading', { name: 'Fundamentos de Lógica' })).toBeInTheDocument()
  })

  it('mostra o estado vazio quando nao ha niveis', async () => {
    travarFetch((caminho) => {
      if (caminho.includes('/api/trilha')) {
        return resposta({ niveis: [] })
      }
      return resposta({})
    })

    renderizar()

    expect(await screen.findByText('Sua trilha está vazia')).toBeInTheDocument()
  })

  it('o primeiro no da trilha alcancavel pelo teclado', async () => {
    const usuario = userEvent.setup()
    renderizar()

    const primeiro = await screen.findByRole('button', { name: 'M01, concluido' })
    await usuario.tab()
    expect(primeiro).toHaveFocus()
  })

  it('abre a folha do modulo ao clicar no no', async () => {
    const usuario = userEvent.setup()
    travarFetch((caminho) => {
      if (caminho.includes('/api/modulos/N1-M02')) {
        return resposta({
          codigo: 'N1-M02',
          titulo: 'Operadores',
          descricao: 'Aritméticos e relacionais',
          contextoMercado:
            'Precedência e curto-circuito caem em toda entrevista de lógica: são a base de todo código condicional que a vaga pede.',
          status: 'DISPONIVEL',
          respondidos: 0,
          totalRegulares: 2,
          percentualAcerto: 0,
          bossLiberado: false,
          bossAprovado: false,
        })
      }
      if (caminho.includes('/api/trilha')) {
        return resposta(TRILHA)
      }
      return resposta({})
    })

    renderizar()

    await usuario.click(await screen.findByRole('button', { name: 'M02, disponivel' }))

    expect(await screen.findByRole('dialog')).toBeInTheDocument()
    expect(screen.getByRole('heading', { name: 'Operadores' })).toBeInTheDocument()
    expect(screen.getByText('Tópicos')).toBeInTheDocument()
    expect(screen.getByText('Aritméticos e relacionais')).toBeInTheDocument()
    expect(screen.getByText('Contexto de mercado')).toBeInTheDocument()
    expect(screen.getByText(/Precedência e curto-circuito/)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Começar' })).toBeInTheDocument()
  })

  it('a folha prende o foco com Tab e o devolve ao no ao fechar', async () => {
    const usuario = userEvent.setup()
    travarFetch((caminho) => {
      if (caminho.includes('/api/modulos/N1-M02')) {
        return resposta({
          codigo: 'N1-M02',
          titulo: 'Operadores',
          descricao: 'Aritméticos e relacionais',
          status: 'DISPONIVEL',
          respondidos: 0,
          totalRegulares: 2,
          percentualAcerto: 0,
          bossLiberado: false,
          bossAprovado: false,
        })
      }
      if (caminho.includes('/api/trilha')) {
        return resposta(TRILHA)
      }
      return resposta({})
    })

    renderizar()

    const no = await screen.findByRole('button', { name: 'M02, disponivel' })
    await usuario.click(no)
    const dialogo = await screen.findByRole('dialog')

    // Ao abrir, o foco entra na folha (não fica atrás do overlay).
    expect(dialogo.contains(document.activeElement)).toBe(true)

    // Focáveis da folha: Fechar (primeiro) e Começar (último).
    const botaoFechar = within(dialogo).getByRole('button', { name: 'Fechar' })
    const botaoComecar = within(dialogo).getByRole('button', { name: 'Começar' })

    // Tab no último focável dá a volta para o primeiro.
    botaoComecar.focus()
    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'Tab', bubbles: true }))
    expect(document.activeElement).toBe(botaoFechar)

    // Shift+Tab no primeiro focável dá a volta para o último.
    window.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'Tab', shiftKey: true, bubbles: true }),
    )
    expect(document.activeElement).toBe(botaoComecar)

    // Escape fecha a folha e o foco volta para o nó que a abriu.
    await usuario.keyboard('{Escape}')
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(document.activeElement).toBe(no)
  })

  it('a folha de um no bloqueado explica o que falta e esconde Comecar', async () => {
    const usuario = userEvent.setup()
    travarFetch((caminho) => {
      if (caminho.includes('/api/modulos/N1-BOSS')) {
        return resposta({
          codigo: 'N1-BOSS',
          titulo: 'Chefe: Guardião da Lógica',
          descricao: '5 questões de lógica',
          status: 'BLOQUEADO',
          respondidos: 0,
          totalRegulares: 0,
          percentualAcerto: 0,
          bossLiberado: false,
          bossAprovado: false,
        })
      }
      if (caminho.includes('/api/trilha')) {
        return resposta(TRILHA)
      }
      return resposta({})
    })

    renderizar()

    await usuario.click(await screen.findByRole('button', { name: 'Chefe do mundo, bloqueado' }))

    expect(await screen.findByRole('dialog')).toBeInTheDocument()
    expect(screen.getByText('Conclua Condicionais para liberar.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Começar' })).not.toBeInTheDocument()
  })

  it('a folha de um no de mundo bloqueado cita o chefe do nivel anterior', async () => {
    const usuario = userEvent.setup()
    travarFetch((caminho) => {
      if (caminho.includes('/api/modulos/N2-M01')) {
        return resposta({
          codigo: 'N2-M01',
          titulo: 'Classes e objetos',
          descricao: 'Atributos e métodos',
          status: 'BLOQUEADO',
          respondidos: 0,
          totalRegulares: 2,
          percentualAcerto: 0,
          bossLiberado: false,
          bossAprovado: false,
        })
      }
      if (caminho.includes('/api/trilha')) {
        return resposta(TRILHA)
      }
      return resposta({})
    })

    renderizar()

    await usuario.click(await screen.findByRole('button', { name: 'M01, bloqueado' }))

    const dialogo = await screen.findByRole('dialog')
    expect(
      within(dialogo).getByText('Conclua Chefe: Guardião da Lógica para liberar.'),
    ).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Começar' })).not.toBeInTheDocument()
    expect(within(dialogo).queryByText('Contexto de mercado')).not.toBeInTheDocument()
  })
})
