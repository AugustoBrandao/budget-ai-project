<script setup lang="ts">
import type { ChartConfiguration } from 'chart.js'
import { computed, ref } from 'vue'
import { getSummary } from '../../api/transactions'
import { CATEGORIES } from '../../api/types'
import { CATEGORY_COLORS } from '../../charts'
import { currentMonth, monthRange } from '../../dates'
import { CATEGORY_LABELS, formatCurrency } from '../../format'
import { useQuery } from '../../query'
import BaseChart from './BaseChart.vue'
import CategoryTable from './CategoryTable.vue'
import ChartCard from './ChartCard.vue'
import MonthPicker from './MonthPicker.vue'

const month = ref(currentMonth())
const { data, error, loading, reload } = useQuery(
  () => [month.value],
  () => {
    const { start, end } = monthRange(month.value)
    return getSummary(start, end)
  },
)

const config = computed<ChartConfiguration<'doughnut'>>(() => {
  // Ordem fixa das categorias, para cores parecidas não ficarem lado a lado
  const totals = [...(data.value?.expensesByCategory ?? [])].sort(
    (a, b) => CATEGORIES.indexOf(a.category) - CATEGORIES.indexOf(b.category),
  )
  return {
    type: 'doughnut',
    data: {
      labels: totals.map((item) => CATEGORY_LABELS[item.category]),
      datasets: [
        {
          data: totals.map((item) => item.total),
          backgroundColor: totals.map((item) => CATEGORY_COLORS[item.category]),
          borderColor: '#fff',
          borderWidth: totals.length > 1 ? 2 : 0,
          hoverOffset: 6,
        },
      ],
    },
    options: {
      cutout: '62%',
      layout: { padding: 6 },
      plugins: {
        // A tabela ao lado já identifica as cores
        legend: { display: false },
        tooltip: { callbacks: { label: (item) => ` ${formatCurrency(item.parsed)}` } },
      },
    },
  }
})
</script>

<template>
  <ChartCard
    title="Gastos do mês por categoria"
    :loading="loading"
    :error="error"
    :empty="data?.expensesByCategory.length === 0"
    empty-message="Nenhum gasto neste mês."
    @retry="reload"
  >
    <template #filters>
      <MonthPicker v-model="month" label="Mês e ano" />
    </template>
    <div v-if="data" class="chart-with-table">
      <BaseChart :config="config" :height="240" label="Gráfico de rosca com os gastos do mês por categoria" />
      <CategoryTable :totals="data.expensesByCategory" :expense="data.expense" />
    </div>
  </ChartCard>
</template>
