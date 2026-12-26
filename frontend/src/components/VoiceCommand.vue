<script setup lang="ts">
import { computed, onBeforeUnmount, ref } from 'vue'
import { sendVoiceCommand } from '../api/transactions'
import type { AssistantResponse } from '../api/types'
import { startRecording, type Recording } from '../recorder'
import { speak, stopSpeaking } from '../speech'

/** Um comando dura poucos segundos; o limite evita esquecer o microfone aberto. */
const MAX_SECONDS = 60

/** Emitido ao fim de cada comando, mesmo com erro, porque algo pode ter sido salvo. */
const emit = defineEmits<{ finished: [] }>()

type State = 'idle' | 'starting' | 'recording' | 'processing' | 'error'

const state = ref<State>('idle')
const response = ref<AssistantResponse>()
const error = ref('')

let recording: Recording | undefined
let timer: number | undefined
let unmounted = false

const busy = computed(() => state.value === 'starting' || state.value === 'processing')

const status = computed(() => {
  switch (state.value) {
    case 'starting':
      return 'Aguardando o microfone…'
    case 'recording':
      return 'Gravando… Toque para enviar.'
    case 'processing':
      return 'Processando…'
    case 'error':
      return 'Toque no microfone para tentar de novo.'
    default:
      return 'Toque no microfone e diga, por exemplo: “Gastei 45 reais no mercado hoje”.'
  }
})

function toggle() {
  return state.value === 'recording' ? finish() : start()
}

async function start() {
  // Senão o microfone gravaria a resposta anterior
  stopSpeaking()
  error.value = ''
  response.value = undefined
  state.value = 'starting'
  try {
    const started = await startRecording()
    if (unmounted) {
      void started.stop()
      return
    }
    recording = started
    state.value = 'recording'
    timer = window.setTimeout(finish, MAX_SECONDS * 1000)
  } catch (cause) {
    fail(cause)
  }
}

async function finish() {
  const current = recording
  if (!current) {
    return
  }
  recording = undefined
  window.clearTimeout(timer)
  state.value = 'processing'
  try {
    const result = await sendVoiceCommand(await current.stop())
    response.value = result
    state.value = 'idle'
    if (!unmounted) {
      speak(result.answer)
    }
  } catch (cause) {
    fail(cause)
  }
  emit('finished')
}

function fail(cause: unknown) {
  error.value = cause instanceof Error ? cause.message : 'Algo deu errado. Tente de novo.'
  state.value = 'error'
}

onBeforeUnmount(() => {
  unmounted = true
  window.clearTimeout(timer)
  void recording?.stop()
  stopSpeaking()
})
</script>

<template>
  <section class="voice" aria-label="Comando de voz">
    <button
      type="button"
      :class="state"
      :disabled="busy"
      :aria-label="state === 'recording' ? 'Parar e enviar' : 'Gravar comando'"
      @click="toggle"
    >
      <span v-if="busy" class="spinner" aria-hidden="true" />
      <svg v-else-if="state === 'recording'" viewBox="0 0 24 24" aria-hidden="true">
        <rect x="6" y="6" width="12" height="12" rx="2" />
      </svg>
      <svg v-else viewBox="0 0 24 24" aria-hidden="true">
        <path
          d="M12 15a3 3 0 0 0 3-3V6a3 3 0 0 0-6 0v6a3 3 0 0 0 3 3Zm5-3a5 5 0 0 1-10 0H5a7 7 0 0 0 6 6.92V22h2v-3.08A7 7 0 0 0 19 12h-2Z"
        />
      </svg>
    </button>

    <p v-if="error" class="error" role="alert">{{ error }}</p>
    <p class="status" role="status">{{ status }}</p>

    <div v-if="response" class="response" aria-live="polite">
      <p><strong>Você disse:</strong> {{ response.transcription }}</p>
      <p><strong>Resposta:</strong> {{ response.answer }}</p>
    </div>
  </section>
</template>

<style scoped>
.voice {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 2.5rem 0;
  text-align: center;
}

button {
  display: grid;
  place-items: center;
  width: 7rem;
  height: 7rem;
  border: 0;
  border-radius: 50%;
  background: #0b6e4f;
  color: #fff;
  cursor: pointer;
}

button:hover:enabled {
  filter: brightness(1.1);
}

button:focus-visible {
  outline: 3px solid #1f2933;
  outline-offset: 4px;
}

button:disabled {
  background: #52606d;
  cursor: progress;
}

button.recording {
  background: #b42318;
  animation: pulse 1.5s infinite;
}

svg {
  width: 3rem;
  fill: currentColor;
}

.spinner {
  width: 2.25rem;
  height: 2.25rem;
  border: 4px solid rgb(255 255 255 / 35%);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

.status {
  margin: 1rem 0 0;
  color: #52606d;
}

.error {
  margin: 1rem 0 0;
  color: #b42318;
  font-weight: 600;
}

.response {
  box-sizing: border-box;
  width: 100%;
  max-width: 36rem;
  margin-top: 1.25rem;
  padding: 0.25rem 1rem;
  border: 1px solid #e4e7eb;
  border-radius: 0.5rem;
  background: #fff;
  text-align: left;
  overflow-wrap: anywhere;
}

@keyframes pulse {
  50% {
    box-shadow: 0 0 0 1rem rgb(180 35 24 / 15%);
  }
}

@keyframes spin {
  to {
    transform: rotate(1turn);
  }
}

@media (prefers-reduced-motion: reduce) {
  button.recording {
    animation: none;
  }

  .spinner {
    animation-duration: 4s;
  }
}
</style>
