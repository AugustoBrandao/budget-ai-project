package com.budgetai.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.stream.Collectors;

import com.budgetai.ai.InvalidAudioException;
import com.budgetai.transaction.InvalidTransactionException;
import com.openai.errors.OpenAIException;
import com.openai.errors.RateLimitException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.unit.DataSize;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.databind.exc.MismatchedInputException;

/**
 * Devolve os erros no formato ProblemDetail, com a mensagem para a pessoa usuária no
 * campo "detail".
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private final DataSize maxFileSize;

	ApiExceptionHandler(@Value("${spring.servlet.multipart.max-file-size}") DataSize maxFileSize) {
		this.maxFileSize = maxFileSize;
	}

	@ExceptionHandler({ InvalidTransactionException.class, InvalidAudioException.class })
	ProblemDetail handleInvalidInput(RuntimeException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler
	ProblemDetail handleAiRateLimit(RateLimitException exception) {
		logger.warn("Limite de uso da IA atingido: " + exception.getMessage());
		return ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS,
				"O limite de uso da IA foi atingido. Tente de novo mais tarde.");
	}

	@ExceptionHandler
	ProblemDetail handleAiFailure(OpenAIException exception) {
		logger.error("Falha ao chamar a IA", exception);
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
				"O serviço de IA não respondeu como esperado. Tente de novo em instantes.");
	}

	@Override
	protected ResponseEntity<Object> handleMissingServletRequestPart(MissingServletRequestPartException exception,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		return respond(exception, "Envie o arquivo no campo '" + exception.getRequestPartName() + "'.", headers,
				status, request);
	}

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		String detail = "O corpo da requisição está ausente ou não é um JSON válido.";
		if (exception.getCause() instanceof MismatchedInputException cause && !cause.getPath().isEmpty()) {
			detail = invalidValue(cause.getPath().getLast().getPropertyName(), cause.getTargetType());
		}
		return respond(exception, detail, headers, status, request);
	}

	@Override
	protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException exception, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		return respond(exception, invalidValue(exception.getPropertyName(), exception.getRequiredType()), headers,
				status, request);
	}

	@Override
	protected ResponseEntity<Object> handleMissingServletRequestParameter(
			MissingServletRequestParameterException exception, HttpHeaders headers, HttpStatusCode status,
			WebRequest request) {
		return respond(exception, "Informe o parâmetro '" + exception.getParameterName() + "'.", headers, status,
				request);
	}

	@Override
	protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException exception,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		return respond(exception, "O áudio deve ter no máximo " + maxFileSize.toMegabytes() + " MB.", headers,
				status, request);
	}

	private ResponseEntity<Object> respond(Exception exception, String detail, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		return handleExceptionInternal(exception, ProblemDetail.forStatusAndDetail(status, detail), headers, status,
				request);
	}

	private static String invalidValue(String name, Class<?> type) {
		return "Valor inválido para '" + name + "'." + hint(type);
	}

	private static String hint(Class<?> type) {
		if (type == null) {
			return "";
		}
		if (type.isEnum()) {
			return Arrays.stream(type.getEnumConstants())
				.map(Object::toString)
				.collect(Collectors.joining(", ", " Use um destes: ", "."));
		}
		if (type == LocalDate.class) {
			return " Use uma data existente no formato AAAA-MM-DD.";
		}
		if (type == YearMonth.class) {
			return " Use um mês no formato AAAA-MM.";
		}
		if (type == BigDecimal.class) {
			return " Use um número, como 45.90.";
		}
		return "";
	}

}
