package com.fintech.smartspend.repository;

import com.fintech.smartspend.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findAllByOrderByTxDateDescIdDesc();
    List<Transaction> findByRecurringTrueOrderByTxDateDesc();
}
