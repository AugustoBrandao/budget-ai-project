/** Falha ao gravar, com uma mensagem que pode ser mostrada na tela. */
export class RecorderError extends Error {}

export interface Recording {
  /** Encerra a gravação, libera o microfone e devolve o áudio. */
  stop(): Promise<Blob>
}

export async function startRecording(): Promise<Recording> {
  // Fora do localhost, o navegador só oferece o microfone em páginas HTTPS
  if (!navigator.mediaDevices?.getUserMedia || typeof MediaRecorder === 'undefined') {
    throw new RecorderError('Este navegador não permite gravar áudio nesta página.')
  }

  let stream: MediaStream
  try {
    stream = await navigator.mediaDevices.getUserMedia({ audio: true })
  } catch (cause) {
    throw new RecorderError(messageFor(cause), { cause })
  }

  const release = () => stream.getTracks().forEach((track) => track.stop())
  try {
    const recorder = new MediaRecorder(stream)
    const chunks: Blob[] = []
    recorder.addEventListener('dataavailable', (event) => chunks.push(event.data))
    const stopped = new Promise<void>((resolve) => recorder.addEventListener('stop', () => resolve()))
    recorder.start()

    return {
      async stop() {
        // Já estará parado se o microfone foi desconectado durante a gravação
        if (recorder.state !== 'inactive') {
          recorder.stop()
        }
        await stopped
        release()
        return new Blob(chunks, { type: recorder.mimeType })
      },
    }
  } catch (cause) {
    release()
    throw new RecorderError('Não foi possível iniciar a gravação.', { cause })
  }
}

function messageFor(cause: unknown): string {
  const name = cause instanceof DOMException ? cause.name : ''
  if (name === 'NotAllowedError') {
    return 'O acesso ao microfone foi negado. Libere-o nas permissões do navegador e tente de novo.'
  }
  if (name === 'NotFoundError') {
    return 'Nenhum microfone foi encontrado.'
  }
  return 'Não foi possível usar o microfone. Verifique se outro aplicativo está com ele aberto.'
}
