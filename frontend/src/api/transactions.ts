import { client } from './client'
import type {
  AssistantResponse,
  CreateTransactionRequest,
  MonthlySummaryResponse,
  SummaryResponse,
  TransactionFilters,
  TransactionResponse,
} from './types'

/** Transcrição e IA levam mais tempo que uma consulta comum. */
const VOICE_TIMEOUT = 90_000

export async function createTransaction(request: CreateTransactionRequest): Promise<TransactionResponse> {
  const { data } = await client.post<TransactionResponse>('/transactions', request)
  return data
}

export async function findTransactions(filters: TransactionFilters = {}): Promise<TransactionResponse[]> {
  const { data } = await client.get<TransactionResponse[]>('/transactions', { params: filters })
  return data
}

/** Datas em AAAA-MM-DD. */
export async function getSummary(start: string, end: string): Promise<SummaryResponse> {
  const { data } = await client.get<SummaryResponse>('/transactions/summary', { params: { start, end } })
  return data
}

/** Meses em AAAA-MM. */
export async function getMonthlySummary(start: string, end: string): Promise<MonthlySummaryResponse[]> {
  const { data } = await client.get<MonthlySummaryResponse[]>('/transactions/summary/monthly', {
    params: { start, end },
  })
  return data
}

export async function sendVoiceCommand(audio: Blob): Promise<AssistantResponse> {
  // O navegador define o multipart/form-data ao receber um FormData
  const form = new FormData()
  form.append('audio', audio, 'comando')
  const { data } = await client.post<AssistantResponse>('/transactions/ai', form, { timeout: VOICE_TIMEOUT })
  return data
}
