package com.budgetai.ai;

import java.util.HexFormat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.core.io.Resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class TranscriptionServiceTests {

	private static final String FLAC = "664c614300";

	@Mock
	private TranscriptionModel model;

	@InjectMocks
	private TranscriptionService service;

	@ParameterizedTest
	@CsvSource({ "524946460000000057415645, audio.wav", "49443304, audio.mp3", "fffb9000, audio.mp3",
			"0000001c667479704d344120, audio.m4a", "4f67675300, audio.ogg", "1a45dfa300, audio.webm",
			FLAC + ", audio.flac" })
	void sendsAudioWithTheDetectedExtension(String hex, String filename) throws Exception {
		byte[] audio = HexFormat.of().parseHex(hex);
		given(model.transcribe(any(Resource.class))).willReturn(" Gastei 45 reais. ");

		assertThat(service.transcribe(audio)).isEqualTo("Gastei 45 reais.");

		ArgumentCaptor<Resource> sent = ArgumentCaptor.forClass(Resource.class);
		verify(model).transcribe(sent.capture());
		assertThat(sent.getValue().getFilename()).isEqualTo(filename);
		assertThat(sent.getValue().getContentAsByteArray()).isEqualTo(audio);
	}

	@Test
	void rejectsEmptyFile() {
		assertThatExceptionOfType(InvalidAudioException.class).isThrownBy(() -> service.transcribe(new byte[0]))
			.withMessage("O áudio está vazio.");
		verifyNoInteractions(model);
	}

	/** PDF, JPEG, texto UTF-16, RIFF que não é WAVE (AVI) e arquivo de um byte. */
	@ParameterizedTest
	@ValueSource(strings = { "255044462d312e37", "ffd8ffe0", "fffe4100", "524946460000000041564920", "ff" })
	void rejectsFileThatIsNotAudio(String hex) {
		assertThatExceptionOfType(InvalidAudioException.class)
			.isThrownBy(() -> service.transcribe(HexFormat.of().parseHex(hex)))
			.withMessageStartingWith("O arquivo não é um áudio válido.");
		verifyNoInteractions(model);
	}

	@Test
	void rejectsAudioWithoutSpeech() {
		given(model.transcribe(any(Resource.class))).willReturn(" ");

		assertThatExceptionOfType(InvalidAudioException.class)
			.isThrownBy(() -> service.transcribe(HexFormat.of().parseHex(FLAC)))
			.withMessageStartingWith("Não foi possível entender o áudio.");
	}

}
