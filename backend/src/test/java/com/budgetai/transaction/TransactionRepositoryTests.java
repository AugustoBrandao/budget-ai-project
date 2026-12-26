package com.budgetai.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.budgetai.transaction.dto.CategoryTotal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Usa o PostgreSQL do Docker Compose. Cada teste é desfeito ao final, e as datas de 1990
 * evitam misturar os dados do teste com transações reais.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TransactionRepositoryTests {

	private static final LocalDate START = LocalDate.of(1990, 1, 1);

	private static final LocalDate END = LocalDate.of(1990, 2, 28);

	@Autowired
	private TransactionRepository repository;

	@BeforeEach
	void insertTransactions() {
		save("fora, antes", "999.00", TransactionType.SAIDA, Category.LAZER, START.minusDays(1));
		save("ônibus", "45.00", TransactionType.SAIDA, Category.TRANSPORTE, START);
		save("feira", "150.10", TransactionType.SAIDA, Category.MERCADO, LocalDate.of(1990, 1, 31));
		save("salário", "3000.00", TransactionType.ENTRADA, Category.SALARIO, LocalDate.of(1990, 2, 1));
		save("mercado", "49.90", TransactionType.SAIDA, Category.MERCADO, END);
		save("fora, depois", "999.00", TransactionType.SAIDA, Category.LAZER, END.plusDays(1));
	}

	@Test
	void databaseFillsIdAndCreatedAt() {
		Transaction saved = save("a", "1.00", TransactionType.SAIDA, Category.OUTROS, START);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
	}

	@Test
	void sumsByType() {
		assertThat(repository.sumByType(START, END)).containsExactlyInAnyOrder(
				new TypeTotal(TransactionType.ENTRADA, new BigDecimal("3000.00")),
				new TypeTotal(TransactionType.SAIDA, new BigDecimal("245.00")));
	}

	@Test
	void sumsByCategoryFromHighestToLowest() {
		assertThat(repository.sumByCategory(TransactionType.SAIDA, START, END)).containsExactly(
				new CategoryTotal(Category.MERCADO, new BigDecimal("200.00")),
				new CategoryTotal(Category.TRANSPORTE, new BigDecimal("45.00")));
	}

	@Test
	void sumsByMonth() {
		assertThat(repository.sumByMonth(START, END)).containsExactlyInAnyOrder(
				new MonthlyTypeTotal(1990, 1, TransactionType.SAIDA, new BigDecimal("195.10")),
				new MonthlyTypeTotal(1990, 2, TransactionType.ENTRADA, new BigDecimal("3000.00")),
				new MonthlyTypeTotal(1990, 2, TransactionType.SAIDA, new BigDecimal("49.90")));
	}

	@Test
	void appliesOnlyTheGivenFilters() {
		assertThat(find(START, END, null, null)).containsExactlyInAnyOrder("ônibus", "feira", "salário", "mercado");
		assertThat(find(START, END, TransactionType.ENTRADA, null)).containsExactly("salário");
		assertThat(find(START, END, null, Category.MERCADO)).containsExactlyInAnyOrder("feira", "mercado");
		assertThat(find(null, START, null, null)).contains("fora, antes", "ônibus").doesNotContain("feira");
		assertThat(find(END, null, null, null)).contains("mercado", "fora, depois").doesNotContain("salário");
		assertThat(find(null, null, null, null)).contains("fora, antes", "salário", "fora, depois");
	}

	private List<String> find(LocalDate start, LocalDate end, TransactionType type, Category category) {
		return repository.findAll(TransactionSpecifications.withFilters(start, end, type, category))
			.stream()
			.map(Transaction::getDescription)
			.toList();
	}

	private Transaction save(String description, String amount, TransactionType type, Category category,
			LocalDate date) {
		return repository.saveAndFlush(new Transaction(description, new BigDecimal(amount), type, category, date));
	}

}
