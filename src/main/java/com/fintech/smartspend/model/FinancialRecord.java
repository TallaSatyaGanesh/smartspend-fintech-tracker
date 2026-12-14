package com.fintech.smartspend.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import java.math.BigDecimal;

/**
 * Abstract financial record demonstrating Abstraction and Polymorphism.
 * Subclasses define cashflow direction and formatting behavior.
 */
@MappedSuperclass
public abstract class FinancialRecord extends BaseEntity {

    @Column(nullable = false)
    private String category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    private String notes;

    protected FinancialRecord() {
    }

    protected FinancialRecord(String category, BigDecimal amount, String notes) {
        this.category = category;
        this.amount = amount;
        this.notes = notes;
    }

    public abstract BigDecimal signedAmount();

    public abstract boolean isExpense();

    public abstract String describeRecord();

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Financial amount cannot be negative");
        }
        this.amount = amount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
