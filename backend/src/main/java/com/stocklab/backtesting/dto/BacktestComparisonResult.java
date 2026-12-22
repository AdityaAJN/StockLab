package com.stocklab.backtesting.dto;

import com.stocklab.backtesting.model.BacktestResult;

import java.math.BigDecimal;
import java.util.UUID;

public record BacktestComparisonResult(

        UUID strategyId,
        String strategyName,
        String symbol,

        BigDecimal netProfit,
        BigDecimal returnPercentage,
        BigDecimal winRate,
        BigDecimal profitFactor,
        BigDecimal maximumDrawdown,

        int totalTrades,

        BacktestResult backtestResult

) {}
