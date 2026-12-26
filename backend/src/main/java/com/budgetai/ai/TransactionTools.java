package com.budgetai.ai;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.budgetai.transaction.Category;
import com.budgetai.transaction.TransactionService;
import com.budgetai.transaction.TransactionType;
import com.budgetai.transaction.dto.CreateTransactionRequest;
import com.budgetai.transaction.dto.SummaryResponse;
import com.budgetai.transaction.dto.TransactionResponse;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * Ações que a IA pode executar. Há uma instância por comando, para saber o que foi salvo
 * mesmo que a IA falhe depois. As regras e os cálculos ficam no código, não no modelo.
 */
class TransactionTools {

	/** Evita enviar listas enormes ao modelo; os totais consideram todas as transações. */
	private static final int MAX_LISTED = 20;

	private final TransactionService service;

	private final List<TransactionResponse> created = new ArrayList<>();

	TransactionTools(TransactionService service) {
		this.service = service;
	}

	List<TransactionResponse> created() {
		return created;
	}

	@Tool(description = """
			Salva uma nova transação. Use somente quando a pessoa disser o valor. \
			Se o valor não foi dito, não chame esta ferramenta: pergunte.""")
	TransactionResponse createTransaction(
			@ToolParam(description = "Descrição curta, como 'Compras no mercado'") String description,
			@ToolParam(description = "Valor em reais dito pela pessoa, maior que zero") BigDecimal amount,
			@ToolParam(description = "SAIDA para gastos, ENTRADA para dinheiro recebido") TransactionType type,
			@ToolParam(description = "Categoria; use OUTROS se nenhuma servir") Category category,
			@ToolParam(description = "Data no formato AAAA-MM-DD; hoje, se não foi dita") LocalDate date) {
		TransactionResponse transaction = service
			.create(new CreateTransactionRequest(description, amount, type, category, date));
		created.add(transaction);
		return transaction;
	}

	@Tool(description = "Lista transações, da mais recente para a mais antiga, com os totais. Os filtros são opcionais.")
	FoundTransactions findTransactions(
			@ToolParam(required = false, description = "Data inicial, AAAA-MM-DD") LocalDate start,
			@ToolParam(required = false, description = "Data final, AAAA-MM-DD") LocalDate end,
			@ToolParam(required = false, description = "SAIDA para gastos, ENTRADA para recebimentos") TransactionType type,
			@ToolParam(required = false, description = "Categoria") Category category) {
		List<TransactionResponse> found = service.find(start, end, type, category);
		return new FoundTransactions(found.size(), sum(found, TransactionType.ENTRADA),
				sum(found, TransactionType.SAIDA), found.stream().limit(MAX_LISTED).toList());
	}

	@Tool(description = "Calcula entradas, saídas, saldo e gastos por categoria de um período.")
	SummaryResponse getSummary(@ToolParam(description = "Data inicial, AAAA-MM-DD") LocalDate start,
			@ToolParam(description = "Data final, AAAA-MM-DD") LocalDate end) {
		return service.summarize(start, end);
	}

	private static BigDecimal sum(List<TransactionResponse> transactions, TransactionType type) {
		return transactions.stream()
			.filter(transaction -> transaction.type() == type)
			.map(TransactionResponse::amount)
			.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	record FoundTransactions(int count, BigDecimal totalIncome, BigDecimal totalExpense,
			List<TransactionResponse> mostRecent) {
	}

}
