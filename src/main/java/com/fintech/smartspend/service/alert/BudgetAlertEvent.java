package com.fintech.smartspend.service.alert;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Immutable domain event raised when expenses exceed a configured budget or global spending limit.
 */
public record BudgetAlertEvent(
        String category,
        BigDecimal budgetLimit,
        BigDecimal totalSpent,
        BigDecimal exceededBy,
        double usagePercentage,
        String recipientEmail,
        Long transactionId,
        String merchant,
        BigDecimal transactionAmount,
        String paymentMode,
        LocalDate transactionDate
) {
}
