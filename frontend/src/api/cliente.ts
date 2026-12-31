import type { ProblemDetail } from './tipos'

export class ErroDeApi extends Error {
  readonly status: number
  readonly tipo: string

  constructor(status: number, titulo: string, detalhe: string, tipo = '') {
    super(detalhe || titulo)
    this.name = 'ErroDeApi'
    this.status = status
    this.tipo = tipo
  }
}

export async function buscar<T>(caminho: string, opcoes?: RequestInit): Promise<T> {
  const resposta = await requisitar(caminho, opcoes)
  if (resposta.status === 204) {
    throw new ErroDeApi(resposta.status, 'Resposta vazia', 'O servidor não devolveu conteúdo.')
  }
  return (await resposta.json()) as T
}

export async function buscarOpcional<T>(caminho: string): Promise<T | null> {
  const resposta = await requisitar(caminho)
  if (resposta.status === 204) {
    return null
  }
  return (await resposta.json()) as T
}

/**
 * POST que espera apenas o status — 204 sem corpo (é o caso da autoexplicação,
 * EVOLUCAO-3 E3-3). Diferente de `buscar`, aqui 204 é sucesso; não-2xx ainda
 * vira ErroDeApi.
 */
export async function enviar(caminho: string, opcoes?: RequestInit): Promise<void> {
  await requisitar(caminho, opcoes)
}

async function requisitar(caminho: string, opcoes?: RequestInit): Promise<Response> {
  let resposta: Response
  try {
    resposta = await fetch(caminho, opcoes)
  } catch {
    throw new ErroDeApi(0, 'Sem conexão', 'Não consegui falar com o servidor.')
  }

  if (resposta.ok) {
    return resposta
  }

  const problema = await lerProblema(resposta)
  throw new ErroDeApi(
    problema.status ?? resposta.status,
    problema.title ?? 'Erro na requisição',
    problema.detail ?? '',
    problema.type ?? '',
  )
}

async function lerProblema(resposta: Response): Promise<ProblemDetail> {
  try {
    return (await resposta.json()) as ProblemDetail
  } catch {
    return { status: resposta.status }
  }
}
