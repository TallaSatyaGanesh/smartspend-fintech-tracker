package com.fintech.smartspend.service;

import com.fintech.smartspend.dto.TransactionResponse;
import com.fintech.smartspend.model.Transaction;

import java.util.List;

public interface TransactionService {
    TransactionResponse saveTransaction(Transaction tx);
    List<Transaction> getAllTransactions();
    void deleteTransaction(Long id);
}
