package com.budgetai.ai;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/** Formatos aceitos pela Groq que os navegadores e gravadores costumam gerar. */
enum AudioFormat {

	WAV, MP3, M4A, OGG, WEBM, FLAC;

	/**
	 * Identifica o formato pelos primeiros bytes, porque a extensão e o tipo informados pelo
	 * cliente podem estar errados.
	 */
	static Optional<AudioFormat> detect(byte[] content) {
		if (hasText(content, 0, "RIFF") && hasText(content, 8, "WAVE")) {
			return Optional.of(WAV);
		}
		if (hasText(content, 0, "ID3") || isMp3Frame(content)) {
			return Optional.of(MP3);
		}
		if (hasText(content, 4, "ftyp")) {
			return Optional.of(M4A);
		}
		if (hasText(content, 0, "OggS")) {
			return Optional.of(OGG);
		}
		if (hasText(content, 0, "\u001A\u0045\u00DF\u00A3")) {
			return Optional.of(WEBM);
		}
		if (hasText(content, 0, "fLaC")) {
			return Optional.of(FLAC);
		}
		return Optional.empty();
	}

	/** A Groq usa a extensão do arquivo para saber o formato. */
	String filename() {
		return "audio." + name().toLowerCase();
	}

	private static boolean hasText(byte[] content, int offset, String expected) {
		byte[] bytes = expected.getBytes(StandardCharsets.ISO_8859_1);
		if (content.length < offset + bytes.length) {
			return false;
		}
		for (int i = 0; i < bytes.length; i++) {
			if (content[offset + i] != bytes[i]) {
				return false;
			}
		}
		return true;
	}

	/** Arquivo MP3 sem etiqueta ID3: começa direto com um quadro MPEG de camada III. */
	private static boolean isMp3Frame(byte[] content) {
		return content.length > 1 && (content[0] & 0xFF) == 0xFF && (content[1] & 0xE6) == 0xE2;
	}

}
