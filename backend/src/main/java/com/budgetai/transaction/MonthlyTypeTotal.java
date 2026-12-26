package com.budgetai.transaction;

import java.math.BigDecimal;

record MonthlyTypeTotal(int year, int month, TransactionType type, BigDecimal total) {
}
