<script setup lang="ts">
import MonthExpensesChart from '../components/charts/MonthExpensesChart.vue'
import MonthlyChart from '../components/charts/MonthlyChart.vue'
import PeriodExpensesChart from '../components/charts/PeriodExpensesChart.vue'
</script>

<template>
  <h1>Gráficos inteligentes</h1>
  <div class="charts">
    <MonthExpensesChart />
    <MonthlyChart />
    <PeriodExpensesChart />
  </div>
</template>

<style scoped>
h1 {
  margin: 0 0 1rem;
  font-size: 1.75rem;
}

/* Estilos comuns aos três gráficos */
.charts :deep(.chart-with-table) {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 17rem), 1fr));
  align-items: center;
  gap: 1.5rem;
}

.charts :deep(.values) {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9375rem;
  font-variant-numeric: tabular-nums;
}

.charts :deep(.values :is(th, td)) {
  padding: 0.5rem 0.25rem;
  border-bottom: 1px solid #e4e7eb;
  font-weight: 400;
  text-align: right;
}

.charts :deep(.values th:first-child) {
  text-align: left;
}

.charts :deep(.values :is(thead, tfoot) :is(th, td)) {
  font-weight: 600;
}

.charts :deep(:is(legend, label)) {
  color: #52606d;
  font-size: 0.875rem;
}

.charts :deep(legend) {
  margin-bottom: 0.25rem;
  padding: 0;
}

.charts :deep(label) {
  display: grid;
  gap: 0.25rem;
}

.charts :deep(:is(select, input)) {
  padding: 0.375rem 0.5rem;
  border: 1px solid #9aa5b1;
  border-radius: 0.375rem;
  background: #fff;
  color: #1f2933;
  font: inherit;
  font-size: 1rem;
}
</style>
