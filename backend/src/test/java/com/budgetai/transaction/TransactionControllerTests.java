package com.budgetai.transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import com.budgetai.transaction.dto.CategoryTotal;
import com.budgetai.transaction.dto.CreateTransactionRequest;
import com.budgetai.transaction.dto.MonthlySummaryResponse;
import com.budgetai.transaction.dto.SummaryResponse;
import com.budgetai.transaction.dto.TransactionResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTests {

	private static final LocalDate DATE = LocalDate.of(2026, 12, 26);

	private static final TransactionResponse MARKET = new TransactionResponse(1L, "Compras", new BigDecimal("45.00"),
			TransactionType.SAIDA, Category.MERCADO, DATE, Instant.parse("2026-12-26T15:00:00Z"));

	private static final String MARKET_JSON = """
			{"id":1,"description":"Compras","amount":45.00,"type":"SAIDA","category":"MERCADO",
			 "date":"2026-12-26","createdAt":"2026-12-26T15:00:00Z"}
			""";

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private TransactionService service;

	@Test
	void createsTransaction() throws Exception {
		given(service.create(new CreateTransactionRequest("Compras", new BigDecimal("45.00"), TransactionType.SAIDA,
				Category.MERCADO, DATE)))
			.willReturn(MARKET);

		mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content("""
				{"description":"Compras","amount":45.00,"type":"SAIDA","category":"MERCADO","date":"2026-12-26"}
				""")).andExpect(status().isCreated()).andExpect(content().json(MARKET_JSON, JsonCompareMode.STRICT));
	}

	@Test
	void returnsBusinessErrorAsBadRequest() throws Exception {
		given(service.create(any())).willThrow(new InvalidTransactionException("O valor deve ser maior que zero."));

		mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content("{\"amount\":0}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.detail").value("O valor deve ser maior que zero."));
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
			{"category":"PADARIA"}  | Valor inválido para 'category'. Use um destes: MERCADO, TRANSPORTE, MORADIA, SAUDE, LAZER, SALARIO, OUTROS.
			{"category":0}          | Valor inválido para 'category'. Use um destes: MERCADO, TRANSPORTE, MORADIA, SAUDE, LAZER, SALARIO, OUTROS.
			{"type":"GASTO"}        | Valor inválido para 'type'. Use um destes: ENTRADA, SAIDA.
			{"amount":"abc"}        | Valor inválido para 'amount'. Use um número, como 45.90.
			{"date":"26/12/2026"}   | Valor inválido para 'date'. Use uma data existente no formato AAAA-MM-DD.
			{"date":"2026-02-30"}   | Valor inválido para 'date'. Use uma data existente no formato AAAA-MM-DD.
			{"amount":              | O corpo da requisição está ausente ou não é um JSON válido.
			``                      | O corpo da requisição está ausente ou não é um JSON válido.
			""")
	void rejectsInvalidBody(String body, String message) throws Exception {
		mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.detail").value(message));
		verifyNoInteractions(service);
	}

	@Test
	void findsWithoutFilters() throws Exception {
		given(service.find(null, null, null, null)).willReturn(List.of(MARKET));

		mvc.perform(get("/transactions"))
			.andExpect(status().isOk())
			.andExpect(content().json("[" + MARKET_JSON + "]", JsonCompareMode.STRICT));
	}

	@Test
	void findsWithAllFilters() throws Exception {
		mvc.perform(get("/transactions?start=2026-12-01&end=2026-12-26&type=SAIDA&category=MERCADO"))
			.andExpect(status().isOk());

		verify(service).find(LocalDate.of(2026, 12, 1), DATE, TransactionType.SAIDA, Category.MERCADO);
	}

	@Test
	void summarizesPeriod() throws Exception {
		LocalDate start = LocalDate.of(2026, 12, 1);
		given(service.summarize(start, DATE)).willReturn(new SummaryResponse(start, DATE, new BigDecimal("3000.00"),
				new BigDecimal("45.00"), new BigDecimal("2955.00"),
				List.of(new CategoryTotal(Category.MERCADO, new BigDecimal("45.00")))));

		mvc.perform(get("/transactions/summary?start=2026-12-01&end=2026-12-26"))
			.andExpect(status().isOk())
			.andExpect(content().json("""
					{"start":"2026-12-01","end":"2026-12-26","income":3000.00,"expense":45.00,"balance":2955.00,
					 "expensesByCategory":[{"category":"MERCADO","total":45.00}]}
					""", JsonCompareMode.STRICT));
	}

	@Test
	void summarizesByMonth() throws Exception {
		YearMonth month = YearMonth.of(2026, 12);
		given(service.summarizeByMonth(month, month)).willReturn(
				List.of(new MonthlySummaryResponse(month, new BigDecimal("3000.00"), new BigDecimal("45.00"))));

		mvc.perform(get("/transactions/summary/monthly?start=2026-12&end=2026-12"))
			.andExpect(status().isOk())
			.andExpect(content().json("""
					[{"month":"2026-12","income":3000.00,"expense":45.00}]
					""", JsonCompareMode.STRICT));
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
			/transactions?type=GASTO                                 | Valor inválido para 'type'. Use um destes: ENTRADA, SAIDA.
			/transactions?start=01/12/2026                           | Valor inválido para 'start'. Use uma data existente no formato AAAA-MM-DD.
			/transactions/summary?start=2026-02-30&end=2026-12-31    | Valor inválido para 'start'. Use uma data existente no formato AAAA-MM-DD.
			/transactions/summary?start=2026-12-01                   | Informe o parâmetro 'end'.
			/transactions/summary/monthly?start=2026-13&end=2026-12  | Valor inválido para 'start'. Use um mês no formato AAAA-MM.
			""")
	void rejectsInvalidParameters(String url, String message) throws Exception {
		mvc.perform(get(url)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(message));
		verifyNoInteractions(service);
	}

}
