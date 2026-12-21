
package com.stocklab.backtest.analytics;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BacktestAnalyticsServiceTest {

    @Test
    void shouldGenerateCompletePerformanceReport() {

        BacktestAnalyticsService service =
                new BacktestAnalyticsService();

        List<BigDecimal> equityCurve = List.of(
                new BigDecimal("100000"),
                new BigDecimal("120000"),
                new BigDecimal("110000"),
                new BigDecimal("90000"),
                new BigDecimal("115000")
        );

        BacktestPerformanceReport report =
                service.generateReport(
                        equityCurve,
                        20,
                        12,
                        8,
                        new BigDecimal("30000"),
                        new BigDecimal("10000")
                );

        assertEquals(
                new BigDecimal("100000"),
                report.initialCapital()
        );

        assertEquals(
                new BigDecimal("115000"),
                report.finalCapital()
        );

        assertEquals(
                new BigDecimal("20000"),
                report.netProfit()
        );

        assertEquals(
                new BigDecimal("60.00"),
                report.winRate()
        );

        assertEquals(
                new BigDecimal("3.00"),
                report.profitFactor()
        );

        assertEquals(
                new BigDecimal("2500.00"),
                report.averageWin()
        );

        assertEquals(
                new BigDecimal("1250.00"),
                report.averageLoss()
        );

        assertEquals(
                new BigDecimal("2.00"),
                report.riskRewardRatio()
        );

        assertEquals(
                new BigDecimal("25.00"),
                report.maximumDrawdown()
        );
    }

    @Test
    void shouldRejectInvalidTradeCounts() {

        BacktestAnalyticsService service =
                new BacktestAnalyticsService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateReport(
                        List.of(new BigDecimal("100000")),
                        10,
                        8,
                        5,
                        new BigDecimal("1000"),
                        new BigDecimal("500")
                )
        );
    }
}
