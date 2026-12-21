package com.lohithmaddali.quickenbackend.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailySummary(
		LocalDate date,
		BigDecimal totalIncome,
		BigDecimal totalExpenses,
		BigDecimal net,
		int transactionCount) {
}
