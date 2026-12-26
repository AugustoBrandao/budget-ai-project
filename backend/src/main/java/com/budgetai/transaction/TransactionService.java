package com.budgetai.transaction;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import com.budgetai.transaction.dto.CreateTransactionRequest;
import com.budgetai.transaction.dto.MonthlySummaryResponse;
import com.budgetai.transaction.dto.SummaryResponse;
import com.budgetai.transaction.dto.TransactionResponse;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Concentra as regras de negócio, para que valham tanto para os endpoints REST quanto
 * para as ferramentas usadas pela IA.
 */
@Service
@Transactional(readOnly = true)
public class TransactionService {

	private static final int MAX_DESCRIPTION_LENGTH = 255;

	private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999.99");

	private static final BigDecimal ZERO = new BigDecimal("0.00");

	private static final Sort MOST_RECENT_FIRST = Sort.by(Sort.Direction.DESC, "date", "id");

	private final TransactionRepository repository;

	private final Clock clock;

	TransactionService(TransactionRepository repository, Clock clock) {
		this.repository = repository;
		this.clock = clock;
	}

	@Transactional
	public TransactionResponse create(CreateTransactionRequest request) {
		validate(request);
		Transaction transaction = new Transaction(request.description().strip(), request.amount(), request.type(),
				request.category(), request.date());
		return TransactionResponse.from(repository.save(transaction));
	}

	/** Todos os filtros são opcionais. */
	public List<TransactionResponse> find(LocalDate start, LocalDate end, TransactionType type, Category category) {
		if (start != null && end != null) {
			validateOrder(start.isAfter(end));
		}
		return repository.findAll(TransactionSpecifications.withFilters(start, end, type, category), MOST_RECENT_FIRST)
			.stream()
			.map(TransactionResponse::from)
			.toList();
	}

	public SummaryResponse summarize(LocalDate start, LocalDate end) {
		require(start, "a data inicial");
		require(end, "a data final");
		validateOrder(start.isAfter(end));

		BigDecimal income = ZERO;
		BigDecimal expense = ZERO;
		for (TypeTotal item : repository.sumByType(start, end)) {
			switch (item.type()) {
				case ENTRADA -> income = item.total();
				case SAIDA -> expense = item.total();
			}
		}
		return new SummaryResponse(start, end, income, expense, income.subtract(expense),
				repository.sumByCategory(TransactionType.SAIDA, start, end));
	}

	/** Inclui os meses sem transações, com valores zerados. */
	public List<MonthlySummaryResponse> summarizeByMonth(YearMonth start, YearMonth end) {
		require(start, "o mês inicial");
		require(end, "o mês final");
		validateOrder(start.isAfter(end));

		List<MonthlyTypeTotal> totals = repository.sumByMonth(start.atDay(1), end.atEndOfMonth());
		List<MonthlySummaryResponse> months = new ArrayList<>();
		for (YearMonth month = start; !month.isAfter(end); month = month.plusMonths(1)) {
			months.add(new MonthlySummaryResponse(month, totalOf(totals, month, TransactionType.ENTRADA),
					totalOf(totals, month, TransactionType.SAIDA)));
		}
		return months;
	}

	private static BigDecimal totalOf(List<MonthlyTypeTotal> totals, YearMonth month, TransactionType type) {
		return totals.stream()
			.filter(item -> item.type() == type && YearMonth.of(item.year(), item.month()).equals(month))
			.map(MonthlyTypeTotal::total)
			.findFirst()
			.orElse(ZERO);
	}

	private void validate(CreateTransactionRequest request) {
		if (request.description() == null || request.description().isBlank()) {
			throw new InvalidTransactionException("Informe a descrição.");
		}
		if (request.description().strip().length() > MAX_DESCRIPTION_LENGTH) {
			throw new InvalidTransactionException(
					"A descrição deve ter no máximo " + MAX_DESCRIPTION_LENGTH + " caracteres.");
		}
		require(request.amount(), "o valor");
		if (request.amount().signum() <= 0) {
			throw new InvalidTransactionException("O valor deve ser maior que zero.");
		}
		if (request.amount().stripTrailingZeros().scale() > 2) {
			throw new InvalidTransactionException("O valor deve ter no máximo duas casas decimais.");
		}
		if (request.amount().compareTo(MAX_AMOUNT) > 0) {
			throw new InvalidTransactionException("O valor é maior que o permitido.");
		}
		require(request.type(), "o tipo (ENTRADA ou SAIDA)");
		require(request.category(), "a categoria");
		if (request.category() == Category.SALARIO && request.type() != TransactionType.ENTRADA) {
			throw new InvalidTransactionException("A categoria SALARIO só pode ser usada em entradas.");
		}
		require(request.date(), "a data");
		if (request.date().isAfter(LocalDate.now(clock))) {
			throw new InvalidTransactionException("A data não pode ser futura.");
		}
	}

	private static void require(Object value, String name) {
		if (value == null) {
			throw new InvalidTransactionException("Informe " + name + ".");
		}
	}

	private static void validateOrder(boolean startAfterEnd) {
		if (startAfterEnd) {
			throw new InvalidTransactionException("O início do período não pode ser depois do fim.");
		}
	}

}
