package com.rebalance.pseudobank.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rebalance.pseudobank.model.Transaction;
import com.rebalance.pseudobank.model.TransactionType;
import java.time.format.DateTimeFormatter;

/** Операция в выписке запрошенного счёта. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TransactionResponse(
		String id,
		String accountId,
		String amount,
		String currency,
		String occurredAt,
		TransactionType type,
		String merchant,
		String mcc,
		String description,
		String originalTransactionId,
		String sourceAccountId,
		String destinationAccountId) {

	/** Формирует выписку с сохранением ID операции на обеих сторонах перевода. */
	public static TransactionResponse from(Transaction transaction, String requestedAccountId) {
		return new TransactionResponse(
				transaction.id(),
				requestedAccountId,
				transaction.amount().toPlainString(),
				transaction.currency(),
				transaction.occurredAt().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
				transaction.type(),
				transaction.merchant(),
				transaction.mcc(),
				transaction.description(),
				transaction.originalTransactionId(),
				transaction.type() == TransactionType.TRANSFER ? transaction.accountId() : null,
				transaction.destinationAccountId());
	}
}
