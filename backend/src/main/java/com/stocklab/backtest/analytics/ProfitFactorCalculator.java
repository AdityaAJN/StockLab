
package com.stocklab.backtest.analytics;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ProfitFactorCalculator {

    public BigDecimal calculateProfitFactor(
            BigDecimal grossProfit,
            BigDecimal grossLoss) {

        if (grossProfit == null || grossLoss == null) {
            throw new IllegalArgumentException(
                    "Profit and loss cannot be null");
        }

        if (grossProfit.compareTo(BigDecimal.ZERO) < 0 ||
                grossLoss.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Profit and loss must be non-negative");
        }

        if (grossLoss.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return grossProfit.divide(
                grossLoss, 2, RoundingMode.HALF_UP);
    }
}
