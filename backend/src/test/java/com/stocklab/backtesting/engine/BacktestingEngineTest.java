
package com.stocklab.backtesting.engine;

import com.stocklab.backtesting.enums.SignalType;
import com.stocklab.backtesting.model.BacktestResult;
import com.stocklab.backtesting.model.Candle;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BacktestingEngineTest {

    @Test
    void shouldCalculateTradeProfitAndStatistics() {

        List<Candle> candles = List.of(
                createCandle("100"),
                createCandle("110"),
                createCandle("120"),
                createCandle("130")
        );

        TradingStrategy testStrategy = (data, index) -> {
            if (index == 0) {
                return SignalType.BUY;
            }
            if (index == 2) {
                return SignalType.SELL;
            }
            return SignalType.HOLD;
        };

        BacktestingEngine engine = new BacktestingEngine();

        BacktestResult result = engine.runBacktest(
                "TCS",
                candles,
                testStrategy,
                10
        );

        assertEquals(1, result.getTotalTrades());
        assertEquals(1, result.getWinningTrades());
        assertEquals(0, result.getLosingTrades());

        assertEquals(
                new BigDecimal("200"),
                result.getNetProfit()
        );

        assertEquals(
                new BigDecimal("100.00"),
                result.getWinRate()
        );
        assertEquals(
        new BigDecimal("100000"),
        result.getInitialCapital()
);

assertEquals(
        new BigDecimal("100200"),
        result.getFinalCapital()
);

assertEquals(
        new BigDecimal("200"),
        result.getGrossProfit()
);

assertEquals(
        BigDecimal.ZERO,
        result.getGrossLoss()
);

assertEquals(
        new BigDecimal("0.00"),
        result.getMaximumDrawdown()
);

assertEquals(
        2,
        result.getEquityCurve().size()
);
    }

    private Candle createCandle(String close) {

        BigDecimal price = new BigDecimal(close);

        return new Candle(
                LocalDateTime.now(),
                price,
                price,
                price,
                price,
                1000L
        );
    }
}
