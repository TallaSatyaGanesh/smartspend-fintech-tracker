package com.fintech.smartspend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal netBalance,
        double savingsRate,
        BigDecimal currentMonthExpense,
        BigDecimal currentMonthIncome,
        BigDecimal dailyBurnRate,
        BigDecimal projectedMonthEndExpense,
        Map<String, BigDecimal> categorySpend,
        Map<String, BigDecimal> paymentModeSpend,
        List<BudgetStatusDto> budgets,
        int recurringCount,
        long exceededBudgetCount
) {
}
