package com.rebalance.pseudobank.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Банковская операция с основным счётом и, для перевода, счётом получателя. */
public record Transaction(
		String id,
		String accountId,
		BigDecimal amount,
		String currency,
		OffsetDateTime occurredAt,
		TransactionType type,
		String merchant,
		String mcc,
		String description,
		String originalTransactionId,
		String destinationAccountId) {

	/** Проверяет, видна ли операция в выписке указанного счёта. */
	public boolean belongsTo(String requestedAccountId) {
		return accountId.equals(requestedAccountId) || requestedAccountId.equals(destinationAccountId);
	}
}
