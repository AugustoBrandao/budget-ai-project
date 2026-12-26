import { ref, shallowRef, watch, type Ref, type ShallowRef } from 'vue'

export interface Query<T> {
  data: ShallowRef<T | undefined>
  error: Ref<string>
  loading: Ref<boolean>
  reload: () => Promise<void>
}

/** Busca dados agora e sempre que os filtros mudarem, mantendo os anteriores enquanto espera. */
export function useQuery<T>(filters: () => unknown[], fetch: () => Promise<T>): Query<T> {
  const data = shallowRef<T>()
  const error = ref('')
  const loading = ref(false)
  let latest = 0

  async function reload() {
    // Se os filtros mudarem durante a espera, só a última resposta vale
    const current = ++latest
    loading.value = true
    try {
      const result = await fetch()
      if (current === latest) {
        data.value = result
        error.value = ''
      }
    } catch (cause) {
      if (current === latest) {
        data.value = undefined
        error.value = cause instanceof Error ? cause.message : 'Algo deu errado. Tente de novo.'
      }
    } finally {
      if (current === latest) {
        loading.value = false
      }
    }
  }

  watch(filters, reload, { immediate: true })

  return { data, error, loading, reload }
}
