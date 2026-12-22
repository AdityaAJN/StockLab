package com.stocklab.backtesting.service;

import com.stocklab.backtesting.dto.BacktestRequest;
import com.stocklab.backtesting.dto.CompareBacktestsRequest;
import com.stocklab.backtesting.dto.BacktestComparisonResult;
import com.stocklab.backtesting.engine.BacktestingEngine;
import com.stocklab.backtesting.engine.SmaCrossoverStrategy;
import com.stocklab.backtesting.engine.TradingStrategy;
import com.stocklab.backtesting.model.BacktestResult;
import com.stocklab.strategy.entity.Strategy;
import com.stocklab.strategy.enums.StrategyType;
import com.stocklab.strategy.repository.StrategyRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.UUID;

@Service
public class BacktestService {

    private static final BigDecimal DEFAULT_INITIAL_CAPITAL =
            new BigDecimal("100000");

    private final StrategyRepository strategyRepository;
    private final BacktestMarketDataService marketDataService;

    public BacktestService(
            StrategyRepository strategyRepository,
            BacktestMarketDataService marketDataService) {

        this.strategyRepository = strategyRepository;
        this.marketDataService = marketDataService;
    }

    @Transactional(readOnly = true)
    public BacktestResult runBacktest(BacktestRequest request) {

        if (request.startTime().isAfter(request.endTime())) {
            throw new IllegalArgumentException(
                    "Start time cannot be after end time"
            );
        }

        Strategy savedStrategy = strategyRepository
                .findById(request.strategyId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Strategy not found: " + request.strategyId()
                ));

        TradingStrategy tradingStrategy =
                createTradingStrategy(savedStrategy);

        List<com.stocklab.backtesting.model.Candle> candles =
                marketDataService.getCandles(
                        savedStrategy.getSymbol(),
                        savedStrategy.getTimeframe(),
                        request.startTime(),
                        request.endTime()
                );

        BigDecimal initialCapital = request.initialCapital() != null
                ? request.initialCapital()
                : DEFAULT_INITIAL_CAPITAL;

        BacktestingEngine engine = new BacktestingEngine();

        return engine.runBacktest(
                savedStrategy.getSymbol(),
                candles,
                tradingStrategy,
                request.quantity(),
                initialCapital
        );
    }


    @Transactional(readOnly = true)
    public List<BacktestComparisonResult> compareBacktests(
            CompareBacktestsRequest request) {

        if (request == null || request.backtests() == null
                || request.backtests().size() < 2
                || request.backtests().size() > 5) {
            throw new IllegalArgumentException(
                    "Provide between 2 and 5 backtests for comparison"
            );
        }

        List<BacktestComparisonResult> comparisons = new ArrayList<>();

        for (BacktestRequest backtestRequest : request.backtests()) {

            if (backtestRequest == null) {
                throw new IllegalArgumentException(
                        "Backtest request cannot be null"
                );
            }

            UUID strategyId = backtestRequest.strategyId();

            Strategy strategy = strategyRepository.findById(strategyId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Strategy not found: " + strategyId
                    ));

            BacktestResult result = runBacktest(backtestRequest);

            comparisons.add(new BacktestComparisonResult(
                    strategy.getId(),
                    strategy.getName(),
                    result.getSymbol(),
                    result.getNetProfit(),
                    result.getReturnPercentage(),
                    result.getWinRate(),
                    result.getProfitFactor(),
                    result.getMaximumDrawdown(),
                    result.getTotalTrades(),
                    result
            ));
        }

        // Sort from highest to lowest return percentage
        comparisons.sort((first, second) ->
                second.returnPercentage().compareTo(
                        first.returnPercentage()
                )
        );

        return comparisons;
    }

    private TradingStrategy createTradingStrategy(Strategy strategy) {

        if (strategy.getStrategyType() == StrategyType.CODE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "CODE strategies are not executable yet. "
                    + "This MVP currently supports visual SMA crossover strategies."
            );
        }

        Map<String, Object> configuration =
                strategy.getConfiguration();

        if (configuration == null) {
            throw new IllegalArgumentException(
                    "Strategy configuration is missing"
            );
        }

        int shortPeriod = readPositiveInteger(
                configuration,
                "shortPeriod"
        );

        int longPeriod = readPositiveInteger(
                configuration,
                "longPeriod"
        );

        if (shortPeriod >= longPeriod) {
            throw new IllegalArgumentException(
                    "shortPeriod must be smaller than longPeriod"
            );
        }

        return new SmaCrossoverStrategy(shortPeriod, longPeriod);
    }

    private int readPositiveInteger(
            Map<String, Object> configuration,
            String key) {

        Object value = configuration.get(key);

        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException(
                    "Strategy configuration must contain numeric " + key
            );
        }

        double numericValue = number.doubleValue();

        if (!Double.isFinite(numericValue)
                || numericValue != Math.rint(numericValue)
                || numericValue <= 0
                || numericValue > Integer.MAX_VALUE) {

            throw new IllegalArgumentException(
                    key + " must be a positive whole number"
            );
        }

        return (int) numericValue;
    }
}
