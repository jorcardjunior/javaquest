import * as monaco from 'monaco-editor'
import EditorWorker from 'monaco-editor/editor/editor.worker?worker'
import { useEffect, useRef } from 'react'

// Tema com a paleta do app (tokens de index.css): code-bg #0f151d,
// texto #e6edf3, cursor primário #f89820, números de linha #8b9bb0,
// linha atual surface #121923 e seleção border #263243.
const TEMA = 'javaquest'

type Props = {
  /** Código inicial (o esqueleto). Para trocar de exercício o pai remonta (key). */
  valor: string
  aoMudar: (codigo: string) => void
  somenteLeitura: boolean
  altura?: number
}

export function EditorDeCodigo({ valor, aoMudar, somenteLeitura, altura = 360 }: Props) {
  const container = useRef<HTMLDivElement>(null)
  const editor = useRef<monaco.editor.IStandaloneCodeEditor | null>(null)
  const aoMudarRef = useRef(aoMudar)

  useEffect(() => {
    aoMudarRef.current = aoMudar
  }, [aoMudar])

  useEffect(() => {
    const no = container.current
    if (!no) return

    // Worker empacotado pelo Vite (nada de CDN — o estudo funciona offline,
    // DECISOES passo 2.4) e tema do app, definidos antes do primeiro create.
    // Redefinir o mesmo nome é sobreescrita segura (HMR/múltiplas montagens).
    self.MonacoEnvironment = {
      getWorker: () => new EditorWorker(),
    }
    monaco.editor.defineTheme(TEMA, {
      base: 'vs-dark',
      inherit: true,
      rules: [],
      colors: {
        'editor.background': '#0f151d',
        'editor.foreground': '#e6edf3',
        'editorCursor.foreground': '#f89820',
        'editorLineNumber.foreground': '#8b9bb0',
        'editor.lineHighlightBackground': '#121923',
        'editor.selectionBackground': '#263243',
      },
    })

    const instancia = monaco.editor.create(no, {
      value: valor,
      language: 'java',
      theme: TEMA,
      readOnly: somenteLeitura,
      ariaLabel: 'Editor de código Java',
      fontSize: 14,
      fontFamily: "'JetBrains Mono', ui-monospace, monospace",
      minimap: { enabled: false },
      scrollBeyondLastLine: false,
      automaticLayout: true,
      tabSize: 4,
    })
    editor.current = instancia
    const assinatura = instancia.onDidChangeModelContent(() => {
      aoMudarRef.current(instancia.getValue())
    })
    return () => {
      assinatura.dispose()
      instancia.dispose()
      editor.current = null
    }
    // Só na montagem, de propósito: `valor` é o valor inicial e o Monaco
    // gerencia o conteúdo a partir daí. Trocar de exercício remonta o
    // componente (key no pai); recriar aqui perderia o cursor a cada tecla.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    editor.current?.updateOptions({ readOnly: somenteLeitura })
  }, [somenteLeitura])

  return (
    <div
      ref={container}
      className="overflow-hidden rounded-md border border-border"
      style={{ height: altura }}
    />
  )
}

export default EditorDeCodigo
