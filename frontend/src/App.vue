<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <header>
    <div class="bar">
      <span class="brand">Budget AI</span>
      <nav aria-label="Principal">
        <RouterLink :to="{ name: 'home' }">Início</RouterLink>
        <RouterLink :to="{ name: 'charts' }">Gráficos inteligentes</RouterLink>
      </nav>
    </div>
  </header>
  <main>
    <RouterView />
  </main>
</template>

<style scoped>
header {
  background: #fff;
  border-bottom: 1px solid #e4e7eb;
}

.bar,
main {
  max-width: 60rem;
  margin: 0 auto;
  padding: 0 1rem;
}

.bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  column-gap: 2rem;
}

.brand {
  padding: 0.75rem 0;
  font-size: 1.125rem;
  font-weight: 700;
}

nav {
  display: flex;
  gap: 1.25rem;
}

nav a {
  padding: 0.75rem 0;
  border-bottom: 3px solid transparent;
  color: #52606d;
  text-decoration: none;
}

nav a:hover {
  color: #1f2933;
}

nav a.router-link-exact-active {
  border-bottom-color: #0b6e4f;
  color: #0b6e4f;
  font-weight: 600;
}

main {
  padding-block: 1.5rem;
}
</style>
