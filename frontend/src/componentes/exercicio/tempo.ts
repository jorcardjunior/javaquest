/** Formata milissegundos como minutos:segundos (ex.: 125000 → "2:05"). */
export function formatarTempo(ms: number): string {
  const segundos = Math.max(0, Math.round(ms / 1000))
  const minutos = Math.floor(segundos / 60)
  return `${minutos}:${String(segundos % 60).padStart(2, '0')}`
}
