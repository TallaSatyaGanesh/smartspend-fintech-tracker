package com.fintech.smartspend;

import com.fintech.smartspend.dto.TransactionResponse;
import com.fintech.smartspend.model.AlertLevel;
import com.fintech.smartspend.model.Budget;
import com.fintech.smartspend.model.Transaction;
import com.fintech.smartspend.service.TransactionService;
import com.fintech.smartspend.service.categorizer.RuleBasedCategoryClassifier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:smartspend_test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "server.port=0"
})
class SmartSpendApplicationTests {

    @Autowired
    private TransactionService transactionService;

    @Test
    void oopDomainModelsComputeCorrectly() {
        Transaction expense = new Transaction("EXPENSE", "Food & Dining", new BigDecimal("500.00"),
                "Swiggy", "UPI", LocalDate.now(), false, "Dinner");
        Transaction income = new Transaction("INCOME", "Salary & Income", new BigDecimal("50000.00"),
                "Payroll", "NetBanking", LocalDate.now(), true, "Salary");

        assertTrue(expense.isExpense());
        assertEquals(new BigDecimal("-500.00"), expense.signedAmount());
        assertFalse(income.isExpense());
        assertEquals(new BigDecimal("50000.00"), income.signedAmount());

        Budget budget = new Budget("Food & Dining", new BigDecimal("1000.00"));
        assertEquals(AlertLevel.HEALTHY, budget.evaluateAlertLevel(new BigDecimal("500.00")));
        assertEquals(AlertLevel.WARNING, budget.evaluateAlertLevel(new BigDecimal("850.00")));
        assertEquals(AlertLevel.EXCEEDED, budget.evaluateAlertLevel(new BigDecimal("1200.00")));
        assertTrue(budget.isLimitExceeded(new BigDecimal("1200.00")));
        assertEquals(new BigDecimal("200.00"), budget.exceededBy(new BigDecimal("1200.00")));

        var classifier = new RuleBasedCategoryClassifier();
        assertEquals("Food & Dining", classifier.classify("EXPENSE", "Zomato", ""));
        assertEquals("Salary & Income", classifier.classify("INCOME", "Employer", ""));
    }

    @Test
    void expenseExceedingBudgetTriggersEmailAlertLog() {
        Transaction largeExpense = new Transaction(
                "EXPENSE",
                "Transport",
                new BigDecimal("5500.00"),
                "Uber Intercity",
                "Credit Card",
                LocalDate.now(),
                false,
                "Outstation trip"
        );

        TransactionResponse response = transactionService.saveTransaction(largeExpense);
        assertNotNull(response.id());
        assertFalse(response.triggeredAlerts().isEmpty(), "Expected alert when Transport spend exceeds 4000 limit");
        assertEquals("Transport", response.triggeredAlerts().get(0).getCategory());
        assertEquals("EMAIL", response.triggeredAlerts().get(0).getChannel());
        assertEquals("23761A05C8@lbrce.ac.in", response.triggeredAlerts().get(0).getRecipientEmail());
    }
}
