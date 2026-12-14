package com.fintech.smartspend.config;

import com.fintech.smartspend.model.Budget;
import com.fintech.smartspend.model.Transaction;
import com.fintech.smartspend.repository.BudgetRepository;
import com.fintech.smartspend.repository.TransactionRepository;
import com.fintech.smartspend.service.alert.AlertConfigService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(TransactionRepository txRepo,
                                   BudgetRepository budgetRepo,
                                   AlertConfigService alertConfigService) {
        return args -> {
            if (txRepo.count() == 0) {
                LocalDate today = LocalDate.now();
                txRepo.saveAll(List.of(
                    new Transaction("INCOME", "Salary & Income", new BigDecimal("85000.00"), "TechCorp Payroll", "NetBanking", today.withDayOfMonth(1), true, "Monthly salary credit"),
                    new Transaction("EXPENSE", "Bills & Utilities", new BigDecimal("18000.00"), "Apartment Rent & Maintenance", "UPI", today.withDayOfMonth(2), true, "Monthly house rent"),
                    new Transaction("EXPENSE", "Investments", new BigDecimal("15000.00"), "Zerodha Coin SIP", "NetBanking", today.withDayOfMonth(5), true, "Index Fund SIP"),
                    new Transaction("EXPENSE", "Food & Dining", new BigDecimal("640.00"), "Swiggy", "UPI", today.minusDays(1), false, "Dinner order"),
                    new Transaction("EXPENSE", "Transport", new BigDecimal("420.00"), "Uber India", "Credit Card", today.minusDays(2), false, "Airport cab"),
                    new Transaction("EXPENSE", "Subscriptions & Entertainment", new BigDecimal("649.00"), "Netflix India", "Credit Card", today.minusDays(3), true, "4K Monthly Plan"),
                    new Transaction("EXPENSE", "Shopping", new BigDecimal("3499.00"), "Amazon Pay", "Credit Card", today.minusDays(4), false, "Wireless earbuds"),
                    new Transaction("EXPENSE", "Health & Fitness", new BigDecimal("1800.00"), "Cult.fit", "UPI", today.minusDays(5), true, "Monthly gym pass"),
                    new Transaction("EXPENSE", "Food & Dining", new BigDecimal("2150.00"), "Zepto Grocery", "UPI", today.minusDays(6), false, "Weekly groceries")
                ));
            }

            if (budgetRepo.count() == 0) {
                budgetRepo.saveAll(List.of(
                    new Budget("Food & Dining", new BigDecimal("8000.00")),
                    new Budget("Transport", new BigDecimal("4000.00")),
                    new Budget("Shopping", new BigDecimal("5000.00")),
                    new Budget("Bills & Utilities", new BigDecimal("22000.00")),
                    new Budget("Subscriptions & Entertainment", new BigDecimal("2000.00")),
                    new Budget("Health & Fitness", new BigDecimal("3000.00"))
                ));
            }

            alertConfigService.getOrCreateConfig();
        };
    }
}
