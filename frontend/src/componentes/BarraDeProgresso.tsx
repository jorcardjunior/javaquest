type Props = {
  valor: number
  max?: number
  rotulo: string
  texto?: string
  versao?: 'fina' | 'grossa'
  cor?: string
}

export function BarraDeProgresso({
  valor,
  max = 100,
  rotulo,
  texto,
  versao = 'fina',
  cor = 'bg-primary',
}: Props) {
  const limitado = Math.min(Math.max(valor, 0), max)
  const porcentagem = max === 0 ? 0 : (limitado / max) * 100
  const altura = versao === 'grossa' ? 'h-3' : 'h-1.5'

  return (
    <div className="w-full">
      {texto && <p className="mb-1 text-sm text-muted">{texto}</p>}
      <div
        role="progressbar"
        aria-label={rotulo}
        aria-valuemin={0}
        aria-valuemax={max}
        aria-valuenow={limitado}
        aria-valuetext={texto}
        className={`w-full overflow-hidden rounded-full bg-surface-2 ${altura}`}
      >
        <div
          className={`h-full rounded-full transition-[width] ${cor}`}
          style={{ width: `${porcentagem}%` }}
        />
      </div>
    </div>
  )
}

export default BarraDeProgresso
