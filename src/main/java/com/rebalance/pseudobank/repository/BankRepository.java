package com.rebalance.pseudobank.repository;

import com.rebalance.pseudobank.model.Account;
import com.rebalance.pseudobank.model.Transaction;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

/** Предоставляет тестовые счета и выписки из неизменяемого набора данных. */
@Repository
public class BankRepository {

	private final List<Transaction> transactions;

	/** Выбирает версию набора операций при запуске сервиса. */
	public BankRepository(@Value("${pseudobank.dataset}") Dataset dataset) {
		this.transactions = switch (dataset) {
			case BASELINE -> BankFixtures.BASELINE;
			case UPDATED -> BankFixtures.UPDATED;
		};
	}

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
		return transactions.stream()
				.filter(transaction -> transaction.belongsTo(accountId))
				.filter(transaction -> {
					var occurredAt = transaction.occurredAt().toInstant();
					return !occurredAt.isBefore(start) && occurredAt.isBefore(end);
				})
				.toList();
	}

	/** Версии выписок для проверки повторного импорта. */
	public enum Dataset {
		BASELINE,
		UPDATED
	}
}
