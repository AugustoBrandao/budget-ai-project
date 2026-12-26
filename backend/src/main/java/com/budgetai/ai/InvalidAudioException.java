package com.budgetai.ai;

/** Áudio recusado. A mensagem pode ser mostrada à pessoa usuária. */
public class InvalidAudioException extends RuntimeException {

	public InvalidAudioException(String message) {
		super(message);
	}

}
