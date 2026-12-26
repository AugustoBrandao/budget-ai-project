// Iguais aos DTOs do backend, em backend/src/main/java/com/budgetai.
// Datas são textos em AAAA-MM-DD, meses em AAAA-MM e valores são números.

export const TRANSACTION_TYPES = ['ENTRADA', 'SAIDA'] as const
export type TransactionType = (typeof TRANSACTION_TYPES)[number]

export const CATEGORIES = [
  'MERCADO',
  'TRANSPORTE',
  'MORADIA',
  'SAUDE',
  'LAZER',
  'SALARIO',
  'OUTROS',
] as const
export type Category = (typeof CATEGORIES)[number]

export interface CreateTransactionRequest {
  description: string
  amount: number
  type: TransactionType
  category: Category
  date: string
}

export interface TransactionResponse {
  id: number
  description: string
  amount: number
  type: TransactionType
  category: Category
  date: string
  /** Data e hora em ISO 8601, em UTC. */
  createdAt: string
}

export interface CategoryTotal {
  category: Category
  total: number
}

export interface SummaryResponse {
  start: string
  end: string
  income: number
  expense: number
  balance: number
  expensesByCategory: CategoryTotal[]
}

export interface MonthlySummaryResponse {
  month: string
  income: number
  expense: number
}

export interface AssistantResponse {
  transcription: string
  answer: string
}

/** Filtros da listagem; todos são opcionais. */
export interface TransactionFilters {
  start?: string
  end?: string
  type?: TransactionType
  category?: Category
}
