<script setup lang="ts">
import type { SummaryResponse } from '../api/types'
import { formatCurrency, formatDate } from '../format'

defineProps<{ summary: SummaryResponse }>()
</script>

<template>
  <dl aria-label="Resumo do mês atual">
    <div>
      <dt>Data</dt>
      <dd class="period">{{ formatDate(summary.start) }} a {{ formatDate(summary.end) }}</dd>
    </div>
    <div>
      <dt>Total</dt>
      <dd :class="{ expense: summary.balance < 0 }">{{ formatCurrency(summary.balance) }}</dd>
    </div>
    <div>
      <dt>Entrada</dt>
      <dd class="income">{{ formatCurrency(summary.income) }}</dd>
    </div>
    <div>
      <dt>Saída</dt>
      <dd class="expense">{{ formatCurrency(summary.expense) }}</dd>
    </div>
  </dl>
</template>

<style scoped>
dl {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(9rem, 1fr));
  gap: 1rem;
  margin: 0;
  padding: 1rem;
  border: 1px solid #e4e7eb;
  border-radius: 0.5rem;
  background: #fff;
}

dt {
  color: #52606d;
  font-size: 0.875rem;
}

dd {
  margin: 0.25rem 0 0;
  font-size: 1.25rem;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.period {
  font-size: 1rem;
  font-weight: 500;
}
</style>
