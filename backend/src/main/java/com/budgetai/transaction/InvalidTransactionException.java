package com.budgetai.transaction;

/** Dados recusados por uma regra de negócio. A mensagem pode ser mostrada à pessoa usuária. */
public class InvalidTransactionException extends RuntimeException {

	public InvalidTransactionException(String message) {
		super(message);
	}

}
