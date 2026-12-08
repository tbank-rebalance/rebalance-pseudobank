package com.rebalance.pseudobank.repository;

import static com.rebalance.pseudobank.model.TransactionType.PURCHASE;
import static com.rebalance.pseudobank.model.TransactionType.REFUND;
import static com.rebalance.pseudobank.model.TransactionType.TOP_UP;
import static com.rebalance.pseudobank.model.TransactionType.TRANSFER;

import com.rebalance.pseudobank.model.Account;
import com.rebalance.pseudobank.model.Transaction;
import com.rebalance.pseudobank.model.TransactionType;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Воспроизводимые тестовые данные с постоянными внешними ID. */
final class BankFixtures {

	private static final String PRIMARY_ACCOUNT = "acc-001";
	private static final String SAVINGS_ACCOUNT = "acc-002";
	private static final String OTHER_ACCOUNT = "acc-003";
	private static final String RUB = "RUB";

	static final List<Account> ACCOUNTS = List.of(
			new Account(PRIMARY_ACCOUNT, "owner-001", RUB),
			new Account(SAVINGS_ACCOUNT, "owner-001", RUB),
			new Account(OTHER_ACCOUNT, "owner-002", RUB));
	static final List<Transaction> BASELINE = transactions(false);
	static final List<Transaction> UPDATED = transactions(true);

	private BankFixtures() {}

	private static List<Transaction> transactions(boolean updated) {
		var start = OffsetDateTime.parse("2026-11-01T00:00:00+04:00");
		var end = start.plusMonths(1);
		var transactions = new ArrayList<Transaction>();
		transactions.add(new Transaction(
				"tx-001",
				PRIMARY_ACCOUNT,
				new BigDecimal(updated ? "1300.50" : "1250.50"),
				RUB,
				start,
				PURCHASE,
				"Продукты",
				"5411",
				"Покупка продуктов",
				null,
				null));
		transactions.add(new Transaction(
				"tx-002",
				PRIMARY_ACCOUNT,
				new BigDecimal("250.50"),
				RUB,
				start.plusDays(4).plusHours(12),
				REFUND,
				null,
				null,
				null,
				"tx-001",
				null));
		transactions.add(new Transaction(
				"tx-003",
				PRIMARY_ACCOUNT,
				new BigDecimal("500.00"),
				RUB,
				start.plusDays(11).plusHours(10),
				TRANSFER,
				null,
				null,
				null,
				null,
				SAVINGS_ACCOUNT));
		transactions.add(simple("tx-004", PRIMARY_ACCOUNT, end.minusSeconds(1), TOP_UP, "2000.00"));
		transactions.add(simple("tx-005", PRIMARY_ACCOUNT, start.minusSeconds(1), TOP_UP, "100.00"));
		transactions.add(simple("tx-006", PRIMARY_ACCOUNT, end, TOP_UP, "100.00"));
		transactions.add(simple("tx-007", OTHER_ACCOUNT, start.plusDays(1), PURCHASE, "400.00"));
		transactions.add(simple("tx-008", SAVINGS_ACCOUNT, start.plusDays(2), REFUND, "100.00"));
		transactions.add(simple("tx-009", PRIMARY_ACCOUNT, start.plusDays(3), PURCHASE, "150.00"));
		transactions.add(simple("tx-010", PRIMARY_ACCOUNT, start.plusDays(3), PURCHASE, "150.00"));

		var merchants = List.of("Продукты", "Кафе", "Транспорт");
		var codes = List.of("5411", "5812", "4111");
		for (int index = 0; index < 200; index++) {
			int merchantIndex = index % merchants.size();
			transactions.add(new Transaction(
					"tx-demo-" + (1000 + index),
					index % 2 == 0 ? PRIMARY_ACCOUNT : SAVINGS_ACCOUNT,
					BigDecimal.valueOf(10_000L + index * 137L, 2),
					RUB,
					start.plusHours(1L + index * 3L),
					PURCHASE,
					merchants.get(merchantIndex),
					codes.get(merchantIndex),
					null,
					null,
					null));
		}

		if (updated) {
			transactions.add(simple("tx-011", PRIMARY_ACCOUNT, start.plusDays(27), PURCHASE, "325.00"));
			transactions.add(simple("tx-012", SAVINGS_ACCOUNT, start.plusDays(28), PURCHASE, "450.00"));
			transactions.add(simple("tx-013", PRIMARY_ACCOUNT, start.plusDays(29), TOP_UP, "1000.00"));
		}

		transactions.sort(Comparator.comparing(Transaction::occurredAt).thenComparing(Transaction::id));
		return List.copyOf(transactions);
	}

	private static Transaction simple(
			String id, String accountId, OffsetDateTime date, TransactionType type, String amount) {
		return new Transaction(id, accountId, new BigDecimal(amount), RUB, date, type, null, null, null, null, null);
	}
}
