package com.rebalance.pseudobank.controller;

import com.rebalance.pseudobank.service.BankService;
import java.util.ArrayList;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** HTTP API тестовых счетов и выписок. */
@RestController
public class BankController {

	private final BankService service;
	private final Scenario scenario;

	/** Подключает сервис и выбранный при запуске сценарий HTTP-ответов. */
	public BankController(BankService service, @Value("${pseudobank.scenario}") Scenario scenario) {
		this.service = service;
		this.scenario = scenario;
	}

	/** Возвращает список тестовых банковских счетов. */
	@GetMapping("/accounts")
	public ResponseEntity<?> listAccounts() {
		if (scenario == Scenario.UNAVAILABLE) {
			return unavailable();
		}
		return ResponseEntity.ok(service.getAccounts());
	}

	/** Возвращает операции счёта за запрошенный календарный месяц. */
	@GetMapping("/accounts/{accountId}/transactions")
	public ResponseEntity<?> listTransactions(@PathVariable String accountId, @RequestParam String month) {
		if (scenario == Scenario.UNAVAILABLE) {
			return unavailable();
		}

		var transactions = service.getTransactions(accountId, month);
		if (scenario == Scenario.MALFORMED) {
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(Map.of("unexpected", transactions));
		}
		if (scenario == Scenario.MIXED && !transactions.isEmpty()) {
			var mixed = new ArrayList<Object>(transactions);
			var sample = transactions.getFirst();
			mixed.add(Map.of(
					"id",
					"tx-invalid-missing-amount",
					"accountId",
					accountId,
					"currency",
					sample.currency(),
					"occurredAt",
					sample.occurredAt(),
					"type",
					"PURCHASE"));
			return ResponseEntity.ok(mixed);
		}
		return ResponseEntity.ok(transactions);
	}

	private static ResponseEntity<ProblemDetail> unavailable() {
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
				.header(HttpHeaders.RETRY_AFTER, "60")
				.contentType(MediaType.APPLICATION_PROBLEM_JSON)
				.body(ProblemDetail.forStatusAndDetail(
						HttpStatus.SERVICE_UNAVAILABLE, "Псевдобанк временно недоступен."));
	}

	/** Режимы имитации ответов для тестирования импортёра. */
	public enum Scenario {
		NORMAL,
		MIXED,
		MALFORMED,
		UNAVAILABLE
	}
}
