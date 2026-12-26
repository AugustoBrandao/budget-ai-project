package com.budgetai.transaction.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.budgetai.transaction.Category;
import com.budgetai.transaction.Transaction;
import com.budgetai.transaction.TransactionType;

public record TransactionResponse(Long id, String description, BigDecimal amount, TransactionType type,
		Category category, LocalDate date, Instant createdAt) {

	public static TransactionResponse from(Transaction transaction) {
		return new TransactionResponse(transaction.getId(), transaction.getDescription(), transaction.getAmount(),
				transaction.getType(), transaction.getCategory(), transaction.getDate(), transaction.getCreatedAt());
	}

}
