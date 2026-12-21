package com.lohithmaddali.quickenbackend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import com.lohithmaddali.quickenbackend.model.Account;
import com.lohithmaddali.quickenbackend.model.AccountSummary;
import com.lohithmaddali.quickenbackend.model.DailySummary;
import com.lohithmaddali.quickenbackend.model.Transaction;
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
		return findTransactions(accountId, from, to).map(transactions -> {
			Totals totals = new Totals();
			for (Transaction transaction : transactions) {
				totals.add(transaction.amount());
			}
			return new AccountSummary(accountId, from, to, totals.income, totals.expenses,
					totals.net(), totals.count);
		});
	}

	public Optional<List<DailySummary>> getDailySummary(long accountId, LocalDate from, LocalDate to) {
		return findTransactions(accountId, from, to).map(transactions -> {
			Map<LocalDate, Totals> byDate = new TreeMap<>();
			for (Transaction transaction : transactions) {
				Totals totals = byDate.computeIfAbsent(transaction.date(), date -> new Totals());
				totals.add(transaction.amount());
			}

			List<DailySummary> days = new ArrayList<>();
			byDate.forEach((date, totals) -> days.add(new DailySummary(
					date, totals.income, totals.expenses, totals.net(), totals.count)));
			return days;
		});
	}

	private Optional<List<Transaction>> findTransactions(long accountId, LocalDate from, LocalDate to) {
		if (!accountRepository.existsById(accountId)) {
			return Optional.empty();
		}
		return Optional.of(accountRepository.findTransactions(accountId, from, to));
	}

	private static class Totals {
		private BigDecimal income = BigDecimal.ZERO.setScale(2);
		private BigDecimal expenses = BigDecimal.ZERO.setScale(2);
		private int count;

		void add(BigDecimal amount) {
			if (amount.signum() < 0) {
				expenses = expenses.subtract(amount);
			} else {
				income = income.add(amount);
			}
			count++;
		}

		BigDecimal net() {
			return income.subtract(expenses);
		}
	}
}
