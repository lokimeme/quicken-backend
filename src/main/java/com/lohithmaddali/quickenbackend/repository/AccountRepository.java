package com.lohithmaddali.quickenbackend.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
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

	public boolean existsById(long accountId) {
		return jdbcClient.sql("SELECT EXISTS (SELECT 1 FROM accounts WHERE id = :accountId)")
				.param("accountId", accountId)
				.query(Boolean.class)
				.single();
	}

	public List<BigDecimal> findAmounts(long accountId, LocalDate from, LocalDate to) {
		return jdbcClient.sql("""
				SELECT amount
				FROM transactions
				WHERE account_id = :accountId AND date BETWEEN :from AND :to
				""")
				.param("accountId", accountId)
				.param("from", from)
				.param("to", to)
				.query(BigDecimal.class)
				.list();
	}
}
