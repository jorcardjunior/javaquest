type Props = {
  className?: string
}

export function Esqueleto({ className = '' }: Props) {
  return (
    <div
      aria-hidden="true"
      className={`animate-pulse rounded-md bg-surface-2 ${className}`}
    />
  )
}

export default Esqueleto
