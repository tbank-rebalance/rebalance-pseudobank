package com.rebalance.pseudobank.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Проверяет маршруты с реальным сервисом и тестовыми данными. */
@SpringBootTest
@AutoConfigureMockMvc
class BankApiTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void listsAccountsWithOwners() throws Exception {
		mvc.perform(get("/accounts"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", containsInAnyOrder("acc-001", "acc-002", "acc-003")))
				.andExpect(jsonPath("$[?(@.ownerId == 'owner-001')]", hasSize(2)));
	}

	@Test
	void listsNovemberOperationsByAccountAndUsesExclusiveMonthEnd() throws Exception {
		mvc.perform(get("/accounts/acc-001/transactions").param("month", "2026-11"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(106)))
				.andExpect(jsonPath("$[?(@.accountId != 'acc-001')]", hasSize(0)))
				.andExpect(jsonPath("$[0].id").value("tx-001"))
				.andExpect(jsonPath("$[0].amount").value("1250.50"))
				.andExpect(jsonPath("$[0].occurredAt").value("2026-11-01T00:00:00+04:00"))
				.andExpect(jsonPath("$[?(@.id == 'tx-004')]", hasSize(1)))
				.andExpect(jsonPath("$[?(@.id == 'tx-005' || @.id == 'tx-006')]", hasSize(0)))
				.andExpect(jsonPath("$[?(@.id == 'tx-002')].originalTransactionId", containsInAnyOrder("tx-001")));
		mvc.perform(get("/accounts/acc-001/transactions").param("month", "2026-12"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value("tx-006"));
	}

	@Test
	void transferKeepsIdAndDirectionAcrossBothStatements() throws Exception {
		for (String account : new String[] {"acc-001", "acc-002"}) {
			mvc.perform(get("/accounts/{account}/transactions", account).param("month", "2026-11"))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$[?(@.type == 'TRANSFER')].id", containsInAnyOrder("tx-003")))
					.andExpect(jsonPath("$[?(@.type == 'TRANSFER')].accountId", containsInAnyOrder(account)))
					.andExpect(jsonPath("$[?(@.type == 'TRANSFER')].sourceAccountId", containsInAnyOrder("acc-001")))
					.andExpect(
							jsonPath("$[?(@.type == 'TRANSFER')].destinationAccountId", containsInAnyOrder("acc-002")));
		}
	}

	@Test
	void distinguishesEmptyMonthUnknownAccountAndBadMonth() throws Exception {
		mvc.perform(get("/accounts/acc-001/transactions").param("month", "2027-01"))
				.andExpect(status().isOk())
				.andExpect(content().json("[]"));
		mvc.perform(get("/accounts/unknown/transactions").param("month", "2026-11"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
		mvc.perform(get("/accounts/acc-001/transactions").param("month", "2026-13"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
		mvc.perform(get("/accounts/acc-001/transactions"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}
}
