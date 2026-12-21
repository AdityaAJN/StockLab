
package com.stocklab.backtest.analytics;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class WinRateCalculator {

    public BigDecimal calculateWinRate(int winningTrades, int totalTrades) {

        if (totalTrades < 0 || winningTrades < 0 ||
                winningTrades > totalTrades) {
            throw new IllegalArgumentException("Invalid trade counts");
        }

        if (totalTrades == 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return BigDecimal.valueOf(winningTrades)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalTrades), 2,
                        RoundingMode.HALF_UP);
    }
}
