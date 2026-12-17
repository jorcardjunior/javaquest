type Props = {
  codigo: string
  rotulo?: string
  linhaDestacada?: number
  className?: string
}

export function BlocoDeCodigo({ codigo, rotulo = 'Código Java', linhaDestacada, className = '' }: Props) {
  const linhas = codigo.replace(/\n+$/, '').split('\n')

  return (
    <figure className={`m-0 overflow-hidden rounded-md border border-border bg-code-bg ${className}`}>
      <pre
        aria-label={rotulo}
        tabIndex={0}
        className="m-0 overflow-x-auto p-4 text-sm leading-6 text-text"
      >
        <code className="font-mono">
          {linhas.map((linha, indice) => {
            const numero = indice + 1
            const destacada = linhaDestacada === numero
            return (
              <span
                key={numero}
                className={`flex ${destacada ? 'border-l-2 border-warning bg-warning/10 pl-2' : ''}`}
              >
                <span
                  aria-hidden="true"
                  className="mr-4 w-6 shrink-0 select-none text-right text-muted"
                >
                  {numero}
                </span>
                <span className="whitespace-pre">{linha || ' '}</span>
              </span>
            )
          })}
        </code>
      </pre>
    </figure>
  )
}

export default BlocoDeCodigo
