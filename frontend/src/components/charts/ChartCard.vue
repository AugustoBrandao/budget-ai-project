<script setup lang="ts">
defineProps<{ title: string; loading: boolean; error: string; empty: boolean; emptyMessage: string }>()
defineEmits<{ retry: [] }>()
</script>

<template>
  <section class="card" :aria-label="title">
    <h2>{{ title }}</h2>
    <div class="filters">
      <slot name="filters" />
    </div>
    <div class="content" :class="{ loading }" :aria-busy="loading">
      <div v-if="error" role="alert">
        <p>{{ error }}</p>
        <button type="button" @click="$emit('retry')">Tentar de novo</button>
      </div>
      <p v-else-if="empty" class="empty" role="status">{{ emptyMessage }}</p>
      <slot v-else />
    </div>
  </section>
</template>

<style scoped>
.card {
  margin-bottom: 1.5rem;
  padding: 1rem;
  border: 1px solid #e4e7eb;
  border-radius: 0.5rem;
  background: #fff;
}

h2 {
  margin: 0 0 0.75rem;
  font-size: 1.25rem;
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem 1.5rem;
  margin-bottom: 1.25rem;
}

.content {
  transition: opacity 0.15s;
}

.content.loading {
  opacity: 0.5;
}

.empty {
  padding: 2rem 0;
  color: #52606d;
  text-align: center;
}
</style>
