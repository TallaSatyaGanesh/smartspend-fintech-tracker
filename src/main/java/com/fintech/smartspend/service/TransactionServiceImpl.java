package com.fintech.smartspend.service;

import com.fintech.smartspend.dto.TransactionResponse;
import com.fintech.smartspend.model.AlertLog;
import com.fintech.smartspend.model.Transaction;
import com.fintech.smartspend.model.TransactionType;
import com.fintech.smartspend.repository.TransactionRepository;
import com.fintech.smartspend.service.alert.AlertEvaluationService;
import com.fintech.smartspend.service.categorizer.CategoryClassifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryClassifier categoryClassifier;
    private final AlertEvaluationService alertEvaluationService;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  CategoryClassifier categoryClassifier,
                                  AlertEvaluationService alertEvaluationService) {
        this.transactionRepository = transactionRepository;
        this.categoryClassifier = categoryClassifier;
        this.alertEvaluationService = alertEvaluationService;
    }

    @Override
    public TransactionResponse saveTransaction(Transaction tx) {
        tx.setType(TransactionType.fromString(tx.getType()).name());

        if (tx.getCategory() == null || tx.getCategory().isBlank() || "AUTO".equalsIgnoreCase(tx.getCategory())) {
            tx.setCategory(categoryClassifier.classify(tx.getType(), tx.getMerchant(), tx.getNotes()));
        }
        if (tx.getTxDate() == null) {
            tx.setTxDate(LocalDate.now());
        }
        if (tx.getPaymentMode() == null || tx.getPaymentMode().isBlank()) {
            tx.setPaymentMode("UPI");
        }

        Transaction saved = transactionRepository.save(tx);
        List<AlertLog> triggeredAlerts = alertEvaluationService.evaluateAfterExpense(saved);
        return TransactionResponse.from(saved, triggeredAlerts);
    }

    @Override
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByTxDateDescIdDesc();
    }

    @Override
    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }
}
