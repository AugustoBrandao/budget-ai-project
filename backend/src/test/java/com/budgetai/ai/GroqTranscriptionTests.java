package com.budgetai.ai;

import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Chama a Groq de verdade, por isso só executa quando pedido:
 * {@code RUN_GROQ_TESTS=true ./mvnw test -Dtest=GroqTranscriptionTests}
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EnabledIfEnvironmentVariable(named = "RUN_GROQ_TESTS", matches = "true")
class GroqTranscriptionTests {

	@Autowired
	private TranscriptionService service;

	@ParameterizedTest
	@ValueSource(strings = { "wav", "m4a" })
	void transcribesPortugueseAudio(String extension) throws Exception {
		var audio = new ClassPathResource("audio/gastei-45-reais-no-mercado." + extension);

		String text = service.transcribe(audio.getContentAsByteArray());

		System.out.println("Transcrição (" + extension + "): " + text);
		assertThat(text).containsIgnoringCase("gastei").contains("45").containsIgnoringCase("mercado hoje");
	}

}
