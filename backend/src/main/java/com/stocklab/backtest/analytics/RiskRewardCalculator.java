
package com.stocklab.backtest.analytics;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class RiskRewardCalculator {

    public BigDecimal calculateRiskReward(
            BigDecimal averageWin,
            BigDecimal averageLoss) {

        if (averageWin == null || averageLoss == null) {
            throw new IllegalArgumentException(
                    "Average win and loss cannot be null");
        }

        if (averageWin.compareTo(BigDecimal.ZERO) < 0 ||
                averageLoss.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Values cannot be negative");
        }

        if (averageLoss.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return averageWin.divide(
                averageLoss, 2, RoundingMode.HALF_UP);
    }
}
