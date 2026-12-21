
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

    private final BacktestAnalyticsService analyticsService =
            new BacktestAnalyticsService();

    public BacktestResult runBacktest(
            String symbol,
            List<Candle> candles,
            TradingStrategy strategy,
            int quantity) {

        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol is required");
        }

        if (candles == null || candles.isEmpty()) {
            throw new IllegalArgumentException("Candle data is required");
        }

        if (strategy == null) {
            throw new IllegalArgumentException("Strategy is required");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        BacktestResult result = new BacktestResult();
        result.setSymbol(symbol);

        BigDecimal entryPrice = null;
        java.time.LocalDateTime entryTime = null;

        for (int i = 0; i < candles.size(); i++) {

            Candle candle = candles.get(i);

            SignalType signal = strategy.generateSignal(candles, i);

            if (signal == null) {
                throw new IllegalStateException("Strategy returned null signal");
            }

            if (signal == SignalType.BUY && entryPrice == null) {

                entryPrice = candle.getClose();
                entryTime = candle.getTimestamp();

            } else if (signal == SignalType.SELL && entryPrice != null) {

                Trade trade = createTrade(
                        symbol, entryTime, candle.getTimestamp(),
                        entryPrice, candle.getClose(), quantity
                );

                result.getTrades().add(trade);

                entryPrice = null;
                entryTime = null;
            }
        }

        if (entryPrice != null) {

            Candle lastCandle = candles.get(candles.size() - 1);

            Trade trade = createTrade(
                    symbol, entryTime, lastCandle.getTimestamp(),
                    entryPrice, lastCandle.getClose(), quantity
            );

            result.getTrades().add(trade);
        }

        calculateStatistics(result);

        return result;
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

    private void calculateStatistics(BacktestResult result) {

        BigDecimal grossProfit = BigDecimal.ZERO;
        BigDecimal grossLoss = BigDecimal.ZERO;

        int winningTrades = 0;
        int losingTrades = 0;

        BigDecimal initialCapital = new BigDecimal("100000");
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
