package com.fintech.smartspend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Audit entity recording every budget-limit exceeded alert dispatched.
 */
@Entity
@Table(name = "alert_logs")
public class AlertLog extends BaseEntity {

    @Column(nullable = false)
    private String category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal budgetLimit;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalSpent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal exceededBy;

    private String recipientEmail;

    private String channel; // EMAIL

    private String deliveryStatus; // SENT, SIMULATED, FAILED

    @Column(length = 1000)
    private String messageSummary;

    private Long transactionId;

    private String merchant;

    public AlertLog() {
    }

    public AlertLog(String category, BigDecimal budgetLimit, BigDecimal totalSpent, BigDecimal exceededBy,
                    String recipientEmail, String channel, String deliveryStatus,
                    String messageSummary, Long transactionId, String merchant) {
        this.category = category;
        this.budgetLimit = budgetLimit;
        this.totalSpent = totalSpent;
        this.exceededBy = exceededBy;
        this.recipientEmail = recipientEmail;
        this.channel = channel;
        this.deliveryStatus = deliveryStatus;
        this.messageSummary = messageSummary;
        this.transactionId = transactionId;
        this.merchant = merchant;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getBudgetLimit() {
        return budgetLimit;
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public BigDecimal getExceededBy() {
        return exceededBy;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getChannel() {
        return channel;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getMessageSummary() {
        return messageSummary;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public String getMerchant() {
        return merchant;
    }
}
