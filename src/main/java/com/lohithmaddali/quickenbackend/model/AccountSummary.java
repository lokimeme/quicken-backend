package com.lohithmaddali.quickenbackend.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountSummary(
		long accountId,
		LocalDate from,
		LocalDate to,
		BigDecimal totalIncome,
		BigDecimal totalExpenses,
		BigDecimal net,
		int transactionCount) {
}
