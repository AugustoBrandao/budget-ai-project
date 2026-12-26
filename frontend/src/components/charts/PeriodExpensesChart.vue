<script setup lang="ts">
import type { ChartConfiguration } from 'chart.js'
import { computed, ref } from 'vue'
import { getSummary } from '../../api/transactions'
import { CATEGORY_COLORS } from '../../charts'
import { addMonths, currentMonth, monthRange } from '../../dates'
import { CATEGORY_LABELS, formatCompactCurrency, formatCurrency } from '../../format'
import { useQuery } from '../../query'
import BaseChart from './BaseChart.vue'
import CategoryTable from './CategoryTable.vue'
import ChartCard from './ChartCard.vue'

const start = ref(monthRange(addMonths(currentMonth(), -2)).start)
const end = ref(monthRange(currentMonth()).end)
const { data, error, loading, reload } = useQuery(
  () => [start.value, end.value],
  async () => {
    // O campo fica vazio enquanto a pessoa apaga ou digita a data
    if (!start.value || !end.value) {
      throw new Error('Informe a data inicial e a data final.')
    }
    return getSummary(start.value, end.value)
  },
)

const totals = computed(() => data.value?.expensesByCategory ?? [])

const config = computed<ChartConfiguration<'bar'>>(() => ({
  type: 'bar',
  data: {
    labels: totals.value.map((item) => CATEGORY_LABELS[item.category]),
    datasets: [
      {
        data: totals.value.map((item) => item.total),
        backgroundColor: totals.value.map((item) => CATEGORY_COLORS[item.category]),
        borderRadius: 4,
        maxBarThickness: 24,
      },
    ],
  },
  options: {
    indexAxis: 'y',
    plugins: {
      legend: { display: false },
      tooltip: { callbacks: { label: (item) => ` ${formatCurrency(item.parsed.x ?? 0)}` } },
    },
    scales: {
      x: {
        beginAtZero: true,
        border: { display: false },
        ticks: { maxTicksLimit: 5, maxRotation: 0, callback: (value) => formatCompactCurrency(Number(value)) },
      },
      y: { grid: { display: false } },
    },
  },
}))
</script>

<template>
  <ChartCard
    title="Gastos por categoria no período"
    :loading="loading"
    :error="error"
    :empty="data !== undefined && totals.length === 0"
    empty-message="Nenhum gasto neste período."
    @retry="reload"
  >
    <template #filters>
      <label>Data inicial <input v-model="start" type="date" max="9999-12-31" /></label>
      <label>Data final <input v-model="end" type="date" max="9999-12-31" /></label>
    </template>
    <div v-if="data" class="chart-with-table">
      <BaseChart
        :config="config"
        :height="totals.length * 40 + 40"
        label="Gráfico de barras com os gastos do período por categoria"
      />
      <CategoryTable :totals="totals" :expense="data.expense" />
    </div>
  </ChartCard>
</template>
