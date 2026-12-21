package com.lohithmaddali.quickenbackend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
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

	@Test
	void listsAccountsInIdOrder(@Autowired MockMvc mockMvc) throws Exception {
		mockMvc.perform(get("/api/accounts"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$[*].id", contains(1, 2, 3)))
				.andExpect(jsonPath("$[0].name").value("Personal Finances 2024"))
				.andExpect(jsonPath("$[0].description").value("Personal income and household expenses"));
	}

	@Test
	void includesTransactionsOnBothBoundaryDates(@Autowired MockMvc mockMvc) throws Exception {
		mockMvc.perform(get("/api/accounts/1/summary")
				.param("from", "2024-01-10")
				.param("to", "2024-01-15"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.transactionCount").value(2))
				.andExpect(jsonPath("$.totalIncome").value(400.00))
				.andExpect(jsonPath("$.totalExpenses").value(95.30))
				.andExpect(jsonPath("$.net").value(304.70));
	}

}
