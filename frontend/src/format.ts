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
