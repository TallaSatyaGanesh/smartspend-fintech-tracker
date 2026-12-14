package com.fintech.smartspend.service;

import com.fintech.smartspend.dto.BudgetStatusDto;
import com.fintech.smartspend.dto.DashboardResponse;
import com.fintech.smartspend.model.AlertLevel;
import com.fintech.smartspend.model.Budget;
import com.fintech.smartspend.model.Transaction;
import com.fintech.smartspend.repository.BudgetRepository;
import com.fintech.smartspend.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public AnalyticsServiceImpl(TransactionRepository transactionRepository,
                                BudgetRepository budgetRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    @Override
    public DashboardResponse getDashboardAnalytics() {
        List<Transaction> all = transactionRepository.findAllByOrderByTxDateDescIdDesc();
        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(today);

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        BigDecimal currentMonthExpense = BigDecimal.ZERO;
        BigDecimal currentMonthIncome = BigDecimal.ZERO;

        var categorySpend = new LinkedHashMap<String, BigDecimal>();
        var currentMonthCategorySpend = new LinkedHashMap<String, BigDecimal>();
        var paymentModeSpend = new LinkedHashMap<String, BigDecimal>();

        for (Transaction tx : all) {
            boolean isThisMonth = tx.belongsToMonth(currentMonth);
            BigDecimal amount = tx.getAmount() != null ? tx.getAmount() : BigDecimal.ZERO;

            if (tx.isIncome()) {
                totalIncome = totalIncome.add(amount);
                if (isThisMonth) {
                    currentMonthIncome = currentMonthIncome.add(amount);
                }
            } else {
                totalExpense = totalExpense.add(amount);
                if (isThisMonth) {
                    currentMonthExpense = currentMonthExpense.add(amount);
                    currentMonthCategorySpend.merge(tx.getCategory(), amount, BigDecimal::add);
                }
                categorySpend.merge(tx.getCategory(), amount, BigDecimal::add);
                String mode = tx.getPaymentMode() != null ? tx.getPaymentMode() : "Other";
                paymentModeSpend.merge(mode, amount, BigDecimal::add);
            }
        }

        BigDecimal netBalance = totalIncome.subtract(totalExpense);
        double savingsRate = 0.0;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = netBalance.divide(totalIncome, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }

        int dayOfMonth = Math.max(1, today.getDayOfMonth());
        int daysInMonth = currentMonth.lengthOfMonth();
        BigDecimal dailyBurnRate = currentMonthExpense.divide(BigDecimal.valueOf(dayOfMonth), 2, RoundingMode.HALF_UP);
        BigDecimal projectedMonthEndExpense = dailyBurnRate.multiply(BigDecimal.valueOf(daysInMonth)).setScale(2, RoundingMode.HALF_UP);

        List<Budget> budgets = budgetRepository.findAll();
        var budgetStatusList = new ArrayList<BudgetStatusDto>();
        long exceededCount = 0;

        for (Budget budget : budgets) {
            BigDecimal spent = currentMonthCategorySpend.getOrDefault(budget.getCategory(), BigDecimal.ZERO);
            double pct = budget.calculateUsagePercentage(spent);
            AlertLevel level = budget.evaluateAlertLevel(spent);
            if (level == AlertLevel.EXCEEDED) {
                exceededCount++;
            }
            budgetStatusList.add(new BudgetStatusDto(
                    budget.getId(),
                    budget.getCategory(),
                    budget.getMonthlyLimit(),
                    spent,
                    pct,
                    level.name(),
                    budget.getAlertEmail()
            ));
        }

        int recurringCount = transactionRepository.findByRecurringTrueOrderByTxDateDesc().size();

        return new DashboardResponse(
                totalIncome,
                totalExpense,
                netBalance,
                Math.round(savingsRate * 10.0) / 10.0,
                currentMonthExpense,
                currentMonthIncome,
                dailyBurnRate,
                projectedMonthEndExpense,
                categorySpend,
                paymentModeSpend,
                budgetStatusList,
                recurringCount,
                exceededCount
        );
    }
}
