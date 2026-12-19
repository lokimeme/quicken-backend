package com.lohithmaddali.quickenbackend.repository;

import java.util.List;

import com.lohithmaddali.quickenbackend.model.Account;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {

	private final JdbcClient jdbcClient;

	public AccountRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public List<Account> findAll() {
		return jdbcClient.sql("SELECT id, name, description FROM accounts ORDER BY id")
				.query(Account.class)
				.list();
	}
}
