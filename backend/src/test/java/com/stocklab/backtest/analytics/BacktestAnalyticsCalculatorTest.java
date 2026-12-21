
package com.stocklab.backtest.analytics;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BacktestAnalyticsCalculatorTest {

    @Test
    void shouldCalculateWinRate() {
        WinRateCalculator calculator = new WinRateCalculator();

        assertEquals(
                new BigDecimal("60.00"),
                calculator.calculateWinRate(12, 20)
        );
    }

    @Test
    void shouldCalculateProfitFactor() {
        ProfitFactorCalculator calculator = new ProfitFactorCalculator();

        assertEquals(
                new BigDecimal("3.00"),
                calculator.calculateProfitFactor(
                        new BigDecimal("30000"),
                        new BigDecimal("10000")
                )
        );
    }

    @Test
    void shouldCalculateAverageWin() {
        TradePerformanceCalculator calculator =
                new TradePerformanceCalculator();

        assertEquals(
                new BigDecimal("2500.00"),
                calculator.calculateAverageWin(
                        new BigDecimal("30000"), 12
                )
        );
    }

    @Test
    void shouldCalculateAverageLoss() {
        TradePerformanceCalculator calculator =
                new TradePerformanceCalculator();

        assertEquals(
                new BigDecimal("1250.00"),
                calculator.calculateAverageLoss(
                        new BigDecimal("10000"), 8
                )
        );
    }

    @Test
    void shouldCalculateRiskReward() {
        RiskRewardCalculator calculator = new RiskRewardCalculator();

        assertEquals(
                new BigDecimal("2.00"),
                calculator.calculateRiskReward(
                        new BigDecimal("2500"),
                        new BigDecimal("1250")
                )
        );
    }

    @Test
    void shouldRejectInvalidWinRate() {
        WinRateCalculator calculator = new WinRateCalculator();

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateWinRate(15, 10)
        );
    }

    @Test
    void shouldReturnZeroWinRateForNoTrades() {
        WinRateCalculator calculator = new WinRateCalculator();

        assertEquals(
                new BigDecimal("0.00"),
                calculator.calculateWinRate(0, 0)
        );
    }
}
