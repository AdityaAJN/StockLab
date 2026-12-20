package com.stocklab.strategy.dto;

import com.stocklab.strategy.enums.StrategyType;
import com.stocklab.strategy.enums.Timeframe;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record CreateStrategyRequest(

        @NotBlank(message = "Strategy name is required")
        @Size(max = 100, message = "Strategy name cannot exceed 100 characters")
        String name,

        String description,

        @NotBlank(message = "Stock symbol is required")
        @Size(max = 30, message = "Symbol cannot exceed 30 characters")
        String symbol,

        @NotNull(message = "Timeframe is required")
        Timeframe timeframe,

        @NotNull(message = "Strategy type is required")
        StrategyType strategyType,

        Map<String, Object> configuration

) {
}
