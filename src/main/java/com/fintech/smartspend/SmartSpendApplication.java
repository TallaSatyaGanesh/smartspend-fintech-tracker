package com.fintech.smartspend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SmartSpendApplication {
    public static void main(String[] args) {
        String osName = System.getProperty("os.name", "").toLowerCase();
        if (osName.contains("win") && System.getProperty("javax.net.ssl.trustStoreType") == null) {
            System.setProperty("javax.net.ssl.trustStoreType", "WINDOWS-ROOT");
        }

        SpringApplication.run(SmartSpendApplication.class, args);
        System.out.println("\n========================================================");
        System.out.println("  SmartSpend FinTech Expense Tracker is RUNNING!");
        System.out.println("  Open in Browser : http://localhost:8081");
        System.out.println("  H2 DB Console   : http://localhost:8081/h2-console");
        System.out.println("========================================================\n");
    }
}
