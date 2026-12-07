package com.rebalance.pseudobank.repository;

import com.rebalance.pseudobank.model.Account;
import com.rebalance.pseudobank.model.Transaction;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Repository;

/** Предоставляет тестовые счета и выписки из неизменяемого набора данных. */
@Repository
public class BankRepository {

	/** Возвращает все тестовые счета. */
	public List<Account> findAccounts() {
		return BankFixtures.ACCOUNTS;
	}

	/** Проверяет наличие счёта по его внешнему ID. */
	public boolean accountExists(String accountId) {
		return findAccounts().stream().anyMatch(account -> account.id().equals(accountId));
	}

	/** Возвращает операции счёта в полуоткрытом временном интервале. */
	public List<Transaction> findTransactions(String accountId, Instant start, Instant end) {
		return BankFixtures.TRANSACTIONS.stream()
				.filter(transaction -> transaction.belongsTo(accountId))
				.filter(transaction -> {
					var occurredAt = transaction.occurredAt().toInstant();
					return !occurredAt.isBefore(start) && occurredAt.isBefore(end);
				})
				.toList();
	}
}
