import { createRouter, createWebHistory } from 'vue-router'
import HomeView from './views/HomeView.vue'

declare module 'vue-router' {
  interface RouteMeta {
    title: string
  }
}

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView, meta: { title: 'Início' } },
    {
      path: '/graficos',
      name: 'charts',
      // Carregada só ao abrir, para o Chart.js não pesar na tela inicial
      component: () => import('./views/ChartsView.vue'),
      meta: { title: 'Gráficos inteligentes' },
    },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

router.afterEach((to) => {
  document.title = `${to.meta.title} | Budget AI`
})
