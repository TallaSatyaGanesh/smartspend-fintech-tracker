package com.fintech.smartspend.service.alert;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Dispatches SMTP emails asynchronously in a background thread so expense recording remains fast.
 */
@Service
public class AsyncMailDispatcher {

    private static final Logger log = LoggerFactory.getLogger(AsyncMailDispatcher.class);

    @Async
    public void sendEmailInBackground(String host,
                                        int port,
                                        String username,
                                        String password,
                                        String from,
                                        String to,
                                        String subject,
                                        String plainText,
                                        String htmlBody) {
        try {
            String effectivePassword = ("smtp.gmail.com".equalsIgnoreCase(host) && password != null)
                    ? password.replaceAll("\\s+", "")
                    : password;

            JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
            mailSender.setHost(host);
            mailSender.setPort(port);
            mailSender.setUsername(username);
            mailSender.setPassword(effectivePassword);

            Properties props = mailSender.getJavaMailProperties();
            props.put("mail.transport.protocol", "smtp");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.connectiontimeout", "5000");
            props.put("mail.smtp.timeout", "5000");
            props.put("mail.smtp.writetimeout", "5000");

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(plainText, htmlBody);

            mailSender.send(message);
            log.info("Background budget alert email SENT from {} to {} | Subject={}", from, to, subject);
        } catch (Exception ex) {
            log.error("Background budget alert email FAILED (from={} to={}): {}", from, to, ex.getMessage());
        }
    }
}
