package com.lucas.rodrigues.cunha.transaction_api.dto;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

public record TransactionRequest(
     @NotNull @PositiveOrZero Double amount,
     @NotNull @PastOrPresent OffsetDateTime datetime
) {}
