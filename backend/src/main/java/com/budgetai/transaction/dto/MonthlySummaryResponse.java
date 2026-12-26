package com.budgetai.transaction.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlySummaryResponse(YearMonth month, BigDecimal income, BigDecimal expense) {
}
