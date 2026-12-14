package com.fintech.smartspend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Concrete financial transaction entity inheriting common properties and contracts from FinancialRecord.
 */
@Entity
@Table(name = "transactions")
public class Transaction extends FinancialRecord {

    @Column(nullable = false)
    private String type; // INCOME or EXPENSE

    private String merchant;

    private String paymentMode; // UPI, Credit Card, Debit Card, Cash, NetBanking

    @Column(nullable = false)
    private LocalDate txDate;

    private boolean recurring;

    public Transaction() {
    }

    public Transaction(String type, String category, BigDecimal amount, String merchant,
                       String paymentMode, LocalDate txDate, boolean recurring, String notes) {
        super(category, amount, notes);
        this.type = TransactionType.fromString(type).name();
        this.merchant = merchant;
        this.paymentMode = paymentMode;
        this.txDate = txDate;
        this.recurring = recurring;
    }

    @Override
    public BigDecimal signedAmount() {
        return TransactionType.fromString(this.type).applySign(getAmount());
    }

    @Override
    public boolean isExpense() {
        return TransactionType.fromString(this.type) == TransactionType.EXPENSE;
    }

    public boolean isIncome() {
        return TransactionType.fromString(this.type) == TransactionType.INCOME;
    }

    public boolean belongsToMonth(YearMonth month) {
        return txDate != null && YearMonth.from(txDate).equals(month);
    }

    @Override
    public String describeRecord() {
        String label = merchant != null && !merchant.isBlank() ? merchant : getCategory();
        return String.format("%s [%s] ₹%s on %s", label, getCategory(), getAmount(), txDate);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = TransactionType.fromString(type).name();
    }

    public String getMerchant() {
        return merchant;
    }

    public void setMerchant(String merchant) {
        this.merchant = merchant;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public LocalDate getTxDate() {
        return txDate;
    }

    public void setTxDate(LocalDate txDate) {
        this.txDate = txDate;
    }

    public boolean isRecurring() {
        return recurring;
    }

    public void setRecurring(boolean recurring) {
        this.recurring = recurring;
    }
}
