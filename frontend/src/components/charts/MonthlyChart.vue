<script setup lang="ts">
import type { ChartConfiguration } from 'chart.js'
import { computed, ref } from 'vue'
import { getMonthlySummary } from '../../api/transactions'
import { EXPENSE_COLOR, INCOME_COLOR } from '../../charts'
import { addMonths, currentMonth } from '../../dates'
import { formatCompactCurrency, formatCurrency, formatMonth } from '../../format'
import { useQuery } from '../../query'
import BaseChart from './BaseChart.vue'
import ChartCard from './ChartCard.vue'
import MonthPicker from './MonthPicker.vue'

const start = ref(addMonths(currentMonth(), -5))
const end = ref(currentMonth())
const { data, error, loading, reload } = useQuery(
  () => [start.value, end.value],
  () => getMonthlySummary(start.value, end.value),
)

const empty = computed(() => data.value?.every((item) => item.income === 0 && item.expense === 0) ?? false)

const config = computed<ChartConfiguration<'bar'>>(() => {
  const months = data.value ?? []
  const bar = {
    borderRadius: 4,
    maxBarThickness: 24,
    // Aproxima as duas barras do mesmo mês
    categoryPercentage: 0.45,
    borderColor: '#fff',
    borderWidth: { left: 1, right: 1 },
  }
  return {
    type: 'bar',
    data: {
      labels: months.map((item) => formatMonth(item.month)),
      datasets: [
        { ...bar, label: 'Entradas', data: months.map((item) => item.income), backgroundColor: INCOME_COLOR },
        { ...bar, label: 'Saídas', data: months.map((item) => item.expense), backgroundColor: EXPENSE_COLOR },
      ],
    },
    options: {
      // Um único aviso com os dois valores do mês
      interaction: { mode: 'index', intersect: false },
      plugins: {
        legend: { align: 'start', labels: { boxWidth: 12, boxHeight: 12 } },
        tooltip: {
          callbacks: { label: (item) => ` ${item.dataset.label}: ${formatCurrency(item.parsed.y ?? 0)}` },
        },
      },
      scales: {
        x: { grid: { display: false } },
        y: {
          beginAtZero: true,
          border: { display: false },
          ticks: { maxTicksLimit: 6, callback: (value) => formatCompactCurrency(Number(value)) },
        },
      },
    },
  }
})
</script>

<template>
  <ChartCard
    title="Entradas e saídas por mês"
    :loading="loading"
    :error="error"
    :empty="empty"
    empty-message="Nenhuma transação neste período."
    @retry="reload"
  >
    <template #filters>
      <MonthPicker v-model="start" label="Mês inicial" />
      <MonthPicker v-model="end" label="Mês final" />
    </template>
    <template v-if="data">
      <BaseChart :config="config" :height="300" label="Gráfico de barras com as entradas e saídas de cada mês" />
      <details>
        <summary>Ver valores em tabela</summary>
        <table class="values">
          <thead>
            <tr>
              <th scope="col">Mês</th>
              <th scope="col">Entradas</th>
              <th scope="col">Saídas</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in data" :key="item.month">
              <th scope="row">{{ formatMonth(item.month) }}</th>
              <td>{{ formatCurrency(item.income) }}</td>
              <td>{{ formatCurrency(item.expense) }}</td>
            </tr>
          </tbody>
        </table>
      </details>
    </template>
  </ChartCard>
</template>

<style scoped>
details {
  margin-top: 1rem;
}

summary {
  color: #52606d;
  cursor: pointer;
}
</style>
