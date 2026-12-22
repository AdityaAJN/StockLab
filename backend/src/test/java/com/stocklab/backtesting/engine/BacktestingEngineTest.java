
package com.stocklab.backtesting.engine;

import com.stocklab.backtesting.enums.SignalType;
import com.stocklab.backtesting.model.BacktestResult;
import com.stocklab.backtesting.model.Candle;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BacktestingEngineTest {

    @Test
    void shouldCalculateTradeProfitAndStatistics() {

        List<Candle> candles = createCandles();

        BacktestResult result = new BacktestingEngine().runBacktest(
                "TCS", candles, createTestStrategy(), 10
        );

        assertEquals(1, result.getTotalTrades());
        assertEquals(1, result.getWinningTrades());
        assertEquals(0, result.getLosingTrades());

        assertEquals(new BigDecimal("200"), result.getNetProfit());
        assertEquals(new BigDecimal("100.00"), result.getWinRate());
        assertEquals(new BigDecimal("100000"), result.getInitialCapital());
        assertEquals(new BigDecimal("100200"), result.getFinalCapital());
        assertEquals(new BigDecimal("200"), result.getGrossProfit());
        assertEquals(BigDecimal.ZERO, result.getGrossLoss());
        assertEquals(new BigDecimal("0.00"), result.getMaximumDrawdown());
        assertEquals(2, result.getEquityCurve().size());

        // Day 6 advanced analytics
        assertEquals(new BigDecimal("0.20"), result.getReturnPercentage());
        assertEquals(new BigDecimal("200"), result.getBestTradeProfit());
        assertEquals(BigDecimal.ZERO, result.getWorstTradeLoss());
        assertEquals(1, result.getMaximumConsecutiveWins());
        assertEquals(0, result.getMaximumConsecutiveLosses());
        assertEquals(new BigDecimal("0.03"), result.getAverageHoldingPeriodHours());
    }

    @Test
    void testBacktestWithCustomInitialCapital() {

        BacktestResult result = new BacktestingEngine().runBacktest(
                "TCS",
                createCandles(),
                createTestStrategy(),
                10,
                new BigDecimal("50000")
        );

        assertEquals(new BigDecimal("50000"), result.getInitialCapital());
        assertEquals(new BigDecimal("50200"), result.getFinalCapital());
        assertEquals(new BigDecimal("200"), result.getNetProfit());
    }

    @Test
    void shouldRejectInvalidInitialCapital() {

        BacktestingEngine engine = new BacktestingEngine();

        assertThrows(IllegalArgumentException.class, () ->
                engine.runBacktest(
                        "TCS", createCandles(), createTestStrategy(),
                        10, BigDecimal.ZERO
                )
        );

        assertThrows(IllegalArgumentException.class, () ->
                engine.runBacktest(
                        "TCS", createCandles(), createTestStrategy(),
                        10, null
                )
        );
    }

    @Test
    void shouldRejectInsufficientCapital() {

        BacktestingEngine engine = new BacktestingEngine();

        assertThrows(IllegalArgumentException.class, () ->
                engine.runBacktest(
                        "TCS",
                        createCandles(),
                        createTestStrategy(),
                        10,
                        new BigDecimal("500")
                )
        );
    }

    @Test
    void shouldRejectInvalidCandleClosingPrice() {

        List<Candle> candles = List.of(
                createCandle("100"),
                createCandle("0")
        );

        BacktestingEngine engine = new BacktestingEngine();

        assertThrows(IllegalArgumentException.class, () ->
                engine.runBacktest(
                        "TCS", candles, createTestStrategy(), 10
                )
        );
    }

    @Test
    void shouldRejectNonChronologicalCandles() {

        LocalDateTime now = LocalDateTime.now();

        List<Candle> candles = List.of(
                createCandleAt("100", now),
                createCandleAt("110", now.minusHours(1))
        );

        BacktestingEngine engine = new BacktestingEngine();

        assertThrows(IllegalArgumentException.class, () ->
                engine.runBacktest(
                        "TCS", candles, createTestStrategy(), 10
                )
        );
    }

    private List<Candle> createCandles() {
        LocalDateTime now = LocalDateTime.now();

        return List.of(
                createCandleAt("100", now),
                createCandleAt("110", now.plusMinutes(1)),
                createCandleAt("120", now.plusMinutes(2)),
                createCandleAt("130", now.plusMinutes(3))
        );
    }

    private TradingStrategy createTestStrategy() {
        return (data, index) -> {
            if (index == 0) {
                return SignalType.BUY;
            }
            if (index == 2) {
                return SignalType.SELL;
            }
            return SignalType.HOLD;
        };
    }

    private Candle createCandle(String close) {
        return createCandleAt(close, LocalDateTime.now());
    }

    private Candle createCandleAt(
            String close,
            LocalDateTime timestamp) {

        BigDecimal price = new BigDecimal(close);

        return new Candle(
                timestamp,
                price,
                price,
                price,
                price,
                1000L
        );
    }
}
