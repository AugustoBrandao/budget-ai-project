package com.budgetai.ai;

import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

/** O modelo e o idioma ficam no application.yml, assim como o tamanho máximo do arquivo. */
@Service
public class TranscriptionService {

	private final TranscriptionModel model;

	TranscriptionService(TranscriptionModel model) {
		this.model = model;
	}

	public String transcribe(byte[] audio) {
		if (audio.length == 0) {
			throw new InvalidAudioException("O áudio está vazio.");
		}
		AudioFormat format = AudioFormat.detect(audio)
			.orElseThrow(() -> new InvalidAudioException(
					"O arquivo não é um áudio válido. Envie WAV, MP3, M4A, OGG, WEBM ou FLAC."));

		String text = model.transcribe(new NamedResource(audio, format.filename()));
		if (text == null || text.isBlank()) {
			throw new InvalidAudioException("Não foi possível entender o áudio. Tente gravar de novo.");
		}
		return text.strip();
	}

	private static final class NamedResource extends ByteArrayResource {

		private final String filename;

		NamedResource(byte[] content, String filename) {
			super(content);
			this.filename = filename;
		}

		@Override
		public String getFilename() {
			return filename;
		}

	}

}
