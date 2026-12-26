<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { findTransactions, getSummary } from '../api/transactions'
import type { SummaryResponse, TransactionResponse } from '../api/types'
import MonthSummary from '../components/MonthSummary.vue'
import TransactionList from '../components/TransactionList.vue'
import VoiceCommand from '../components/VoiceCommand.vue'
import { currentMonth, monthRange } from '../dates'

const MAX_LISTED = 10

const summary = ref<SummaryResponse>()
const transactions = ref<TransactionResponse[]>([])
const error = ref('')

/** Mantém os dados atuais na tela enquanto busca os novos. */
async function load() {
  const { start, end } = monthRange(currentMonth())
  try {
    const [newSummary, found] = await Promise.all([getSummary(start, end), findTransactions()])
    summary.value = newSummary
    transactions.value = found.slice(0, MAX_LISTED)
    error.value = ''
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : 'Algo deu errado. Tente de novo.'
  }
}

onMounted(load)
</script>

<template>
  <h1 class="visually-hidden">Início</h1>

  <div v-if="error" class="load-error" role="alert">
    <p>{{ error }}</p>
    <button type="button" @click="load">Atualizar</button>
  </div>
  <MonthSummary v-if="summary" :summary="summary" />
  <p v-else-if="!error">Carregando…</p>

  <VoiceCommand @finished="load" />

  <section v-if="summary">
    <h2>Transações recentes</h2>
    <TransactionList :transactions="transactions" />
  </section>
</template>

<style scoped>
h2 {
  margin: 0 0 0.75rem;
  font-size: 1.25rem;
}

.load-error {
  margin-bottom: 1rem;
}
</style>
