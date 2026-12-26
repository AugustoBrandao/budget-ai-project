// Mesmo fuso do backend, para "este mês" significar a mesma coisa nos dois lados.
const isoDate = new Intl.DateTimeFormat('en-CA', {
  timeZone: 'America/Sao_Paulo',
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
})

/** Mês atual em AAAA-MM. */
export function currentMonth(): string {
  return isoDate.format(new Date()).slice(0, 7)
}

/** Primeiro e último dia de um mês AAAA-MM, em AAAA-MM-DD. */
export function monthRange(month: string): { start: string; end: string } {
  const [year, number] = month.split('-').map(Number) as [number, number]
  const lastDay = new Date(Date.UTC(year, number, 0)).getUTCDate()
  return { start: `${month}-01`, end: `${month}-${String(lastDay).padStart(2, '0')}` }
}

/** Soma (ou subtrai) meses de um mês AAAA-MM. */
export function addMonths(month: string, amount: number): string {
  const [year, number] = month.split('-').map(Number) as [number, number]
  return new Date(Date.UTC(year, number - 1 + amount, 1)).toISOString().slice(0, 7)
}
