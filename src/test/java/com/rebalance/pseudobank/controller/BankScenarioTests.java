package com.rebalance.pseudobank.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.rebalance.pseudobank.controller.BankController.Scenario;
import com.rebalance.pseudobank.repository.BankRepository;
import com.rebalance.pseudobank.service.BankService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Проверяет режимы, которые имитируют сбои банковского источника. */
class BankScenarioTests {

	@Test
	void mixedResponseAddsAnOperationWithoutAmount() throws Exception {
		mvcFor(Scenario.MIXED)
				.perform(get("/accounts/acc-001/transactions").param("month", "2026-11"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(107)))
				.andExpect(jsonPath("$[106].id").value("tx-invalid-missing-amount"))
				.andExpect(jsonPath("$[106].amount").doesNotHaveJsonPath());
	}

	@Test
	void malformedResponseReturnsAnObjectInsteadOfAList() throws Exception {
		mvcFor(Scenario.MALFORMED)
				.perform(get("/accounts/acc-001/transactions").param("month", "2026-11"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$").isMap());
	}

	@Test
	void unavailableResponseIncludesRetryAfterAndProblemDetails() throws Exception {
		var mvc = mvcFor(Scenario.UNAVAILABLE);
		mvc.perform(get("/accounts"))
				.andExpect(status().isServiceUnavailable())
				.andExpect(header().string(HttpHeaders.RETRY_AFTER, "60"))
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(503));
		mvc.perform(get("/accounts/acc-001/transactions").param("month", "2026-11"))
				.andExpect(status().isServiceUnavailable())
				.andExpect(header().string(HttpHeaders.RETRY_AFTER, "60"));
	}

	private static MockMvc mvcFor(Scenario scenario) {
		var service = new BankService(new BankRepository(BankRepository.Dataset.BASELINE), "Europe/Saratov");
		return MockMvcBuilders.standaloneSetup(new BankController(service, scenario))
				.build();
	}
}
