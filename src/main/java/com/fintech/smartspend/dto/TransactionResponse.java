package com.fintech.smartspend.dto;

import com.fintech.smartspend.model.AlertLog;
import com.fintech.smartspend.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO returning saved transaction fields at top-level (for seamless UI compatibility)
 * along with any budget-exceeded alerts triggered during this transaction.
 */
public record TransactionResponse(
        Long id,
        String type,
        String category,
        BigDecimal amount,
        String merchant,
        String paymentMode,
        LocalDate txDate,
        boolean recurring,
        String notes,
        List<AlertLog> triggeredAlerts
) {
    public static TransactionResponse from(Transaction tx, List<AlertLog> alerts) {
        return new TransactionResponse(
                tx.getId(),
                tx.getType(),
                tx.getCategory(),
                tx.getAmount(),
                tx.getMerchant(),
                tx.getPaymentMode(),
                tx.getTxDate(),
                tx.isRecurring(),
                tx.getNotes(),
                alerts
        );
    }
}
