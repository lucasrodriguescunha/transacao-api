package com.lucas.rodrigues.cunha.transaction_api.controller;

import com.lucas.rodrigues.cunha.transaction_api.dto.TransactionRequest;
import com.lucas.rodrigues.cunha.transaction_api.model.Transaction;
import com.lucas.rodrigues.cunha.transaction_api.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transacao")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<Void> createTransaction(
        @Valid @RequestBody TransactionRequest transactionRequest
    ) {
        transactionService.addTransaction(
            new Transaction(
                transactionRequest.amount(),
                transactionRequest.datetime()
            )
        );
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearTransactions() {
        transactionService.clearTransactions();
        return ResponseEntity.ok().build();
    }
}