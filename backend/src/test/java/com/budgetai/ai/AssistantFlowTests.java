package com.budgetai.ai;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import com.budgetai.transaction.Category;
import com.budgetai.transaction.TransactionService;
import com.budgetai.transaction.TransactionType;
import com.budgetai.transaction.dto.TransactionResponse;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Percorre o fluxo inteiro com um servidor local no lugar da Groq. As transações são desfeitas ao final. */
@SpringBootTest(properties = "spring.ai.openai.max-retries=0")
@AutoConfigureMockMvc
@Transactional
class AssistantFlowTests {

	private static final LocalDate DATE = LocalDate.of(1990, 1, 10);

	private static final Queue<Reply> replies = new ArrayDeque<>();

	private static final List<String> chatRequests = new ArrayList<>();

	private static final HttpServer groq = startGroq();

	@Autowired
	private MockMvc mvc;

	@Autowired
	private TransactionService transactions;

	@DynamicPropertySource
	static void useLocalServer(DynamicPropertyRegistry registry) {
		registry.add("spring.ai.openai.base-url",
				() -> "http://" + groq.getAddress().getHostString() + ":" + groq.getAddress().getPort() + "/v1");
		registry.add("spring.ai.openai.api-key", () -> "chave-de-teste");
	}

	@BeforeEach
	void reset() {
		replies.clear();
		chatRequests.clear();
	}

	@AfterAll
	static void stopGroq() {
		groq.stop(0);
	}

	@Test
	void savesTransactionAndReturnsAnswer() throws Exception {
		replies.add(callCreate("45.00", "MERCADO"));
		replies.add(message("Registrei R$ 45,00 no mercado."));

		send().andExpect(status().isOk())
			.andExpect(jsonPath("$.transcription").value("Gastei R$ 45 no mercado."))
			.andExpect(jsonPath("$.answer").value("Registrei R$ 45,00 no mercado."));

		TransactionResponse saved = saved().getFirst();
		assertThat(saved().size()).isEqualTo(1);
		assertThat(saved.amount()).isEqualByComparingTo(new BigDecimal("45"));
		assertThat(saved.type()).isEqualTo(TransactionType.SAIDA);
		assertThat(saved.category()).isEqualTo(Category.MERCADO);
		assertThat(chatRequests.getFirst()).contains("openai/gpt-oss-20b", "Gastei R$ 45 no mercado.", "Hoje é ",
				"createTransaction", "findTransactions", "getSummary");
		// A Groq responde 400 se receber o raciocínio de volta
		assertThat(chatRequests.getLast()).contains("call_1").doesNotContain("reasoning_content");
	}

	@Test
	void sendsValidationErrorBackToTheModel() throws Exception {
		replies.add(callCreate("45.00", "SALARIO"));
		replies.add(message("Salário só pode ser uma entrada."));

		send().andExpect(status().isOk()).andExpect(jsonPath("$.answer").value("Salário só pode ser uma entrada."));

		assertThat(saved()).isEmpty();
		assertThat(chatRequests.getLast()).contains("A categoria SALARIO só pode ser usada em entradas.");
	}

	@Test
	void confirmsSavedTransactionEvenIfTheModelFailsAfterwards() throws Exception {
		replies.add(callCreate("45.00", "MERCADO"));
		replies.add(new Reply(429, "{\"error\":{\"message\":\"rate limit\"}}"));

		send().andExpect(status().isOk())
			.andExpect(jsonPath("$.answer").value(containsString("Registrei: Compras, R$")));

		assertThat(saved()).hasSize(1);
	}

	@Test
	void explainsWhenTheUsageLimitIsReached() throws Exception {
		replies.add(new Reply(429, "{\"error\":{\"message\":\"rate limit\"}}"));

		send().andExpect(status().isTooManyRequests())
			.andExpect(jsonPath("$.detail").value("O limite de uso da IA foi atingido. Tente de novo mais tarde."));
	}

	@Test
	void explainsWhenTheServiceFails() throws Exception {
		replies.add(new Reply(500, "{\"error\":{\"message\":\"detalhe interno\"}}"));

		send().andExpect(status().isBadGateway())
			.andExpect(jsonPath("$.detail")
				.value("O serviço de IA não respondeu como esperado. Tente de novo em instantes."));
	}

	@Test
	void rejectsRequestWithoutValidAudio() throws Exception {
		mvc.perform(multipart("/transactions/ai"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.detail").value("Envie o arquivo no campo 'audio'."));
		mvc.perform(multipart("/transactions/ai").file(new MockMultipartFile("audio", "a.wav", "audio/wav",
				"isto não é um áudio".getBytes(StandardCharsets.UTF_8))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.detail").value(containsString("O arquivo não é um áudio válido.")));
	}

	private ResultActions send() throws Exception {
		byte[] audio = new ClassPathResource("audio/gastei-45-reais-no-mercado.wav").getContentAsByteArray();
		return mvc.perform(multipart("/transactions/ai").file(new MockMultipartFile("audio", audio)));
	}

	private List<TransactionResponse> saved() {
		return transactions.find(DATE, DATE, null, null);
	}

	private static Reply callCreate(String amount, String category) {
		String arguments = """
				{\\"description\\":\\"Compras\\",\\"amount\\":%s,\\"type\\":\\"SAIDA\\",\\"category\\":\\"%s\\",\\"date\\":\\"%s\\"}"""
			.formatted(amount, category, DATE);
		return completion("tool_calls", """
				{"role":"assistant","content":null,"reasoning":"Preciso salvar.","tool_calls":[{"id":"call_1","type":"function",
				 "function":{"name":"createTransaction","arguments":"%s"}}]}""".formatted(arguments));
	}

	private static Reply message(String text) {
		return completion("stop", "{\"role\":\"assistant\",\"content\":\"" + text + "\"}");
	}

	private static Reply completion(String finishReason, String message) {
		return new Reply(200, """
				{"id":"1","object":"chat.completion","created":1,"model":"openai/gpt-oss-20b",
				 "choices":[{"index":0,"finish_reason":"%s","message":%s}],
				 "usage":{"prompt_tokens":1,"completion_tokens":1,"total_tokens":2}}
				""".formatted(finishReason, message));
	}

	private static HttpServer startGroq() {
		try {
			HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
			server.createContext("/v1/", exchange -> {
				String request = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
				Reply reply;
				if (exchange.getRequestURI().getPath().endsWith("/audio/transcriptions")) {
					// O Spring AI pede a transcrição como texto puro
					reply = new Reply(200, "Gastei R$ 45 no mercado.");
				}
				else {
					chatRequests.add(request);
					reply = replies.remove();
				}
				byte[] body = reply.body().getBytes(StandardCharsets.UTF_8);
				exchange.getResponseHeaders().add("Content-Type", "application/json");
				exchange.sendResponseHeaders(reply.status(), body.length);
				exchange.getResponseBody().write(body);
				exchange.close();
			});
			server.start();
			return server;
		}
		catch (IOException exception) {
			throw new IllegalStateException(exception);
		}
	}

	private record Reply(int status, String body) {
	}

}
