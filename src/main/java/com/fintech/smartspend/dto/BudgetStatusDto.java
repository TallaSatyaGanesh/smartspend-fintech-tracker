package com.fintech.smartspend.dto;

import java.math.BigDecimal;

public record BudgetStatusDto(
        Long id,
        String category,
        BigDecimal limit,
        BigDecimal spent,
        double percentage,
        String alertLevel,
        String alertEmail
) {
}
