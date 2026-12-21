
package com.stocklab.backtesting.engine;

import com.stocklab.backtesting.enums.SignalType;
import com.stocklab.backtesting.model.Candle;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SmaCrossoverStrategyTest {

    private Candle createCandle(String close) {
        return new Candle(
                LocalDateTime.now(),
                new BigDecimal(close),
                new BigDecimal(close),
                new BigDecimal(close),
                new BigDecimal(close),
                1000L
        );
    }

    @Test
    void shouldGenerateBuySignal() {

        List<Candle> candles = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            candles.add(createCandle("100"));
        }

        for (int i = 0; i < 10; i++) {
            candles.add(createCandle("90"));
        }

        candles.add(createCandle("200"));

        SmaCrossoverStrategy strategy =
                new SmaCrossoverStrategy(5, 10);

        SignalType signal =
                strategy.generateSignal(candles, 30);

        assertEquals(SignalType.BUY, signal);
    }

    @Test
    void shouldGenerateSellSignal() {

        List<Candle> candles = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            candles.add(createCandle("100"));
        }

        for (int i = 0; i < 10; i++) {
            candles.add(createCandle("110"));
        }

        candles.add(createCandle("50"));

        SmaCrossoverStrategy strategy =
                new SmaCrossoverStrategy(5, 10);

        SignalType signal =
                strategy.generateSignal(candles, 30);

        assertEquals(SignalType.SELL, signal);
    }

    @Test
    void shouldGenerateHoldSignal() {

        List<Candle> candles = new ArrayList<>();

        for (int i = 0; i < 30; i++) {
            candles.add(createCandle("100"));
        }

        SmaCrossoverStrategy strategy =
                new SmaCrossoverStrategy(5, 10);

        SignalType signal =
                strategy.generateSignal(candles, 29);

        assertEquals(SignalType.HOLD, signal);
    }
}
