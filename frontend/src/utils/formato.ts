/**
 * Formatação de datas para a interface (doc 04 seção 7 — PT-BR).
 * Datas do backend chegam como AAAA-MM-DD (coluna DATE do PostgreSQL).
 */

/** AAAA-MM-DD → DD/MM/AAAA; devolve o texto original se não for data válida. */
export function formatarData(iso: string): string {
  const partes = iso.split('-')
  if (partes.length !== 3) return iso
  const [ano, mes, dia] = partes.map(Number)
  if (!Number.isInteger(ano) || !Number.isInteger(mes) || !Number.isInteger(dia)) return iso
  if (mes < 1 || mes > 12 || dia < 1 || dia > 31) return iso
  return `${String(dia).padStart(2, '0')}/${String(mes).padStart(2, '0')}/${ano}`
}
