package com.stocklab.strategy.dto;

import com.stocklab.strategy.enums.StrategyType;
import com.stocklab.strategy.enums.Timeframe;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record StrategyResponse(

        UUID id,
        String name,
        String description,
        String symbol,
        Timeframe timeframe,
        StrategyType strategyType,
        Map<String, Object> configuration,
        Instant createdAt,
        Instant updatedAt

) {
}
