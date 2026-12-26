<script setup lang="ts">
import type { CategoryTotal } from '../../api/types'
import { CATEGORY_COLORS } from '../../charts'
import { CATEGORY_LABELS, formatCurrency, formatPercent } from '../../format'

/** Faz o papel de legenda e mostra os valores exatos. */
defineProps<{ totals: CategoryTotal[]; expense: number }>()
</script>

<template>
  <table class="values">
    <thead>
      <tr>
        <th scope="col">Categoria</th>
        <th scope="col">Valor</th>
        <th scope="col">Parte</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="item in totals" :key="item.category">
        <th scope="row">
          <span class="swatch" :style="{ background: CATEGORY_COLORS[item.category] }" />{{
            CATEGORY_LABELS[item.category]
          }}
        </th>
        <td>{{ formatCurrency(item.total) }}</td>
        <td>{{ formatPercent(item.total / expense) }}</td>
      </tr>
    </tbody>
    <tfoot>
      <tr>
        <th scope="row">Total</th>
        <td>{{ formatCurrency(expense) }}</td>
        <td></td>
      </tr>
    </tfoot>
  </table>
</template>

<style scoped>
.swatch {
  display: inline-block;
  width: 0.75rem;
  height: 0.75rem;
  margin-right: 0.5rem;
  border-radius: 2px;
}
</style>
