package com.budgetai.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SummaryResponse(LocalDate start, LocalDate end, BigDecimal income, BigDecimal expense,
		BigDecimal balance, List<CategoryTotal> expensesByCategory) {
}
