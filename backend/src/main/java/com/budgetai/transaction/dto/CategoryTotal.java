package com.budgetai.transaction.dto;

import java.math.BigDecimal;

import com.budgetai.transaction.Category;

public record CategoryTotal(Category category, BigDecimal total) {
}
