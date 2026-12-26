<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { findTransactions } from './api/transactions'
import type { TransactionResponse } from './api/types'
import { CATEGORY_LABELS, formatCurrency, formatDate } from './format'

const transactions = ref<TransactionResponse[]>([])
const loading = ref(true)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    transactions.value = await findTransactions()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : 'Algo deu errado. Tente de novo.'
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <main>
    <h1>Budget AI</h1>
    <h2>Transações</h2>

    <p v-if="loading">Carregando…</p>
    <div v-else-if="error" role="alert">
      <p>{{ error }}</p>
      <button type="button" @click="load">Tentar de novo</button>
    </div>
    <p v-else-if="transactions.length === 0">Nenhuma transação registrada.</p>
    <table v-else>
      <thead>
        <tr>
          <th scope="col">Data</th>
          <th scope="col">Descrição</th>
          <th scope="col">Categoria</th>
          <th scope="col" class="amount">Valor</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="transaction in transactions" :key="transaction.id">
          <td>{{ formatDate(transaction.date) }}</td>
          <td>{{ transaction.description }}</td>
          <td>{{ CATEGORY_LABELS[transaction.category] }}</td>
          <td class="amount" :class="transaction.type === 'ENTRADA' ? 'income' : 'expense'">
            {{ transaction.type === 'ENTRADA' ? '+' : '−' }} {{ formatCurrency(transaction.amount) }}
          </td>
        </tr>
      </tbody>
    </table>
  </main>
</template>

<style scoped>
main {
  max-width: 48rem;
  margin: 0 auto;
  padding: 1.5rem 1rem;
}

table {
  width: 100%;
  border-collapse: collapse;
  background: #fff;
}

th,
td {
  padding: 0.75rem;
  border-bottom: 1px solid #e4e7eb;
  text-align: left;
}

.amount {
  text-align: right;
  white-space: nowrap;
}

.income {
  color: #0b6e4f;
}

.expense {
  color: #b42318;
}
</style>
