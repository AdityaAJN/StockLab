
package com.stocklab.backtest.analytics;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MaximumDrawdownCalculatorTest {

    private final MaximumDrawdownCalculator calculator =
            new MaximumDrawdownCalculator();

    @Test
    void shouldCalculateMaximumDrawdown() {

        List<BigDecimal> equityCurve = List.of(
                new BigDecimal("100000"),
                new BigDecimal("120000"),
                new BigDecimal("110000"),
                new BigDecimal("90000"),
                new BigDecimal("115000")
        );

        BigDecimal result =
                calculator.calculateMaximumDrawdown(equityCurve);

        assertEquals(new BigDecimal("25.00"), result);
    }

    @Test
    void shouldReturnZeroWhenThereIsNoDrawdown() {

        List<BigDecimal> equityCurve = List.of(
                new BigDecimal("100000"),
                new BigDecimal("110000"),
                new BigDecimal("120000")
        );

        BigDecimal result =
                calculator.calculateMaximumDrawdown(equityCurve);

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldRejectEmptyEquityCurve() {

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateMaximumDrawdown(List.of()));
    }
}
