import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { buscar, buscarOpcional, enviar, ErroDeApi } from './cliente'

// O cliente é fino de propósito: este teste fixa o contrato com a API
// (ProblemDetail do backend, status 0 sem rede, 204 para cada função).
const fetchMock = vi.fn()

function resposta(status: number, corpo?: unknown, corpoQuebrado = false) {
  return {
    ok: status >= 200 && status < 300,
    status,
    json: corpoQuebrado
      ? () => Promise.reject(new Error('corpo inválido'))
      : () => Promise.resolve(corpo),
  }
}

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('buscar', () => {
  it('200 devolve o corpo parseado e repassa as opções do fetch', async () => {
    const corpo = { total: 3, itens: [] }
    fetchMock.mockResolvedValue(resposta(200, corpo))

    const resultado = await buscar('/api/revisao/hoje', { method: 'POST' })

    expect(resultado).toEqual(corpo)
    expect(fetchMock).toHaveBeenCalledWith('/api/revisao/hoje', { method: 'POST' })
  })

  it('204 lança ErroDeApi: resposta vazia não é conteúdo para quem espera corpo', async () => {
    fetchMock.mockResolvedValue(resposta(204))

    let capturado: unknown = null
    try {
      await buscar('/api/algo')
    } catch (erro) {
      capturado = erro
    }

    expect(capturado).toBeInstanceOf(ErroDeApi)
    expect((capturado as ErroDeApi).status).toBe(204)
    expect((capturado as ErroDeApi).message).toBe('O servidor não devolveu conteúdo.')
  })

  it('404 vira ErroDeApi com status, mensagem e tipo do ProblemDetail', async () => {
    fetchMock.mockResolvedValue(
      resposta(404, {
        status: 404,
        title: 'Módulo não encontrado',
        detail: 'O código N1-M99 não existe.',
        type: 'https://javaquest.com/erros/modulo-nao-encontrado',
      }),
    )

    let capturado: unknown = null
    try {
      await buscar('/api/modulos/N1-M99')
    } catch (erro) {
      capturado = erro
    }

    expect(capturado).toBeInstanceOf(ErroDeApi)
    expect((capturado as ErroDeApi).status).toBe(404)
    expect((capturado as ErroDeApi).message).toBe('O código N1-M99 não existe.')
    expect((capturado as ErroDeApi).tipo).toBe(
      'https://javaquest.com/erros/modulo-nao-encontrado',
    )
  })

  it('409 vira ErroDeApi com o detail do conflito', async () => {
    fetchMock.mockResolvedValue(
      resposta(409, {
        status: 409,
        title: 'Conflito',
        detail: 'Já existe uma resposta para este exercício.',
      }),
    )

    let capturado: unknown = null
    try {
      await buscar('/api/exercicios/N1-M01-001/respostas', { method: 'POST' })
    } catch (erro) {
      capturado = erro
    }

    expect(capturado).toBeInstanceOf(ErroDeApi)
    expect((capturado as ErroDeApi).status).toBe(409)
    expect((capturado as ErroDeApi).message).toBe('Já existe uma resposta para este exercício.')
  })

  it('falha de rede vira ErroDeApi com status 0', async () => {
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'))

    let capturado: unknown = null
    try {
      await buscar('/api/trilha')
    } catch (erro) {
      capturado = erro
    }

    expect(capturado).toBeInstanceOf(ErroDeApi)
    expect((capturado as ErroDeApi).status).toBe(0)
    expect((capturado as ErroDeApi).message).toBe('Não consegui falar com o servidor.')
  })

  it('erro sem ProblemDetail parseável usa o status HTTP e o título genérico', async () => {
    fetchMock.mockResolvedValue(resposta(500, undefined, true))

    let capturado: unknown = null
    try {
      await buscar('/api/trilha')
    } catch (erro) {
      capturado = erro
    }

    expect(capturado).toBeInstanceOf(ErroDeApi)
    expect((capturado as ErroDeApi).status).toBe(500)
    expect((capturado as ErroDeApi).message).toBe('Erro na requisição')
  })
})

describe('buscarOpcional', () => {
  it('200 devolve o corpo parseado', async () => {
    const corpo = { codigo: 'N1-M01' }
    fetchMock.mockResolvedValue(resposta(200, corpo))

    expect(await buscarOpcional('/api/modulos/N1-M01/proximo')).toEqual(corpo)
  })

  it('204 devolve null (não é erro: significa "não tem mais")', async () => {
    fetchMock.mockResolvedValue(resposta(204))

    expect(await buscarOpcional('/api/modulos/N1-M01/proximo')).toBeNull()
  })
})

describe('enviar', () => {
  it('204 é sucesso: devolve undefined e repassa as opções do fetch', async () => {
    fetchMock.mockResolvedValue(resposta(204))

    await expect(
      enviar('/api/exercicios/N1-M01-001/autoexplicacao', {
        method: 'POST',
        body: '{"opcao":"LEI_COM_PRESSA"}',
      }),
    ).resolves.toBeUndefined()
    expect(fetchMock).toHaveBeenCalledWith('/api/exercicios/N1-M01-001/autoexplicacao', {
      method: 'POST',
      body: '{"opcao":"LEI_COM_PRESSA"}',
    })
  })

  it('404 vira ErroDeApi (exercício sem tentativa errada)', async () => {
    fetchMock.mockResolvedValue(
      resposta(404, {
        status: 404,
        title: 'Não encontrado',
        detail: 'Nenhuma tentativa errada para autoexplicar.',
      }),
    )

    let capturado: unknown = null
    try {
      await enviar('/api/exercicios/N1-M01-001/autoexplicacao', { method: 'POST' })
    } catch (erro) {
      capturado = erro
    }

    expect(capturado).toBeInstanceOf(ErroDeApi)
    expect((capturado as ErroDeApi).status).toBe(404)
  })
})
