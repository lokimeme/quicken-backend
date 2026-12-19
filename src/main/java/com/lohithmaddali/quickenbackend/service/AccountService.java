package com.lohithmaddali.quickenbackend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.lohithmaddali.quickenbackend.model.Account;
import com.lohithmaddali.quickenbackend.model.AccountSummary;
import com.lohithmaddali.quickenbackend.repository.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

	private final AccountRepository accountRepository;

	public AccountService(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

	public List<Account> getAccounts() {
		return accountRepository.findAll();
	}

	public Optional<AccountSummary> getSummary(long accountId, LocalDate from, LocalDate to) {
		if (!accountRepository.existsById(accountId)) {
			return Optional.empty();
		}

		List<BigDecimal> amounts = accountRepository.findAmounts(accountId, from, to);
		BigDecimal income = BigDecimal.ZERO.setScale(2);
		BigDecimal expenses = BigDecimal.ZERO.setScale(2);

		for (BigDecimal amount : amounts) {
			if (amount.signum() < 0) {
				expenses = expenses.subtract(amount);
			} else {
				income = income.add(amount);
			}
		}

		return Optional.of(new AccountSummary(accountId, from, to, income, expenses,
				income.subtract(expenses), amounts.size()));
	}
}
