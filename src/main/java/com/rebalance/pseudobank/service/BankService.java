package com.rebalance.pseudobank.service;

import com.rebalance.pseudobank.dto.response.AccountResponse;
import com.rebalance.pseudobank.dto.response.TransactionResponse;
import com.rebalance.pseudobank.repository.BankRepository;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Применяет правила выбора счёта и расчёта границ месяца. */
@Service
public class BankService {

	private static final Pattern ACCOUNT_ID = Pattern.compile("[A-Za-z0-9_-]{1,255}");
	private static final Pattern MONTH = Pattern.compile("[0-9]{4}-(0[1-9]|1[0-2])");

	private final BankRepository repository;
	private final ZoneId zone;

	/** Создаёт сервис выписок для часового пояса псевдобанка. */
	public BankService(BankRepository repository, @Value("${pseudobank.time-zone}") String timeZone) {
		this.repository = repository;
		this.zone = ZoneId.of(timeZone);
	}

	/** Возвращает тестовые счета и их владельцев. */
	public List<AccountResponse> getAccounts() {
		return repository.findAccounts().stream().map(AccountResponse::from).toList();
	}

	/** Возвращает операции известного счёта за календарный месяц. */
	public List<TransactionResponse> getTransactions(String accountId, String month) {
		if (!ACCOUNT_ID.matcher(accountId).matches() || !MONTH.matcher(month).matches()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректный счёт или месяц");
		}
		if (!repository.accountExists(accountId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Счёт не найден");
		}

		var period = YearMonth.parse(month);
		var start = period.atDay(1).atStartOfDay(zone).toInstant();
		var end = period.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant();
		return repository.findTransactions(accountId, start, end).stream()
				.map(transaction -> TransactionResponse.from(transaction, accountId))
				.toList();
	}
}
