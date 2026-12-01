package com.lucas.rodrigues.cunha.transaction_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.OffsetDateTime;

public record TransactionRequest(
    @NotNull @PositiveOrZero Double amount,
    @NotNull @PastOrPresent OffsetDateTime datetime
) {}