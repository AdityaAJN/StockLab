
package com.stocklab.backtest.analytics;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TradePerformanceCalculator {

    public BigDecimal calculateAverageWin(
            BigDecimal grossProfit, int winningTrades) {

        if (grossProfit == null || grossProfit.compareTo(BigDecimal.ZERO) < 0
                || winningTrades < 0) {
            throw new IllegalArgumentException("Invalid profit or trade count");
        }

        if (winningTrades == 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return grossProfit.divide(
                BigDecimal.valueOf(winningTrades),
                2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateAverageLoss(
            BigDecimal grossLoss, int losingTrades) {

        if (grossLoss == null || grossLoss.compareTo(BigDecimal.ZERO) < 0
                || losingTrades < 0) {
            throw new IllegalArgumentException("Invalid loss or trade count");
        }

        if (losingTrades == 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return grossLoss.divide(
                BigDecimal.valueOf(losingTrades),
                2, RoundingMode.HALF_UP);
    }
}
