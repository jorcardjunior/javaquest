import { render } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import EditorDeCodigo from './EditorDeCodigo'

/** O Monaco fake devolvido pelo mock de `monaco.editor.create`. */
type EditorFake = {
  texto: string
  opcoes: Record<string, unknown>
  dispose: ReturnType<typeof vi.fn>
  updateOptions: ReturnType<typeof vi.fn>
  getValue: () => string
  dispararMudanca: () => void
}

const { criarMock, definirTemaMock } = vi.hoisted(() => ({
  criarMock: vi.fn(),
  definirTemaMock: vi.fn(),
}))

vi.mock('monaco-editor', () => ({
  editor: {
    create: criarMock,
    defineTheme: definirTemaMock,
  },
}))

vi.mock('monaco-editor/editor/editor.worker?worker', () => ({
  default: vi.fn(),
}))

function ultimoEditor(): EditorFake {
  const ultimo = criarMock.mock.results.at(-1)
  if (!ultimo) throw new Error('monaco.editor.create não foi chamado')
  return ultimo.value as EditorFake
}

beforeEach(() => {
  criarMock.mockReset()
  criarMock.mockImplementation((_container: HTMLElement, opcoes: Record<string, unknown>) => {
    const fake = {
      texto: String(opcoes.value ?? ''),
      opcoes: { ...opcoes },
      dispose: vi.fn(),
      updateOptions: vi.fn((novos: Record<string, unknown>) => {
        Object.assign(fake.opcoes, novos)
      }),
      getValue: vi.fn(() => fake.texto),
      mudarCallback: null as (() => void) | null,
      onDidChangeModelContent: vi.fn((callback: () => void) => {
        fake.mudarCallback = callback
        return { dispose: vi.fn() }
      }),
      dispararMudanca: () => fake.mudarCallback?.(),
    }
    return fake
  })
})

describe('EditorDeCodigo', () => {
  it('cria o editor Java com o tema do app e o valor inicial', () => {
    render(<EditorDeCodigo valor="int a = 1;" aoMudar={vi.fn()} somenteLeitura={false} />)

    expect(criarMock).toHaveBeenCalledTimes(1)
    const opcoes = criarMock.mock.calls[0]![1] as Record<string, unknown>
    expect(opcoes).toMatchObject({
      language: 'java',
      theme: 'javaquest',
      value: 'int a = 1;',
      readOnly: false,
    })
    expect(opcoes.minimap).toEqual({ enabled: false })
    expect(definirTemaMock).toHaveBeenCalledWith(
      'javaquest',
      expect.objectContaining({ base: 'vs-dark' }),
    )
  })

  it('reporta mudanças de conteúdo com o código novo', () => {
    const aoMudar = vi.fn()
    render(<EditorDeCodigo valor="int a = 1;" aoMudar={aoMudar} somenteLeitura={false} />)

    const editor = ultimoEditor()
    editor.texto = 'System.out.println("oi");'
    editor.dispararMudanca()

    expect(aoMudar).toHaveBeenCalledWith('System.out.println("oi");')
  })

  it('limpa o editor ao desmontar', () => {
    const { unmount } = render(
      <EditorDeCodigo valor="x" aoMudar={vi.fn()} somenteLeitura={false} />,
    )
    const editor = ultimoEditor()

    unmount()

    expect(editor.dispose).toHaveBeenCalledTimes(1)
  })

  it('alterna readOnly sem recriar o editor', () => {
    const { rerender } = render(
      <EditorDeCodigo valor="x" aoMudar={vi.fn()} somenteLeitura={false} />,
    )
    rerender(<EditorDeCodigo valor="x" aoMudar={vi.fn()} somenteLeitura={true} />)

    expect(criarMock).toHaveBeenCalledTimes(1)
    const editor = ultimoEditor()
    expect(editor.updateOptions).toHaveBeenCalledWith({ readOnly: true })
    expect(editor.opcoes.readOnly).toBe(true)
  })
})
