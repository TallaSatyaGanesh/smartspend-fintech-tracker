package com.fintech.smartspend.model;

/**
 * Encapsulates budget guardrail threshold evaluation.
 */
public enum AlertLevel {
    HEALTHY(0.0),
    WARNING(80.0),
    EXCEEDED(100.0);

    private final double minPercentage;

    AlertLevel(double minPercentage) {
        this.minPercentage = minPercentage;
    }

    public double getMinPercentage() {
        return minPercentage;
    }

    public static AlertLevel fromPercentage(double percentage) {
        if (percentage >= EXCEEDED.minPercentage) {
            return EXCEEDED;
        }
        if (percentage >= WARNING.minPercentage) {
            return WARNING;
        }
        return HEALTHY;
    }
}
