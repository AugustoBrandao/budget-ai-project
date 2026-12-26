import type { Category } from './api/types'

// A API usa números e datas em AAAA-MM-DD; a formatação brasileira acontece só na tela.

const currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export function formatCurrency(value: number): string {
  return currency.format(value)
}

/** Não usa Date: "2026-12-26" seria lido em UTC e apareceria como dia 25 no Brasil. */
export function formatDate(isoDate: string): string {
  return isoDate.split('-').reverse().join('/')
}

export const CATEGORY_LABELS: Record<Category, string> = {
  MERCADO: 'Mercado',
  TRANSPORTE: 'Transporte',
  MORADIA: 'Moradia',
  SAUDE: 'Saúde',
  LAZER: 'Lazer',
  SALARIO: 'Salário',
  OUTROS: 'Outros',
}

const monthName = new Intl.DateTimeFormat('pt-BR', { month: 'long', timeZone: 'UTC' })

/** Nomes dos meses, de janeiro a dezembro. */
export const MONTH_NAMES = Array.from({ length: 12 }, (_, index) => monthName.format(new Date(Date.UTC(2000, index, 1))))

/** "2026-12" vira "dez/2026". */
export function formatMonth(month: string): string {
  const [year, number] = month.split('-') as [string, string]
  return `${MONTH_NAMES[Number(number) - 1]!.slice(0, 3)}/${year}`
}

const compactCurrency = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
  notation: 'compact',
  maximumFractionDigits: 1,
})

/** Para eixos de gráficos: "R$ 10 mil". */
export function formatCompactCurrency(value: number): string {
  return compactCurrency.format(value)
}

const percent = new Intl.NumberFormat('pt-BR', { style: 'percent', maximumFractionDigits: 1 })

export function formatPercent(fraction: number): string {
  return percent.format(fraction)
}
