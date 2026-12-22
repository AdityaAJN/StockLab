package com.stocklab.backtesting.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record BacktestRequest(

        @NotNull(message = "Strategy ID is required")
        UUID strategyId,

        @NotNull(message = "Start time is required")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        LocalDateTime endTime,

        @Positive(message = "Quantity must be greater than zero")
        int quantity,

        @Positive(message = "Initial capital must be greater than zero")
        BigDecimal initialCapital

) {
}
