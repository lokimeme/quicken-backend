package com.lohithmaddali.quickenbackend.controller;

import java.util.List;

import com.lohithmaddali.quickenbackend.model.Account;
import com.lohithmaddali.quickenbackend.service.AccountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
