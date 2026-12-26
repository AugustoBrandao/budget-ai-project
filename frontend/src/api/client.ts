import axios from 'axios'

/** Erro com uma mensagem que pode ser mostrada na tela. */
export class ApiError extends Error {
  readonly status?: number

  constructor(message: string, status?: number, options?: ErrorOptions) {
    super(message, options)
    this.name = 'ApiError'
    this.status = status
  }
}

/** Única instância do Axios: todas as chamadas à API passam por aqui. */
export const client = axios.create({
  baseURL: '/api',
  timeout: 15_000,
})

client.interceptors.response.use(undefined, (error: unknown) => Promise.reject(toApiError(error)))

function toApiError(error: unknown): unknown {
  if (!axios.isAxiosError(error) || axios.isCancel(error)) {
    return error
  }
  const status = error.response?.status
  return new ApiError(messageFor(error.code, status, error.response?.data), status, { cause: error })
}

function messageFor(code: string | undefined, status: number | undefined, data: unknown): string {
  // O backend manda a mensagem pronta no campo "detail"
  if (typeof data === 'object' && data !== null && 'detail' in data && typeof data.detail === 'string') {
    return data.detail
  }
  // Recusado pelo Nginx, antes de chegar ao backend
  if (status === 413) {
    return 'O áudio deve ter no máximo 10 MB.'
  }
  if (code === 'ECONNABORTED' || code === 'ETIMEDOUT' || status === 504) {
    return 'O servidor demorou demais para responder. Tente de novo.'
  }
  if (status === undefined || status === 502 || status === 503) {
    return 'Não foi possível conectar ao servidor. Verifique se ele está em execução.'
  }
  return 'Algo deu errado. Tente de novo.'
}
