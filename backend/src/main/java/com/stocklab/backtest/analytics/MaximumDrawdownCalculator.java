
package com.stocklab.backtest.analytics;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class MaximumDrawdownCalculator {

    public BigDecimal calculateMaximumDrawdown(List<BigDecimal> equityCurve) {

        if (equityCurve == null || equityCurve.isEmpty()) {
            throw new IllegalArgumentException(
                "Equity curve cannot be null or empty"
            );
        }

        BigDecimal peak = equityCurve.get(0);
        BigDecimal maximumDrawdown = BigDecimal.ZERO;

        for (BigDecimal equity : equityCurve) {

            if (equity == null || equity.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                    "Equity values must be positive"
                );
            }

            if (equity.compareTo(peak) > 0) {
                peak = equity;
            }

            BigDecimal drawdown = peak.subtract(equity)
                    .divide(peak, 8, RoundingMode.HALF_UP);

            if (drawdown.compareTo(maximumDrawdown) > 0) {
                maximumDrawdown = drawdown;
            }
        }

        return maximumDrawdown
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
