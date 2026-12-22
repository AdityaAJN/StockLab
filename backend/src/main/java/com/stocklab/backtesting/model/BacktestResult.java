package com.stocklab.backtesting.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BacktestResult {

    private String symbol;

    private BigDecimal initialCapital = BigDecimal.ZERO;
    private BigDecimal finalCapital = BigDecimal.ZERO;

    private int totalTrades;
    private int winningTrades;
    private int losingTrades;

    private BigDecimal grossProfit = BigDecimal.ZERO;
    private BigDecimal grossLoss = BigDecimal.ZERO;
    private BigDecimal netProfit = BigDecimal.ZERO;

    private BigDecimal winRate = BigDecimal.ZERO;
    private BigDecimal profitFactor = BigDecimal.ZERO;
    private BigDecimal averageWin = BigDecimal.ZERO;
    private BigDecimal averageLoss = BigDecimal.ZERO;
    private BigDecimal riskRewardRatio = BigDecimal.ZERO;
    private BigDecimal maximumDrawdown = BigDecimal.ZERO;

    // Day 6 advanced analytics
    private BigDecimal returnPercentage = BigDecimal.ZERO;
    private BigDecimal bestTradeProfit = BigDecimal.ZERO;
    private BigDecimal worstTradeLoss = BigDecimal.ZERO;
    private int maximumConsecutiveWins;
    private int maximumConsecutiveLosses;
    private BigDecimal averageHoldingPeriodHours = BigDecimal.ZERO;

    private List<BigDecimal> equityCurve = new ArrayList<>();
    private List<Trade> trades = new ArrayList<>();

    public String getSymbol() { return symbol; }
    public void setSymbol(String value) { symbol = value; }

    public BigDecimal getInitialCapital() { return initialCapital; }
    public void setInitialCapital(BigDecimal value) { initialCapital = value; }

    public BigDecimal getFinalCapital() { return finalCapital; }
    public void setFinalCapital(BigDecimal value) { finalCapital = value; }

    public int getTotalTrades() { return totalTrades; }
    public void setTotalTrades(int value) { totalTrades = value; }

    public int getWinningTrades() { return winningTrades; }
    public void setWinningTrades(int value) { winningTrades = value; }

    public int getLosingTrades() { return losingTrades; }
    public void setLosingTrades(int value) { losingTrades = value; }

    public BigDecimal getGrossProfit() { return grossProfit; }
    public void setGrossProfit(BigDecimal value) { grossProfit = value; }

    public BigDecimal getGrossLoss() { return grossLoss; }
    public void setGrossLoss(BigDecimal value) { grossLoss = value; }

    public BigDecimal getNetProfit() { return netProfit; }
    public void setNetProfit(BigDecimal value) { netProfit = value; }

    public BigDecimal getWinRate() { return winRate; }
    public void setWinRate(BigDecimal value) { winRate = value; }

    public BigDecimal getProfitFactor() { return profitFactor; }
    public void setProfitFactor(BigDecimal value) { profitFactor = value; }

    public BigDecimal getAverageWin() { return averageWin; }
    public void setAverageWin(BigDecimal value) { averageWin = value; }

    public BigDecimal getAverageLoss() { return averageLoss; }
    public void setAverageLoss(BigDecimal value) { averageLoss = value; }

    public BigDecimal getRiskRewardRatio() { return riskRewardRatio; }
    public void setRiskRewardRatio(BigDecimal value) { riskRewardRatio = value; }

    public BigDecimal getMaximumDrawdown() { return maximumDrawdown; }
    public void setMaximumDrawdown(BigDecimal value) { maximumDrawdown = value; }

    public BigDecimal getReturnPercentage() { return returnPercentage; }
    public void setReturnPercentage(BigDecimal value) { returnPercentage = value; }

    public BigDecimal getBestTradeProfit() { return bestTradeProfit; }
    public void setBestTradeProfit(BigDecimal value) { bestTradeProfit = value; }

    public BigDecimal getWorstTradeLoss() { return worstTradeLoss; }
    public void setWorstTradeLoss(BigDecimal value) { worstTradeLoss = value; }

    public int getMaximumConsecutiveWins() { return maximumConsecutiveWins; }
    public void setMaximumConsecutiveWins(int value) { maximumConsecutiveWins = value; }

    public int getMaximumConsecutiveLosses() { return maximumConsecutiveLosses; }
    public void setMaximumConsecutiveLosses(int value) { maximumConsecutiveLosses = value; }

    public BigDecimal getAverageHoldingPeriodHours() { return averageHoldingPeriodHours; }
    public void setAverageHoldingPeriodHours(BigDecimal value) {
        averageHoldingPeriodHours = value;
    }

    public List<BigDecimal> getEquityCurve() { return equityCurve; }
    public void setEquityCurve(List<BigDecimal> value) { equityCurve = value; }

    public List<Trade> getTrades() { return trades; }
    public void setTrades(List<Trade> value) { trades = value; }
}
