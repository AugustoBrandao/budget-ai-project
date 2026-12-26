package com.budgetai.transaction;

import java.math.BigDecimal;

record TypeTotal(TransactionType type, BigDecimal total) {
}
