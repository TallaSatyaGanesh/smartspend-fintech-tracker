package com.fintech.smartspend.service.alert;

import com.fintech.smartspend.model.AlertConfig;
import com.fintech.smartspend.model.AlertLog;
import com.fintech.smartspend.repository.AlertLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Email implementation of BudgetAlertNotifier.
 * Dispatches alert emails in the background via AsyncMailDispatcher when SMTP credentials are configured,
 * and records every triggered alert in AlertLog.
 */
@Service
public class EmailBudgetAlertNotifier implements BudgetAlertNotifier {

    private static final Logger log = LoggerFactory.getLogger(EmailBudgetAlertNotifier.class);

    private final AlertLogRepository alertLogRepository;
    private final AsyncMailDispatcher asyncMailDispatcher;

    @Value("${spring.mail.host:smtp.gmail.com}")
    private String defaultSmtpHost;

    @Value("${spring.mail.port:587}")
    private int defaultSmtpPort;

    @Value("${spring.mail.username:tallaganesh17@gmail.com}")
    private String defaultSmtpUsername;

    @Value("${spring.mail.password:}")
    private String defaultSmtpPassword;

    @Value("${smartspend.alerts.from:tallaganesh17@gmail.com}")
    private String defaultFromEmail;

    @Value("${smartspend.alerts.recipient:23761A05C8@lbrce.ac.in}")
    private String defaultRecipientEmail;

    public EmailBudgetAlertNotifier(AlertLogRepository alertLogRepository,
                                    AsyncMailDispatcher asyncMailDispatcher) {
        this.alertLogRepository = alertLogRepository;
        this.asyncMailDispatcher = asyncMailDispatcher;
    }

    @Override
    public String channelName() {
        return "EMAIL";
    }

    @Override
    public AlertLog sendAlert(BudgetAlertEvent event, AlertConfig config) {
        String recipient = firstNonBlank(event.recipientEmail(), config.getRecipientEmail(), defaultRecipientEmail);
        String summary = buildPlainSummary(event);

        if (!config.isEmailAlertsEnabled()) {
            log.info("Email alerts disabled; recording alert without sending: {}", summary);
            return persistLog(event, recipient, "SKIPPED_DISABLED", summary);
        }

        if (isBlank(recipient)) {
            log.warn("No alert recipient email configured; skipping SMTP send for {}", event.category());
            return persistLog(event, "unconfigured", "SIMULATED_NO_RECIPIENT", summary);
        }

        String host = firstNonBlank(config.getSmtpHost(), defaultSmtpHost);
        int port = config.getSmtpPort() != null && config.getSmtpPort() > 0 ? config.getSmtpPort() : defaultSmtpPort;
        String username = firstNonBlank(config.getSmtpUsername(), defaultSmtpUsername);
        String password = firstNonBlank(config.getSmtpPassword(), defaultSmtpPassword);
        String from = firstNonBlank(config.getFromEmail(), username, defaultFromEmail);

        if (isBlank(host) || isBlank(username) || isBlank(password)) {
            log.warn("[SIMULATED BACKGROUND EMAIL ALERT] From={} To={} | Subject=Budget Exceeded: {} | {} (Set spring.mail.password / MAIL_PASSWORD env var with Gmail App Password to deliver live emails)",
                    from, recipient, event.category(), summary);
            return persistLog(event, recipient, "SIMULATED", summary);
        }

        String subject = String.format("[SmartSpend Alert] %s Budget Limit Exceeded (₹%s over limit)",
                event.category(), event.exceededBy());
        asyncMailDispatcher.sendEmailInBackground(
                host,
                port,
                username,
                password,
                from,
                recipient,
                subject,
                summary,
                buildHtmlBody(event)
        );
        return persistLog(event, recipient, "QUEUED_BACKGROUND", summary);
    }

    private AlertLog persistLog(BudgetAlertEvent event, String recipient, String status, String summary) {
        AlertLog entry = new AlertLog(
                event.category(),
                event.budgetLimit(),
                event.totalSpent(),
                event.exceededBy(),
                recipient,
                channelName(),
                status,
                summary,
                event.transactionId(),
                event.merchant()
        );
        return alertLogRepository.save(entry);
    }

    private String buildPlainSummary(BudgetAlertEvent event) {
        return String.format(
                "Category '%s' spent ₹%s against a limit of ₹%s (exceeded by ₹%s, %.1f%% used). Triggered by %s (₹%s via %s on %s).",
                event.category(),
                event.totalSpent(),
                event.budgetLimit(),
                event.exceededBy(),
                event.usagePercentage(),
                event.merchant() != null ? event.merchant() : "Transaction",
                event.transactionAmount(),
                event.paymentMode() != null ? event.paymentMode() : "UPI",
                event.transactionDate()
        );
    }

    private String buildHtmlBody(BudgetAlertEvent event) {
        return """
                <div style="font-family:Inter,Arial,sans-serif;background:#0f172a;color:#f8fafc;padding:24px;border-radius:12px;max-width:560px;">
                  <h2 style="color:#fb7185;margin-top:0;">Budget Limit Exceeded Alert</h2>
                  <p style="color:#cbd5e1;font-size:14px;">Your spending in <strong>%s</strong> has crossed its configured monthly limit.</p>
                  <table style="width:100%%;border-collapse:collapse;background:#1e293b;border-radius:8px;margin:16px 0;font-size:14px;">
                    <tr><td style="padding:10px;color:#94a3b8;">Category</td><td style="padding:10px;text-align:right;font-weight:600;">%s</td></tr>
                    <tr><td style="padding:10px;color:#94a3b8;">Monthly Limit</td><td style="padding:10px;text-align:right;">₹%s</td></tr>
                    <tr><td style="padding:10px;color:#94a3b8;">Total Spent</td><td style="padding:10px;text-align:right;color:#fb7185;font-weight:700;">₹%s (%.1f%%)</td></tr>
                    <tr><td style="padding:10px;color:#94a3b8;">Exceeded By</td><td style="padding:10px;text-align:right;color:#f59e0b;font-weight:700;">₹%s</td></tr>
                    <tr><td style="padding:10px;color:#94a3b8;">Latest Transaction</td><td style="padding:10px;text-align:right;">%s — ₹%s (%s)</td></tr>
                  </table>
                  <p style="color:#64748b;font-size:12px;margin-bottom:0;">Sent automatically by SmartSpend FinTech Expense Tracker</p>
                </div>
                """.formatted(
                escapeHtml(event.category()),
                escapeHtml(event.category()),
                event.budgetLimit(),
                event.totalSpent(),
                event.usagePercentage(),
                event.exceededBy(),
                escapeHtml(event.merchant() != null ? event.merchant() : "N/A"),
                event.transactionAmount(),
                escapeHtml(event.paymentMode() != null ? event.paymentMode() : "UPI")
        );
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String firstNonBlank(String... values) {
        for (String val : values) {
            if (val != null && !val.isBlank()) {
                return val.trim();
            }
        }
        return null;
    }

    private boolean isBlank(String val) {
        return val == null || val.isBlank();
    }
}
