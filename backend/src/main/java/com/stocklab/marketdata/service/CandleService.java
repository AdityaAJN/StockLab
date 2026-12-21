
package com.stocklab.marketdata.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stocklab.marketdata.dto.CreateCandleRequest;
import com.stocklab.marketdata.entity.Candle;
import com.stocklab.marketdata.repository.CandleRepository;
import com.stocklab.strategy.enums.Timeframe;

@Service
public class CandleService {

    private final CandleRepository candleRepository;

    public CandleService(CandleRepository candleRepository) {
        this.candleRepository = candleRepository;
    }

    @Transactional(readOnly = true)
    public List<Candle> getCandles(
            String symbol,
            Timeframe timeframe,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Stock symbol is required");
        }

        if (timeframe == null) {
            throw new IllegalArgumentException("Timeframe is required");
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start and end times are required");
        }

        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time cannot be after end time");
        }

        return candleRepository
                .findBySymbolAndTimeframeAndCandleTimeBetweenOrderByCandleTimeAsc(
                        symbol.trim().toUpperCase(),
                        timeframe,
                        startTime,
                        endTime
                );
    }

    @Transactional
    public Candle saveCandle(CreateCandleRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Candle request is required");
        }

        if (request.getSymbol() == null || request.getSymbol().isBlank()) {
            throw new IllegalArgumentException("Stock symbol is required");
        }

        if (request.getTimeframe() == null) {
            throw new IllegalArgumentException("Timeframe is required");
        }

        if (request.getCandleTime() == null) {
            throw new IllegalArgumentException("Candle time is required");
        }

        if (request.getOpen() == null ||
            request.getHigh() == null ||
            request.getLow() == null ||
            request.getClose() == null) {
            throw new IllegalArgumentException("All OHLC prices are required");
        }

        if (request.getVolume() == null || request.getVolume() < 0) {
            throw new IllegalArgumentException("Volume must be zero or greater");
        }

        if (request.getOpen().signum() <= 0 ||
            request.getHigh().signum() <= 0 ||
            request.getLow().signum() <= 0 ||
            request.getClose().signum() <= 0) {
            throw new IllegalArgumentException("Prices must be greater than zero");
        }

        if (request.getHigh().compareTo(request.getLow()) < 0 ||
            request.getHigh().compareTo(request.getOpen()) < 0 ||
            request.getHigh().compareTo(request.getClose()) < 0 ||
            request.getLow().compareTo(request.getOpen()) > 0 ||
            request.getLow().compareTo(request.getClose()) > 0) {
            throw new IllegalArgumentException("Invalid OHLC price relationship");
        }

        String symbol = request.getSymbol().trim().toUpperCase();

        boolean exists = candleRepository.existsBySymbolAndTimeframeAndCandleTime(
                symbol,
                request.getTimeframe(),
                request.getCandleTime()
        );

        if (exists) {
            throw new IllegalArgumentException("Candle already exists");
        }

        Candle candle = new Candle();

        candle.setSymbol(symbol);
        candle.setTimeframe(request.getTimeframe());
        candle.setCandleTime(request.getCandleTime());
        candle.setOpen(request.getOpen());
        candle.setHigh(request.getHigh());
        candle.setLow(request.getLow());
        candle.setClose(request.getClose());
        candle.setVolume(request.getVolume());

        return candleRepository.save(candle);
    }
}
