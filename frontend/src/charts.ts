import {
  ArcElement,
  BarController,
  BarElement,
  CategoryScale,
  Chart,
  DoughnutController,
  Legend,
  LinearScale,
  Tooltip,
} from 'chart.js'
import type { Category } from './api/types'

Chart.register(
  ArcElement,
  BarController,
  BarElement,
  CategoryScale,
  DoughnutController,
  Legend,
  LinearScale,
  Tooltip,
)

Chart.defaults.font.family = 'system-ui, sans-serif'
Chart.defaults.font.size = 13
Chart.defaults.color = '#52606d'
Chart.defaults.borderColor = '#e4e7eb'
Chart.defaults.maintainAspectRatio = false
if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
  Chart.defaults.animation = false
}

export { Chart }

/** A cor pertence à categoria: não muda com o filtro nem de um gráfico para outro. */
export const CATEGORY_COLORS: Record<Category, string> = {
  MERCADO: '#257de0',
  TRANSPORTE: '#f47230',
  MORADIA: '#00b894',
  SAUDE: '#f2a600',
  LAZER: '#ee7fac',
  OUTROS: '#7b8794',
  // Só existe em entradas, então não aparece nos gráficos de gastos
  SALARIO: '#008a17',
}

/** Verde e vermelho como no resto do aplicativo, em tons distinguíveis por pessoas daltônicas. */
export const INCOME_COLOR = '#00a884'
export const EXPENSE_COLOR = '#b42318'
