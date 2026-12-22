
package com.stocklab.backtesting.engine;

import com.stocklab.backtesting.enums.SignalType;
import com.stocklab.backtesting.model.BacktestResult;
import com.stocklab.backtesting.model.Candle;
import com.stocklab.backtesting.model.Trade;
import com.stocklab.backtest.analytics.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BacktestingEngine {

    private static final BigDecimal DEFAULT_INITIAL_CAPITAL =
            new BigDecimal("100000");

    private final BacktestAnalyticsService analyticsService =
            new BacktestAnalyticsService();

    public BacktestResult runBacktest(
            String symbol,
            List<Candle> candles,
            TradingStrategy strategy,
            int quantity) {

        return runBacktest(
                symbol, candles, strategy, quantity,
                DEFAULT_INITIAL_CAPITAL
        );
    }

    public BacktestResult runBacktest(
            String symbol,
            List<Candle> candles,
            TradingStrategy strategy,
            int quantity,
            BigDecimal initialCapital) {

        validateInputs(symbol, candles, strategy, quantity, initialCapital);
        validateCandles(candles);

        BacktestResult result = new BacktestResult();
        result.setSymbol(symbol);

        BigDecimal entryPrice = null;
        java.time.LocalDateTime entryTime = null;

        BigDecimal availableCapital = initialCapital;

        for (int i = 0; i < candles.size(); i++) {

            Candle candle = candles.get(i);

            SignalType signal = strategy.generateSignal(candles, i);

            if (signal == null) {
                throw new IllegalStateException(
                        "Strategy returned null signal"
                );
            }

            if (signal == SignalType.BUY && entryPrice == null) {

                BigDecimal investment = candle.getClose()
                        .multiply(BigDecimal.valueOf(quantity));

                if (investment.compareTo(availableCapital) > 0) {
                    throw new IllegalArgumentException(
                            "Insufficient capital to execute BUY trade"
                    );
                }

                entryPrice = candle.getClose();
                entryTime = candle.getTimestamp();

            } else if (signal == SignalType.SELL &&
                    entryPrice != null) {

                Trade trade = createTrade(
                        symbol,
                        entryTime,
                        candle.getTimestamp(),
                        entryPrice,
                        candle.getClose(),
                        quantity
                );

                result.getTrades().add(trade);

                availableCapital = availableCapital.add(
                        trade.getProfitLoss()
                );

                entryPrice = null;
                entryTime = null;
            }
        }

        // Close any remaining open position
        if (entryPrice != null) {

            Candle lastCandle = candles.get(candles.size() - 1);

            Trade trade = createTrade(
                    symbol,
                    entryTime,
                    lastCandle.getTimestamp(),
                    entryPrice,
                    lastCandle.getClose(),
                    quantity
            );

            result.getTrades().add(trade);
        }

        calculateStatistics(result, initialCapital);

        return result;
    }

    private void validateInputs(
            String symbol,
            List<Candle> candles,
            TradingStrategy strategy,
            int quantity,
            BigDecimal initialCapital) {

        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol is required");
        }

        if (candles == null || candles.isEmpty()) {
            throw new IllegalArgumentException(
                    "Candle data is required"
            );
        }

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Strategy is required"
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive"
            );
        }

        if (initialCapital == null ||
                initialCapital.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Initial capital must be positive"
            );
        }
    }

    private void validateCandles(List<Candle> candles) {

        java.time.LocalDateTime previousTimestamp = null;

        for (Candle candle : candles) {

            if (candle == null) {
                throw new IllegalArgumentException(
                        "Candle data cannot contain null values"
                );
            }

            if (candle.getTimestamp() == null) {
                throw new IllegalArgumentException(
                        "Candle timestamp is required"
                );
            }

            if (candle.getClose() == null ||
                    candle.getClose().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Candle closing price must be positive"
                );
            }

            if (previousTimestamp != null &&
                    candle.getTimestamp().isBefore(previousTimestamp)) {
                throw new IllegalArgumentException(
                        "Candle timestamps must be chronological"
                );
            }

            previousTimestamp = candle.getTimestamp();
        }
    }

    private Trade createTrade(
            String symbol,
            java.time.LocalDateTime entryTime,
            java.time.LocalDateTime exitTime,
            BigDecimal entryPrice,
            BigDecimal exitPrice,
            int quantity) {

        BigDecimal profitLoss = exitPrice
                .subtract(entryPrice)
                .multiply(BigDecimal.valueOf(quantity));

        Trade trade = new Trade();

        trade.setSymbol(symbol);
        trade.setEntryTime(entryTime);
        trade.setExitTime(exitTime);
        trade.setEntryPrice(entryPrice);
        trade.setExitPrice(exitPrice);
        trade.setQuantity(quantity);
        trade.setProfitLoss(profitLoss);
        trade.setTradeType("BUY");

        return trade;
    }

    private void calculateStatistics(
            BacktestResult result,
            BigDecimal initialCapital) {

        BigDecimal grossProfit = BigDecimal.ZERO;
        BigDecimal grossLoss = BigDecimal.ZERO;

        int winningTrades = 0;
        int losingTrades = 0;

        BigDecimal currentCapital = initialCapital;

        List<BigDecimal> equityCurve = new ArrayList<>();
        equityCurve.add(initialCapital);

        for (Trade trade : result.getTrades()) {

            BigDecimal pnl = trade.getProfitLoss();

            if (pnl.compareTo(BigDecimal.ZERO) > 0) {
                grossProfit = grossProfit.add(pnl);
                winningTrades++;
            } else if (pnl.compareTo(BigDecimal.ZERO) < 0) {
                grossLoss = grossLoss.add(pnl.abs());
                losingTrades++;
            }

            currentCapital = currentCapital.add(pnl);
            equityCurve.add(currentCapital);
        }

        int totalTrades = result.getTrades().size();

        BacktestPerformanceReport report =
                analyticsService.generateReport(
                        equityCurve,
                        totalTrades,
                        winningTrades,
                        losingTrades,
                        grossProfit,
                        grossLoss
                );

        result.setInitialCapital(report.initialCapital());
        result.setFinalCapital(report.finalCapital());
        result.setNetProfit(report.netProfit());

        result.setTotalTrades(report.totalTrades());
        result.setWinningTrades(report.winningTrades());
        result.setLosingTrades(report.losingTrades());

        result.setGrossProfit(grossProfit);
        result.setGrossLoss(grossLoss);

        result.setWinRate(report.winRate());
        result.setProfitFactor(report.profitFactor());
        result.setAverageWin(report.averageWin());
        result.setAverageLoss(report.averageLoss());
        result.setRiskRewardRatio(report.riskRewardRatio());
        result.setMaximumDrawdown(report.maximumDrawdown());

        result.setEquityCurve(equityCurve);
    }
}

