package com.lucas.rodrigues.cunha.transaction_api.controller;

import com.lucas.rodrigues.cunha.transaction_api.dto.StatisticsResponse;
import com.lucas.rodrigues.cunha.transaction_api.service.TransactionService;
import java.util.DoubleSummaryStatistics;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/estatistica")
public class StatisticsController {

    private final TransactionService transactionService;

    public StatisticsController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<StatisticsResponse> getStatistics() {
        DoubleSummaryStatistics statistics = transactionService.getStatistics();
        return ResponseEntity.status(HttpStatus.OK).body(
            StatisticsResponse.from(statistics)
        );
    }
}