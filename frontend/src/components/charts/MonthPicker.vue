<script setup lang="ts">
import { computed } from 'vue'
import { currentMonth } from '../../dates'
import { MONTH_NAMES } from '../../format'

/** Firefox e Safari no computador não têm <input type="month">, por isso duas listas. */
defineProps<{ label: string }>()
/** Mês em AAAA-MM. */
const month = defineModel<string>({ required: true })

const YEARS_BACK = 10
const currentYear = Number(currentMonth().slice(0, 4))
const years = Array.from({ length: YEARS_BACK + 1 }, (_, index) => String(currentYear - index))

const year = computed({
  get: () => month.value.slice(0, 4),
  set: (value) => (month.value = `${value}-${month.value.slice(5)}`),
})
const number = computed({
  get: () => month.value.slice(5),
  set: (value) => (month.value = `${month.value.slice(0, 4)}-${value}`),
})
</script>

<template>
  <fieldset>
    <legend>{{ label }}</legend>
    <select v-model="number" aria-label="Mês">
      <option v-for="(name, index) in MONTH_NAMES" :key="name" :value="String(index + 1).padStart(2, '0')">
        {{ name }}
      </option>
    </select>
    <select v-model="year" aria-label="Ano">
      <option v-for="value in years" :key="value">{{ value }}</option>
    </select>
  </fieldset>
</template>

<style scoped>
fieldset {
  display: flex;
  gap: 0.5rem;
  margin: 0;
  padding: 0;
  border: 0;
}
</style>
