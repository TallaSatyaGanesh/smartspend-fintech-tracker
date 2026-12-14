package com.fintech.smartspend.controller;

import com.fintech.smartspend.dto.DashboardResponse;
import com.fintech.smartspend.dto.TransactionResponse;
import com.fintech.smartspend.model.Budget;
import com.fintech.smartspend.model.Transaction;
import com.fintech.smartspend.service.AnalyticsService;
import com.fintech.smartspend.service.BudgetService;
import com.fintech.smartspend.service.StatementExportService;
import com.fintech.smartspend.service.TransactionService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class FinTechController {

    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final AnalyticsService analyticsService;
    private final StatementExportService statementExportService;

    public FinTechController(TransactionService transactionService,
                             BudgetService budgetService,
                             AnalyticsService analyticsService,
                             StatementExportService statementExportService) {
        this.transactionService = transactionService;
        this.budgetService = budgetService;
        this.analyticsService = analyticsService;
        this.statementExportService = statementExportService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return analyticsService.getDashboardAnalytics();
    }

    @GetMapping("/transactions")
    public List<Transaction> getTransactions() {
        return transactionService.getAllTransactions();
    }

    @PostMapping("/transactions")
    public TransactionResponse addTransaction(@RequestBody Transaction tx) {
        return transactionService.saveTransaction(tx);
    }

    @DeleteMapping("/transactions/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/budgets")
    public List<Budget> getBudgets() {
        return budgetService.getAllBudgets();
    }

    @PostMapping("/budgets")
    public Budget saveBudget(@RequestBody Budget budget) {
        return budgetService.saveOrUpdateBudget(budget);
    }

    @DeleteMapping("/budgets/{id}")
    public ResponseEntity<Void> deleteBudget(@PathVariable Long id) {
        budgetService.deleteBudget(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export/csv")
    public ResponseEntity<String> exportCsv() {
        String csv = statementExportService.exportTransactionsAsCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=SmartSpend_Statement.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
