package com.budgetai.transaction;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import com.budgetai.transaction.dto.CreateTransactionRequest;
import com.budgetai.transaction.dto.MonthlySummaryResponse;
import com.budgetai.transaction.dto.SummaryResponse;
import com.budgetai.transaction.dto.TransactionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
class TransactionController {

	private final TransactionService service;

	TransactionController(TransactionService service) {
		this.service = service;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	TransactionResponse create(@RequestBody CreateTransactionRequest request) {
		return service.create(request);
	}

	@GetMapping
	List<TransactionResponse> find(@RequestParam(required = false) LocalDate start,
			@RequestParam(required = false) LocalDate end, @RequestParam(required = false) TransactionType type,
			@RequestParam(required = false) Category category) {
		return service.find(start, end, type, category);
	}

	@GetMapping("/summary")
	SummaryResponse summarize(@RequestParam LocalDate start, @RequestParam LocalDate end) {
		return service.summarize(start, end);
	}

	@GetMapping("/summary/monthly")
	List<MonthlySummaryResponse> summarizeByMonth(@RequestParam YearMonth start, @RequestParam YearMonth end) {
		return service.summarizeByMonth(start, end);
	}

}
