package com.fintech.smartspend.dto;

import java.math.BigDecimal;

public record AlertConfigDto(
        boolean emailAlertsEnabled,
        String recipientEmail,
        String fromEmail,
        BigDecimal globalMonthlyLimit,
        String smtpHost,
        Integer smtpPort,
        String smtpUsername,
        String smtpPassword,
        boolean smtpPasswordConfigured
) {
}
