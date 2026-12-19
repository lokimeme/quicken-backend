package com.lohithmaddali.quickenbackend.service;

import java.util.List;

import com.lohithmaddali.quickenbackend.model.Account;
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
}
