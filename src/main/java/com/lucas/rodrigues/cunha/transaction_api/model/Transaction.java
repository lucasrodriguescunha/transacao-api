package com.lucas.rodrigues.cunha.transaction_api.model;

import java.time.OffsetDateTime;

public record Transaction(Double amount, OffsetDateTime datetime) {}
