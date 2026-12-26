<script setup lang="ts">
import type { TransactionResponse } from '../api/types'
import { CATEGORY_LABELS, formatCurrency, formatDate } from '../format'

defineProps<{ transactions: TransactionResponse[] }>()
</script>

<template>
  <p v-if="transactions.length === 0">Nenhuma transação registrada.</p>
  <ul v-else>
    <li v-for="transaction in transactions" :key="transaction.id">
      <div class="info">
        <span class="description">{{ transaction.description }}</span>
        <span class="details">{{ CATEGORY_LABELS[transaction.category] }} · {{ formatDate(transaction.date) }}</span>
      </div>
      <span class="amount" :class="transaction.type === 'ENTRADA' ? 'income' : 'expense'">
        {{ transaction.type === 'ENTRADA' ? '+' : '−' }} {{ formatCurrency(transaction.amount) }}
      </span>
    </li>
  </ul>
</template>

<style scoped>
ul {
  margin: 0;
  padding: 0;
  border: 1px solid #e4e7eb;
  border-radius: 0.5rem;
  background: #fff;
  list-style: none;
}

li {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 0.75rem 1rem;
}

li + li {
  border-top: 1px solid #e4e7eb;
}

.info {
  min-width: 0;
}

.description {
  display: block;
  overflow-wrap: anywhere;
}

.details {
  color: #52606d;
  font-size: 0.875rem;
}

.amount {
  font-weight: 600;
  white-space: nowrap;
}
</style>
