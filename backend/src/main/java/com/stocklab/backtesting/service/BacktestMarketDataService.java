package com.stocklab.backtesting.service;

import com.stocklab.marketdata.repository.CandleRepository;
import com.stocklab.strategy.enums.Timeframe;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BacktestMarketDataService {

    private final CandleRepository candleRepository;

    public BacktestMarketDataService(CandleRepository candleRepository) {
        this.candleRepository = candleRepository;
    }

    @Transactional(readOnly = true)
    public List<com.stocklab.backtesting.model.Candle> getCandles(
            String symbol,
            Timeframe timeframe,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Stock symbol is required.");
        }

        if (timeframe == null) {
            throw new IllegalArgumentException("Timeframe is required.");
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Start time and end time are required.");
        }

        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException(
                    "Start time cannot be after end time.");
        }

        List<com.stocklab.marketdata.entity.Candle> marketCandles =
                candleRepository
                        .findBySymbolAndTimeframeAndCandleTimeBetweenOrderByCandleTimeAsc(
                                symbol.trim().toUpperCase(),
                                timeframe,
                                startTime,
                                endTime
                        );

        if (marketCandles.isEmpty()) {
            throw new IllegalArgumentException(
                    "No historical candle data found for "
                            + symbol + " and timeframe " + timeframe);
        }

        return marketCandles.stream()
                .map(candle -> new com.stocklab.backtesting.model.Candle(
                        candle.getCandleTime(),
                        candle.getOpen(),
                        candle.getHigh(),
                        candle.getLow(),
                        candle.getClose(),
                        candle.getVolume()
                ))
                .collect(Collectors.toList());
    }
}
