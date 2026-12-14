package com.fintech.smartspend.service.alert;

import com.fintech.smartspend.model.AlertConfig;
import com.fintech.smartspend.model.AlertLog;
import com.fintech.smartspend.model.Budget;
import com.fintech.smartspend.model.Transaction;
import com.fintech.smartspend.repository.BudgetRepository;
import com.fintech.smartspend.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Evaluates category budgets and global monthly limits whenever an expense is recorded,
 * dispatching BudgetAlertEvent notifications across all registered BudgetAlertNotifier channels.
 */
@Service
public class AlertEvaluationService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final AlertConfigService alertConfigService;
    private final List<BudgetAlertNotifier> notifiers;

    public AlertEvaluationService(TransactionRepository transactionRepository,
                                  BudgetRepository budgetRepository,
                                  AlertConfigService alertConfigService,
                                  List<BudgetAlertNotifier> notifiers) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.alertConfigService = alertConfigService;
        this.notifiers = notifiers;
    }

    public List<AlertLog> evaluateAfterExpense(Transaction tx) {
        if (tx == null || !tx.isExpense()) {
            return List.of();
        }

        YearMonth txMonth = YearMonth.from(tx.getTxDate());
        List<Transaction> allTransactions = transactionRepository.findAllByOrderByTxDateDescIdDesc();

        BigDecimal categoryMonthlySpend = BigDecimal.ZERO;
        BigDecimal totalMonthlySpend = BigDecimal.ZERO;

        for (Transaction item : allTransactions) {
            if (item.isExpense() && item.belongsToMonth(txMonth)) {
                BigDecimal amt = item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO;
                totalMonthlySpend = totalMonthlySpend.add(amt);
                if (item.getCategory() != null && item.getCategory().equalsIgnoreCase(tx.getCategory())) {
                    categoryMonthlySpend = categoryMonthlySpend.add(amt);
                }
            }
        }

        AlertConfig config = alertConfigService.getOrCreateConfig();
        List<AlertLog> triggeredLogs = new ArrayList<>();

        Optional<Budget> categoryBudgetOpt = budgetRepository.findByCategoryIgnoreCase(tx.getCategory());
        if (categoryBudgetOpt.isPresent()) {
            Budget budget = categoryBudgetOpt.get();
            if (budget.isLimitExceeded(categoryMonthlySpend)) {
                BudgetAlertEvent event = new BudgetAlertEvent(
                        budget.getCategory(),
                        budget.getMonthlyLimit(),
                        categoryMonthlySpend,
                        budget.exceededBy(categoryMonthlySpend),
                        budget.calculateUsagePercentage(categoryMonthlySpend),
                        budget.getAlertEmail(),
                        tx.getId(),
                        tx.getMerchant(),
                        tx.getAmount(),
                        tx.getPaymentMode(),
                        tx.getTxDate()
                );
                dispatchAll(event, config, triggeredLogs);
            }
        }

        BigDecimal globalLimit = config.getGlobalMonthlyLimit();
        if (globalLimit != null && globalLimit.compareTo(BigDecimal.ZERO) > 0
                && totalMonthlySpend.compareTo(globalLimit) > 0) {
            BigDecimal exceededBy = totalMonthlySpend.subtract(globalLimit).setScale(2, RoundingMode.HALF_UP);
            double pct = totalMonthlySpend.divide(globalLimit, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue();
            BudgetAlertEvent globalEvent = new BudgetAlertEvent(
                    "Overall Monthly Limit",
                    globalLimit,
                    totalMonthlySpend,
                    exceededBy,
                    Math.round(pct * 10.0) / 10.0,
                    config.getRecipientEmail(),
                    tx.getId(),
                    tx.getMerchant(),
                    tx.getAmount(),
                    tx.getPaymentMode(),
                    tx.getTxDate()
            );
            dispatchAll(globalEvent, config, triggeredLogs);
        }

        return triggeredLogs;
    }

    public List<AlertLog> evaluateBudgetLimit(Budget budget) {
        if (budget == null) {
            return List.of();
        }
        YearMonth currentMonth = YearMonth.now();
        BigDecimal categoryMonthlySpend = transactionRepository.findAllByOrderByTxDateDescIdDesc().stream()
                .filter(tx -> tx.isExpense() && tx.belongsToMonth(currentMonth))
                .filter(tx -> tx.getCategory() != null && tx.getCategory().equalsIgnoreCase(budget.getCategory()))
                .map(tx -> tx.getAmount() != null ? tx.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (!budget.isLimitExceeded(categoryMonthlySpend)) {
            return List.of();
        }

        AlertConfig config = alertConfigService.getOrCreateConfig();
        BudgetAlertEvent event = new BudgetAlertEvent(
                budget.getCategory(),
                budget.getMonthlyLimit(),
                categoryMonthlySpend,
                budget.exceededBy(categoryMonthlySpend),
                budget.calculateUsagePercentage(categoryMonthlySpend),
                budget.getAlertEmail(),
                null,
                "Budget Limit Updated",
                BigDecimal.ZERO,
                "Budget Check",
                java.time.LocalDate.now()
        );
        List<AlertLog> triggeredLogs = new ArrayList<>();
        dispatchAll(event, config, triggeredLogs);
        return triggeredLogs;
    }

    private void dispatchAll(BudgetAlertEvent event, AlertConfig config, List<AlertLog> triggeredLogs) {
        for (BudgetAlertNotifier notifier : notifiers) {
            triggeredLogs.add(notifier.sendAlert(event, config));
        }
    }
}
