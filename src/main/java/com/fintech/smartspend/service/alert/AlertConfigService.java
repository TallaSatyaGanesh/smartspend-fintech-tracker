package com.fintech.smartspend.service.alert;

import com.fintech.smartspend.dto.AlertConfigDto;
import com.fintech.smartspend.model.AlertConfig;
import com.fintech.smartspend.model.AlertLog;
import com.fintech.smartspend.repository.AlertConfigRepository;
import com.fintech.smartspend.repository.AlertLogRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Manages persistent alert preferences, SMTP configuration, and test email verification.
 */
@Service
public class AlertConfigService {

    private final AlertConfigRepository configRepository;
    private final AlertLogRepository logRepository;
    private final List<BudgetAlertNotifier> notifiers;

    @Value("${smartspend.alerts.enabled:true}")
    private boolean defaultEnabled;

    @Value("${smartspend.alerts.recipient:23761A05C8@lbrce.ac.in}")
    private String defaultRecipient;

    @Value("${smartspend.alerts.from:tallaganesh17@gmail.com}")
    private String defaultFrom;

    @Value("${spring.mail.host:smtp.gmail.com}")
    private String defaultSmtpHost;

    @Value("${spring.mail.port:587}")
    private int defaultSmtpPort;

    @Value("${spring.mail.username:tallaganesh17@gmail.com}")
    private String defaultSmtpUsername;

    @Value("${spring.mail.password:}")
    private String defaultSmtpPassword;

    public AlertConfigService(AlertConfigRepository configRepository,
                              AlertLogRepository logRepository,
                              List<BudgetAlertNotifier> notifiers) {
        this.configRepository = configRepository;
        this.logRepository = logRepository;
        this.notifiers = notifiers;
    }

    public AlertConfig getOrCreateConfig() {
        return configRepository.findAll().stream()
                .findFirst()
                .map(this::syncDefaultsIfPlaceholder)
                .orElseGet(() -> {
                    AlertConfig config = new AlertConfig();
                    config.setEmailAlertsEnabled(defaultEnabled);
                    config.setRecipientEmail(defaultRecipient);
                    config.setFromEmail(defaultFrom);
                    config.setSmtpHost(defaultSmtpHost);
                    config.setSmtpPort(defaultSmtpPort);
                    config.setSmtpUsername(defaultSmtpUsername);
                    return configRepository.save(config);
                });
    }

    private AlertConfig syncDefaultsIfPlaceholder(AlertConfig config) {
        boolean changed = false;
        if (config.getRecipientEmail() == null || config.getRecipientEmail().isBlank()
                || "alerts@smartspend.local".equalsIgnoreCase(config.getRecipientEmail())) {
            config.setRecipientEmail(defaultRecipient);
            changed = true;
        }
        if (config.getFromEmail() == null || config.getFromEmail().isBlank()
                || "noreply@smartspend.local".equalsIgnoreCase(config.getFromEmail())) {
            config.setFromEmail(defaultFrom);
            changed = true;
        }
        if (config.getSmtpUsername() == null || config.getSmtpUsername().isBlank()) {
            config.setSmtpUsername(defaultSmtpUsername);
            changed = true;
        }
        if (config.getSmtpHost() == null || config.getSmtpHost().isBlank()) {
            config.setSmtpHost(defaultSmtpHost);
            changed = true;
        }
        if (config.getSmtpPort() == null || config.getSmtpPort() <= 0) {
            config.setSmtpPort(defaultSmtpPort);
            changed = true;
        }
        return changed ? configRepository.save(config) : config;
    }

    public AlertConfigDto getConfigDto() {
        AlertConfig config = getOrCreateConfig();
        boolean hasPassword = (config.getSmtpPassword() != null && !config.getSmtpPassword().isBlank())
                || (defaultSmtpPassword != null && !defaultSmtpPassword.isBlank());
        return new AlertConfigDto(
                config.isEmailAlertsEnabled(),
                config.getRecipientEmail(),
                config.getFromEmail(),
                config.getGlobalMonthlyLimit(),
                config.getSmtpHost(),
                config.getSmtpPort(),
                config.getSmtpUsername(),
                null,
                hasPassword
        );
    }

    public AlertConfigDto updateConfig(AlertConfigDto dto) {
        AlertConfig config = getOrCreateConfig();
        config.setEmailAlertsEnabled(dto.emailAlertsEnabled());
        config.setRecipientEmail(dto.recipientEmail());
        config.setFromEmail(dto.fromEmail());
        config.setGlobalMonthlyLimit(dto.globalMonthlyLimit());
        config.setSmtpHost(dto.smtpHost());
        config.setSmtpPort(dto.smtpPort());
        config.setSmtpUsername(dto.smtpUsername());
        if (dto.smtpPassword() != null && !dto.smtpPassword().isBlank()) {
            config.setSmtpPassword(dto.smtpPassword());
        }
        configRepository.save(config);
        return getConfigDto();
    }

    public List<AlertLog> getRecentLogs() {
        return logRepository.findTop20ByOrderByCreatedAtDesc();
    }

    public List<AlertLog> sendTestAlert() {
        AlertConfig config = getOrCreateConfig();
        BudgetAlertEvent testEvent = new BudgetAlertEvent(
                "Test Budget Alert",
                new BigDecimal("5000.00"),
                new BigDecimal("5750.00"),
                new BigDecimal("750.00"),
                115.0,
                config.getRecipientEmail(),
                0L,
                "SmartSpend Test Verification",
                new BigDecimal("750.00"),
                "UPI",
                LocalDate.now()
        );
        return notifiers.stream()
                .map(notifier -> notifier.sendAlert(testEvent, config))
                .toList();
    }
}
