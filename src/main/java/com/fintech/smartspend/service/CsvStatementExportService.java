package com.fintech.smartspend.service;

import com.fintech.smartspend.model.Transaction;
import com.fintech.smartspend.repository.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class CsvStatementExportService implements StatementExportService {

    private final TransactionRepository transactionRepository;

    public CsvStatementExportService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public String exportTransactionsAsCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Date,Type,Category,Merchant,PaymentMode,Amount,Recurring,Notes\n");
        for (Transaction tx : transactionRepository.findAllByOrderByTxDateDescIdDesc()) {
            sb.append(tx.getId()).append(",")
                    .append(tx.getTxDate()).append(",")
                    .append(tx.getType()).append(",")
                    .append("\"").append(safe(tx.getCategory())).append("\",")
                    .append("\"").append(safe(tx.getMerchant())).append("\",")
                    .append("\"").append(safe(tx.getPaymentMode())).append("\",")
                    .append(tx.getAmount()).append(",")
                    .append(tx.isRecurring()).append(",")
                    .append("\"").append(safe(tx.getNotes())).append("\"\n");
        }
        return sb.toString();
    }

    private String safe(String val) {
        return val == null ? "" : val.replace("\"", "\"\"");
    }
}
