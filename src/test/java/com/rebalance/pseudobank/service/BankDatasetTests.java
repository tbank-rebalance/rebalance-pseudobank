package com.rebalance.pseudobank.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.rebalance.pseudobank.dto.response.AccountResponse;
import com.rebalance.pseudobank.dto.response.TransactionResponse;
import com.rebalance.pseudobank.repository.BankRepository;
import com.rebalance.pseudobank.repository.BankRepository.Dataset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Проверяет данные, которые получает импортёр при смене версии выписки. */
class BankDatasetTests {

	@Test
	void updatedDatasetKeepsOriginalIdsAndAddsThreeOperations() {
		var baseline = new BankService(new BankRepository(Dataset.BASELINE), "Europe/Saratov");
		var updated = new BankService(new BankRepository(Dataset.UPDATED), "Europe/Saratov");

		assertThat(updated.getAccounts()).isEqualTo(baseline.getAccounts());
		var original = novemberTransactions(baseline);
		var revised = novemberTransactions(updated);

		assertThat(novemberTransactions(baseline)).isEqualTo(original);
		assertThat(original).hasSize(207);
		assertThat(revised).hasSize(210).containsKeys(original.keySet().toArray(String[]::new));
		assertThat(revised.keySet().stream().filter(id -> !original.containsKey(id)))
				.containsExactlyInAnyOrder("tx-011", "tx-012", "tx-013");
		assertThat(original.get("tx-001").getFirst().amount()).isEqualTo("1250.50");
		assertThat(revised.get("tx-001").getFirst().amount()).isEqualTo("1300.50");
		assertThat(original.entrySet().stream().filter(entry -> !entry.getKey().equals("tx-001")))
				.allSatisfy(entry -> assertThat(revised.get(entry.getKey())).isEqualTo(entry.getValue()));
	}

	private static Map<String, List<TransactionResponse>> novemberTransactions(BankService service) {
		return service.getAccounts().stream()
				.filter(account -> account.ownerId().equals("owner-001"))
				.map(AccountResponse::id)
				.flatMap(id -> service.getTransactions(id, "2026-11").stream())
				.collect(Collectors.groupingBy(TransactionResponse::id));
	}
}
