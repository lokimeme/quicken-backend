package com.lohithmaddali.quickenbackend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import com.lohithmaddali.quickenbackend.model.AccountSummary;
import com.lohithmaddali.quickenbackend.repository.AccountRepository;
import org.junit.jupiter.api.Test;

class AccountServiceTest {

	private static final LocalDate FROM = LocalDate.of(2024, 1, 1);
	private static final LocalDate TO = LocalDate.of(2024, 1, 31);

	private final AccountRepository repository = mock(AccountRepository.class);
	private final AccountService service = new AccountService(repository);

	@Test
	void totalsIncomeAndExpenses() {
		AccountSummary summary = summarize("100.00", "-25.50", "50.00", "-4.50");

		assertThat(summary.totalIncome()).isEqualByComparingTo("150.00");
		assertThat(summary.totalExpenses()).isEqualByComparingTo("30.00");
		assertThat(summary.net()).isEqualByComparingTo("120.00");
		assertThat(summary.transactionCount()).isEqualTo(4);
	}

	@Test
	void returnsZeroTotalsForAnEmptyRange() {
		AccountSummary summary = summarize();

		assertThat(summary.totalIncome()).isZero();
		assertThat(summary.totalExpenses()).isZero();
		assertThat(summary.net()).isZero();
		assertThat(summary.transactionCount()).isZero();
	}

	@Test
	void reportsNegativeNetWhenThereAreOnlyExpenses() {
		AccountSummary summary = summarize("-12.75", "-3.50");

		assertThat(summary.totalIncome()).isZero();
		assertThat(summary.totalExpenses()).isEqualByComparingTo("16.25");
		assertThat(summary.net()).isEqualByComparingTo("-16.25");
	}

	@Test
	void preservesCentsWhenAddingAndSubtracting() {
		AccountSummary summary = summarize("0.10", "0.20", "-0.29");

		assertThat(summary.totalIncome()).isEqualByComparingTo("0.30");
		assertThat(summary.net()).isEqualByComparingTo("0.01");
	}

	@Test
	void returnsNoSummaryForAnUnknownAccount() {
		when(repository.existsById(999L)).thenReturn(false);

		assertThat(service.getSummary(999L, FROM, TO)).isEmpty();
	}

	private AccountSummary summarize(String... amounts) {
		List<BigDecimal> values = Arrays.stream(amounts).map(BigDecimal::new).toList();
		when(repository.existsById(1L)).thenReturn(true);
		when(repository.findAmounts(1L, FROM, TO)).thenReturn(values);

		return service.getSummary(1L, FROM, TO).orElseThrow();
	}
}
