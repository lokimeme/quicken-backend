package com.lohithmaddali.quickenbackend.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(LocalDate date, BigDecimal amount) {
}
