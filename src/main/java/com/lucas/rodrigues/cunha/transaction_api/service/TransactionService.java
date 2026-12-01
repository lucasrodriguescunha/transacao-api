package com.lucas.rodrigues.cunha.transaction_api.service;

import com.lucas.rodrigues.cunha.transaction_api.model.Transaction;
import java.time.OffsetDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    private final Queue<Transaction> transactions =
        new ConcurrentLinkedDeque<>();

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public void clearTransactions() {
        transactions.clear();
    }

    public DoubleSummaryStatistics getStatistics() {
        OffsetDateTime now = OffsetDateTime.now();
        DoubleSummaryStatistics stats = transactions
            .stream()
            .filter(t -> t.datetime().isAfter(now.minusSeconds(60)))
            .mapToDouble(Transaction::amount)
            .summaryStatistics();
        return stats;
    }
}