package com.lohithmaddali.quickenbackend;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.lohithmaddali.quickenbackend.model.Account;
import com.lohithmaddali.quickenbackend.model.AccountSummary;
import com.lohithmaddali.quickenbackend.model.DailySummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"server.address=127.0.0.1",
		"spring.datasource.url=jdbc:h2:mem:quicken_e2e;DB_CLOSE_ON_EXIT=FALSE"
})
class AccountApiE2ETest {

	private RestTestClient client;

	@BeforeEach
	void connect(@LocalServerPort int port) {
		client = RestTestClient.bindToServer().baseUrl("http://127.0.0.1:" + port).build();
	}

	@Test
	void dailyTotalsMatchTheSelectedAccountSummary() {
		Account[] accounts = get("/api/accounts", Account[].class);
		assertThat(accounts).extracting(Account::id).containsExactly(1L, 2L, 3L);
		Account business = accounts[1];
		assertThat(business.name()).isEqualTo("Small Business 2024");

		String path = "/api/accounts/" + business.id();
		String range = "?from=2024-01-05&to=2024-01-12";
		AccountSummary summary = get(path + "/summary" + range, AccountSummary.class);
		DailySummary[] days = get(path + "/daily-summary" + range, DailySummary[].class);

		assertThat(summary.accountId()).isEqualTo(business.id());
		assertThat(summary.from()).isEqualTo(LocalDate.of(2024, 1, 5));
		assertThat(summary.to()).isEqualTo(LocalDate.of(2024, 1, 12));
		assertThat(summary.totalIncome()).isEqualByComparingTo("1800.00");
		assertThat(summary.totalExpenses()).isEqualByComparingTo("1550.75");
		assertThat(summary.net()).isEqualByComparingTo("249.25");
		assertThat(summary.transactionCount()).isEqualTo(3);
		assertThat(days).extracting(DailySummary::date)
				.containsExactly(summary.from(), LocalDate.of(2024, 1, 7), summary.to());

		BigDecimal income = BigDecimal.ZERO;
		BigDecimal expenses = BigDecimal.ZERO;
		BigDecimal net = BigDecimal.ZERO;
		int count = 0;
		for (DailySummary day : days) {
			income = income.add(day.totalIncome());
			expenses = expenses.add(day.totalExpenses());
			net = net.add(day.net());
			count += day.transactionCount();
		}
		assertThat(income).isEqualByComparingTo(summary.totalIncome());
		assertThat(expenses).isEqualByComparingTo(summary.totalExpenses());
		assertThat(net).isEqualByComparingTo(summary.net());
		assertThat(count).isEqualTo(summary.transactionCount());
	}

	@Test
	void distinguishesAQuietDayFromAnUnknownAccount() {
		String range = "?from=2024-01-03&to=2024-01-03";
		AccountSummary summary = get("/api/accounts/1/summary" + range, AccountSummary.class);
		assertThat(summary.transactionCount()).isZero();
		assertThat(summary.totalIncome()).isZero();
		assertThat(summary.totalExpenses()).isZero();
		assertThat(summary.net()).isZero();
		assertThat(get("/api/accounts/1/daily-summary" + range, DailySummary[].class)).isEmpty();

		client.get().uri("/api/accounts/999/summary" + range).exchange()
				.expectStatus().isNotFound()
				.expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
				.expectBody().jsonPath("$.detail").isEqualTo("Account not found");
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"summary?from=2024-01-05",
			"summary?from=2024-02-30&to=2024-03-01",
			"daily-summary?from=2024-01-12&to=2024-01-05"
	})
	void rejectsInvalidRanges(String request) {
		client.get().uri("/api/accounts/1/" + request).exchange()
				.expectStatus().isBadRequest()
				.expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
				.expectBody().jsonPath("$.detail").isNotEmpty();
	}

	private <T> T get(String path, Class<T> responseType) {
		return client.get().uri(path).exchange()
				.expectStatus().isOk()
				.expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
				.returnResult(responseType).getResponseBody();
	}
}
