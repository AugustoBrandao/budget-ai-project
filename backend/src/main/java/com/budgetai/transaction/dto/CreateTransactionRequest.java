package com.budgetai.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.budgetai.transaction.Category;
import com.budgetai.transaction.TransactionType;

public record CreateTransactionRequest(String description, BigDecimal amount, TransactionType type,
		Category category, LocalDate date) {
}
