package com.budgetai.transaction;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Stream;

import com.budgetai.transaction.dto.CategoryTotal;
import com.budgetai.transaction.dto.CreateTransactionRequest;
import com.budgetai.transaction.dto.MonthlySummaryResponse;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTests {

	private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);

	@Mock
	private TransactionRepository repository;

	private TransactionService service;

	@BeforeEach
	void setUp() {
		// 27/12 às 02h em UTC ainda é 26/12 às 23h em São Paulo
		Clock clock = Clock.fixed(Instant.parse("2026-12-27T02:00:00Z"), ZoneId.of("America/Sao_Paulo"));
		service = new TransactionService(repository, clock);
	}

	@Test
	void createsValidTransaction() {
		given(repository.save(any())).willAnswer(call -> call.getArgument(0));

		var response = service.create(request("  Compras  ", "45.00", TransactionType.SAIDA, Category.MERCADO, TODAY));

		assertThat(response.description()).isEqualTo("Compras");
		assertThat(response.amount()).isEqualByComparingTo("45");
		assertThat(response.type()).isEqualTo(TransactionType.SAIDA);
		assertThat(response.category()).isEqualTo(Category.MERCADO);
		assertThat(response.date()).isEqualTo(TODAY);
	}

	@Test
	void acceptsSalaryAsIncome() {
		given(repository.save(any())).willAnswer(call -> call.getArgument(0));

		var response = service
			.create(request("Salário", "3000", TransactionType.ENTRADA, Category.SALARIO, TODAY));

		assertThat(response.category()).isEqualTo(Category.SALARIO);
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource
	void rejectsInvalidTransaction(String message, CreateTransactionRequest request) {
		assertThatExceptionOfType(InvalidTransactionException.class).isThrownBy(() -> service.create(request))
			.withMessage(message);
		verifyNoInteractions(repository);
	}

	static Stream<Arguments> rejectsInvalidTransaction() {
		TransactionType out = TransactionType.SAIDA;
		Category market = Category.MERCADO;
		return Stream.of(arguments("Informe a descrição.", request(null, "1", out, market, TODAY)),
				arguments("Informe a descrição.", request("   ", "1", out, market, TODAY)),
				arguments("A descrição deve ter no máximo 255 caracteres.",
						request("a".repeat(256), "1", out, market, TODAY)),
				arguments("Informe o valor.", request("a", null, out, market, TODAY)),
				arguments("O valor deve ser maior que zero.", request("a", "0.00", out, market, TODAY)),
				arguments("O valor deve ser maior que zero.", request("a", "-1", out, market, TODAY)),
				arguments("O valor deve ter no máximo duas casas decimais.",
						request("a", "1.999", out, market, TODAY)),
				arguments("O valor é maior que o permitido.", request("a", "10000000000", out, market, TODAY)),
				arguments("Informe o tipo (ENTRADA ou SAIDA).", request("a", "1", null, market, TODAY)),
				arguments("Informe a categoria.", request("a", "1", out, null, TODAY)),
				arguments("A categoria SALARIO só pode ser usada em entradas.",
						request("a", "1", out, Category.SALARIO, TODAY)),
				arguments("Informe a data.", request("a", "1", out, market, null)),
				arguments("A data não pode ser futura.", request("a", "1", out, market, TODAY.plusDays(1))));
	}

	@Test
	void summarizesPeriod() {
		LocalDate start = LocalDate.of(2026, 12, 1);
		var byCategory = List.of(new CategoryTotal(Category.MERCADO, new BigDecimal("245.00")));
		given(repository.sumByType(start, TODAY))
			.willReturn(List.of(new TypeTotal(TransactionType.SAIDA, new BigDecimal("245.00")),
					new TypeTotal(TransactionType.ENTRADA, new BigDecimal("3000.00"))));
		given(repository.sumByCategory(TransactionType.SAIDA, start, TODAY)).willReturn(byCategory);

		var summary = service.summarize(start, TODAY);

		assertThat(summary.income()).isEqualTo("3000.00");
		assertThat(summary.expense()).isEqualTo("245.00");
		assertThat(summary.balance()).isEqualTo("2755.00");
		assertThat(summary.expensesByCategory()).isEqualTo(byCategory);
	}

	@Test
	void summarizesEmptyPeriodAsZero() {
		var summary = service.summarize(TODAY, TODAY);

		assertThat(summary.income()).isEqualTo("0.00");
		assertThat(summary.expense()).isEqualTo("0.00");
		assertThat(summary.balance()).isEqualTo("0.00");
		assertThat(summary.expensesByCategory()).isEmpty();
	}

	@Test
	void monthlySummaryIncludesMonthsWithoutTransactions() {
		given(repository.sumByMonth(LocalDate.of(2025, 12, 1), LocalDate.of(2026, 2, 28)))
			.willReturn(List.of(new MonthlyTypeTotal(2025, 12, TransactionType.ENTRADA, new BigDecimal("10.00")),
					new MonthlyTypeTotal(2026, 2, TransactionType.SAIDA, new BigDecimal("5.00"))));

		var months = service.summarizeByMonth(YearMonth.of(2025, 12), YearMonth.of(2026, 2));

		BigDecimal zero = new BigDecimal("0.00");
		assertThat(months).containsExactly(
				new MonthlySummaryResponse(YearMonth.of(2025, 12), new BigDecimal("10.00"), zero),
				new MonthlySummaryResponse(YearMonth.of(2026, 1), zero, zero),
				new MonthlySummaryResponse(YearMonth.of(2026, 2), zero, new BigDecimal("5.00")));
	}

	@Test
	void rejectsInvalidPeriods() {
		LocalDate yesterday = TODAY.minusDays(1);
		YearMonth month = YearMonth.of(2026, 12);

		assertInvalid(() -> service.find(TODAY, yesterday, null, null));
		assertInvalid(() -> service.summarize(TODAY, yesterday));
		assertInvalid(() -> service.summarize(null, TODAY));
		assertInvalid(() -> service.summarize(TODAY, null));
		assertInvalid(() -> service.summarizeByMonth(month, month.minusMonths(1)));
		assertInvalid(() -> service.summarizeByMonth(null, month));
		assertInvalid(() -> service.summarizeByMonth(month, null));
		verifyNoInteractions(repository);
	}

	private static void assertInvalid(ThrowingCallable call) {
		assertThatExceptionOfType(InvalidTransactionException.class).isThrownBy(call);
	}

	private static CreateTransactionRequest request(String description, String amount, TransactionType type,
			Category category, LocalDate date) {
		return new CreateTransactionRequest(description, amount == null ? null : new BigDecimal(amount), type,
				category, date);
	}

}
