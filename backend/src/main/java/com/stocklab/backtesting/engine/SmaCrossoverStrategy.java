
package com.stocklab.backtesting.engine;

import com.stocklab.backtesting.enums.SignalType;
import com.stocklab.backtesting.model.Candle;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class SmaCrossoverStrategy implements TradingStrategy {

    private final int shortPeriod;
    private final int longPeriod;

    public SmaCrossoverStrategy(int shortPeriod, int longPeriod) {

        if (shortPeriod <= 0 || longPeriod <= 0 ||
                shortPeriod >= longPeriod) {
            throw new IllegalArgumentException(
                    "Short period must be positive and smaller than long period"
            );
        }

        this.shortPeriod = shortPeriod;
        this.longPeriod = longPeriod;
    }

    @Override
    public SignalType generateSignal(List<Candle> candles, int currentIndex) {

        if (candles == null || currentIndex < longPeriod ||
                currentIndex >= candles.size()) {
            return SignalType.HOLD;
        }

        BigDecimal previousShort = calculateSMA(
                candles, currentIndex - 1, shortPeriod
        );

        BigDecimal previousLong = calculateSMA(
                candles, currentIndex - 1, longPeriod
        );

        BigDecimal currentShort = calculateSMA(
                candles, currentIndex, shortPeriod
        );

        BigDecimal currentLong = calculateSMA(
                candles, currentIndex, longPeriod
        );

        if (previousShort.compareTo(previousLong) <= 0 &&
                currentShort.compareTo(currentLong) > 0) {
            return SignalType.BUY;
        }

        if (previousShort.compareTo(previousLong) >= 0 &&
                currentShort.compareTo(currentLong) < 0) {
            return SignalType.SELL;
        }

        return SignalType.HOLD;
    }

    private BigDecimal calculateSMA(
            List<Candle> candles,
            int endIndex,
            int period) {

        BigDecimal sum = BigDecimal.ZERO;

        for (int i = endIndex - period + 1; i <= endIndex; i++) {
            sum = sum.add(candles.get(i).getClose());
        }

        return sum.divide(
                BigDecimal.valueOf(period),
                4,
                RoundingMode.HALF_UP
        );
    }
}
