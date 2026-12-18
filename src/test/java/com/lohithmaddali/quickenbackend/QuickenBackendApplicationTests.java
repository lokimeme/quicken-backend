package com.lohithmaddali.quickenbackend;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;

@SpringBootTest
class QuickenBackendApplicationTests {

	@Autowired
	private JdbcClient jdbcClient;

	@Test
	void loadsSampleDataAtStartup() {
		int accounts = jdbcClient.sql("SELECT COUNT(*) FROM accounts").query(Integer.class).single();
		int transactions = jdbcClient.sql("SELECT COUNT(*) FROM transactions").query(Integer.class).single();

		assertThat(accounts).isEqualTo(3);
		assertThat(transactions).isEqualTo(32);
	}

}
