/** Lê o texto em voz alta com o recurso do próprio navegador, quando existir. */
export function speak(text: string): void {
  if (!('speechSynthesis' in window)) {
    return
  }
  stopSpeaking()
  const utterance = new SpeechSynthesisUtterance(text)
  utterance.lang = 'pt-BR'
  window.speechSynthesis.speak(utterance)
}

export function stopSpeaking(): void {
  if ('speechSynthesis' in window) {
    window.speechSynthesis.cancel()
  }
}
