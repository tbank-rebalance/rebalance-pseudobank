package com.rebalance.pseudobank.dto.response;

import com.rebalance.pseudobank.model.Account;

/** Счёт, передаваемый импортёру. */
public record AccountResponse(String id, String ownerId, String currency) {

	/** Преобразует тестовый счёт в представление API. */
	public static AccountResponse from(Account account) {
		return new AccountResponse(account.id(), account.ownerId(), account.currency());
	}
}
