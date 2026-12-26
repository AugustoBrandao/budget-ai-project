<script setup lang="ts">
import type { ChartConfiguration } from 'chart.js'
import { onBeforeUnmount, onMounted, useTemplateRef, watch } from 'vue'
import { Chart } from '../../charts'

const props = defineProps<{
  config: ChartConfiguration<'bar'> | ChartConfiguration<'doughnut'>
  /** Descrição para leitores de tela; os valores ficam em uma tabela ao lado do gráfico. */
  label: string
  height: number
}>()

const canvas = useTemplateRef('canvas')
let chart: Chart | undefined

onMounted(() => {
  chart = new Chart(canvas.value!, props.config as ChartConfiguration)
})

watch(
  () => props.config,
  (config) => {
    if (chart) {
      const { data, options } = config as ChartConfiguration
      chart.data = data
      chart.options = options ?? {}
      chart.update()
    }
  },
)

onBeforeUnmount(() => chart?.destroy())
</script>

<template>
  <div class="chart" :style="{ height: `${height}px` }">
    <canvas ref="canvas" role="img" :aria-label="label" />
  </div>
</template>

<style scoped>
.chart {
  position: relative;
  min-width: 0;
}
</style>
