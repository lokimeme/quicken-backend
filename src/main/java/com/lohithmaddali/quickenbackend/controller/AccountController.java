package com.lohithmaddali.quickenbackend.controller;

import java.time.LocalDate;
import java.util.List;

import com.lohithmaddali.quickenbackend.model.Account;
import com.lohithmaddali.quickenbackend.model.AccountSummary;
import com.lohithmaddali.quickenbackend.model.DailySummary;
import com.lohithmaddali.quickenbackend.service.AccountService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AccountController {

	private final AccountService accountService;

	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	@GetMapping("/api/accounts")
	public List<Account> getAccounts() {
		return accountService.getAccounts();
	}

	@GetMapping("/api/accounts/{accountId}/summary")
	public AccountSummary getSummary(@PathVariable long accountId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
		validateRange(from, to);
		return accountService.getSummary(accountId, from, to)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
	}

	@GetMapping("/api/accounts/{accountId}/daily-summary")
	public List<DailySummary> getDailySummary(@PathVariable long accountId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
		validateRange(from, to);
		return accountService.getDailySummary(accountId, from, to)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
	}

	private void validateRange(LocalDate from, LocalDate to) {
		if (from.isAfter(to)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from must be on or before to");
		}
	}
}
