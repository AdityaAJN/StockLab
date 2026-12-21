
package com.stocklab.backtest.analytics;

import java.math.BigDecimal;

public record BacktestPerformanceReport(

        BigDecimal initialCapital,
        BigDecimal finalCapital,
        BigDecimal netProfit,

        int totalTrades,
        int winningTrades,
        int losingTrades,

        BigDecimal winRate,
        BigDecimal profitFactor,

        BigDecimal averageWin,
        BigDecimal averageLoss,
        BigDecimal riskRewardRatio,

        BigDecimal maximumDrawdown

) {}
