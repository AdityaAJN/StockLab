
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

    private List<BigDecimal> equityCurve = new ArrayList<>();
    private List<Trade> trades = new ArrayList<>();

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public BigDecimal getInitialCapital() { return initialCapital; }
    public void setInitialCapital(BigDecimal value) { this.initialCapital = value; }

    public BigDecimal getFinalCapital() { return finalCapital; }
    public void setFinalCapital(BigDecimal value) { this.finalCapital = value; }

    public int getTotalTrades() { return totalTrades; }
    public void setTotalTrades(int value) { this.totalTrades = value; }

    public int getWinningTrades() { return winningTrades; }
    public void setWinningTrades(int value) { this.winningTrades = value; }

    public int getLosingTrades() { return losingTrades; }
    public void setLosingTrades(int value) { this.losingTrades = value; }

    public BigDecimal getGrossProfit() { return grossProfit; }
    public void setGrossProfit(BigDecimal value) { this.grossProfit = value; }

    public BigDecimal getGrossLoss() { return grossLoss; }
    public void setGrossLoss(BigDecimal value) { this.grossLoss = value; }

    public BigDecimal getNetProfit() { return netProfit; }
    public void setNetProfit(BigDecimal value) { this.netProfit = value; }

    public BigDecimal getWinRate() { return winRate; }
    public void setWinRate(BigDecimal value) { this.winRate = value; }

    public BigDecimal getProfitFactor() { return profitFactor; }
    public void setProfitFactor(BigDecimal value) { this.profitFactor = value; }

    public BigDecimal getAverageWin() { return averageWin; }
    public void setAverageWin(BigDecimal value) { this.averageWin = value; }

    public BigDecimal getAverageLoss() { return averageLoss; }
    public void setAverageLoss(BigDecimal value) { this.averageLoss = value; }

    public BigDecimal getRiskRewardRatio() { return riskRewardRatio; }
    public void setRiskRewardRatio(BigDecimal value) { this.riskRewardRatio = value; }

    public BigDecimal getMaximumDrawdown() { return maximumDrawdown; }
    public void setMaximumDrawdown(BigDecimal value) { this.maximumDrawdown = value; }

    public List<BigDecimal> getEquityCurve() { return equityCurve; }
    public void setEquityCurve(List<BigDecimal> value) { this.equityCurve = value; }

    public List<Trade> getTrades() { return trades; }
    public void setTrades(List<Trade> value) { this.trades = value; }
}
