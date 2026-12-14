package com.fintech.smartspend.model;

import java.math.BigDecimal;

/**
 * Domain enum encapsulating cashflow direction behavior.
 */
public enum TransactionType {
    INCOME {
        @Override
        public BigDecimal applySign(BigDecimal amount) {
            return amount == null ? BigDecimal.ZERO : amount;
        }
    },
    EXPENSE {
        @Override
        public BigDecimal applySign(BigDecimal amount) {
            return amount == null ? BigDecimal.ZERO : amount.negate();
        }
    };

    public abstract BigDecimal applySign(BigDecimal amount);

    public static TransactionType fromString(String value) {
        if (value == null || value.isBlank()) {
            return EXPENSE;
        }
        return "INCOME".equalsIgnoreCase(value.trim()) ? INCOME : EXPENSE;
    }
}
