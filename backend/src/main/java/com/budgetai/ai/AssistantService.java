package com.budgetai.ai;

import java.text.NumberFormat;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.budgetai.transaction.TransactionService;
import com.budgetai.transaction.dto.TransactionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

/** Entende um comando em português e o executa com as {@link TransactionTools}. */
@Service
public class AssistantService {

	private static final Logger log = LoggerFactory.getLogger(AssistantService.class);

	private static final Locale BRAZIL = Locale.of("pt", "BR");

	private static final String SYSTEM_PROMPT = """
			Você é o assistente de um aplicativo de controle de gastos. Hoje é %s (%s).

			Regras:
			- Responda em português do Brasil, em uma ou duas frases curtas. A resposta será lida em voz alta: \
			não use Markdown, listas, emojis nem nomes técnicos.
			- Use somente os dados devolvidos pelas ferramentas. Nunca invente nem calcule valores.
			- Para registrar uma transação, o valor precisa ter sido dito pela pessoa. Se faltar, não chame \
			nenhuma ferramenta: peça que ela repita o comando completo, com o valor. Você não se lembra dos \
			comandos anteriores.
			- Se a pessoa não disser a data, use a de hoje. "Este mês" vai do dia 1 até hoje.
			- Crie cada transação uma única vez e só diga que registrou depois que a ferramenta confirmar.
			- Ao confirmar um registro, sempre repita a descrição, o valor e a data, para a pessoa conferir.
			- Se uma ferramenta devolver um erro, explique o motivo e não tente com outros valores.
			- Escreva valores como R$ 1.234,56 e datas como 5 de março, nunca como 2026-03-05.
			- Se o pedido não for sobre as finanças da pessoa, diga o que você sabe fazer: registrar gastos e \
			entradas, listar transações e resumir um período.
			""";

	private final ChatClient chatClient;

	private final TranscriptionService transcriptionService;

	private final TransactionService transactionService;

	private final Clock clock;

	AssistantService(ChatClient chatClient, TranscriptionService transcriptionService,
			TransactionService transactionService, Clock clock) {
		this.chatClient = chatClient;
		this.transcriptionService = transcriptionService;
		this.transactionService = transactionService;
		this.clock = clock;
	}

	public AssistantResponse process(byte[] audio) {
		String transcription = transcriptionService.transcribe(audio);
		return new AssistantResponse(transcription, answer(transcription));
	}

	String answer(String command) {
		TransactionTools tools = new TransactionTools(transactionService);
		String answer;
		try {
			answer = chatClient.prompt()
				.system(systemPrompt())
				.messages(new UserMessage(command))
				.tools(tools)
				.call()
				.content();
		}
		catch (RuntimeException exception) {
			if (tools.created().isEmpty()) {
				throw exception;
			}
			// Um erro aqui faria a pessoa repetir o comando e duplicar o que já foi salvo
			log.warn("A IA falhou depois de salvar a transação", exception);
			return confirmation(tools.created());
		}
		if (answer != null && !answer.isBlank()) {
			return answer.strip();
		}
		return tools.created().isEmpty() ? "Não entendi o pedido. Tente falar de outra forma."
				: confirmation(tools.created());
	}

	private String systemPrompt() {
		LocalDate today = LocalDate.now(clock);
		return SYSTEM_PROMPT.formatted(today, today.format(DateTimeFormatter.ofPattern("EEEE", BRAZIL)));
	}

	private static String confirmation(List<TransactionResponse> created) {
		return created.stream()
			.map(transaction -> transaction.description() + ", "
					+ NumberFormat.getCurrencyInstance(BRAZIL).format(transaction.amount()))
			.collect(Collectors.joining("; ", "Registrei: ", "."));
	}

}
