package com.fintech.smartspend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Budget guardrail entity with encapsulated threshold calculation and alert evaluation behavior.
 */
@Entity
@Table(name = "budgets")
public class Budget extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyLimit;

    private String alertEmail;

    public Budget() {
    }

    public Budget(String category, BigDecimal monthlyLimit) {
        this.category = category;
        this.monthlyLimit = monthlyLimit;
    }

    public Budget(String category, BigDecimal monthlyLimit, String alertEmail) {
        this.category = category;
        this.monthlyLimit = monthlyLimit;
        this.alertEmail = alertEmail;
    }

    public double calculateUsagePercentage(BigDecimal spent) {
        if (spent == null || monthlyLimit == null || monthlyLimit.compareTo(BigDecimal.ZERO) <= 0) {
            return 0.0;
        }
        double pct = spent.divide(monthlyLimit, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
        return Math.round(pct * 10.0) / 10.0;
    }

    public AlertLevel evaluateAlertLevel(BigDecimal spent) {
        return AlertLevel.fromPercentage(calculateUsagePercentage(spent));
    }

    public boolean isLimitExceeded(BigDecimal spent) {
        return spent != null
                && monthlyLimit != null
                && monthlyLimit.compareTo(BigDecimal.ZERO) > 0
                && spent.compareTo(monthlyLimit) > 0;
    }

    public BigDecimal exceededBy(BigDecimal spent) {
        if (!isLimitExceeded(spent)) {
            return BigDecimal.ZERO;
        }
        return spent.subtract(monthlyLimit).setScale(2, RoundingMode.HALF_UP);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getMonthlyLimit() {
        return monthlyLimit;
    }

    public void setMonthlyLimit(BigDecimal monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }

    public String getAlertEmail() {
        return alertEmail;
    }

    public void setAlertEmail(String alertEmail) {
        this.alertEmail = alertEmail;
    }
}
