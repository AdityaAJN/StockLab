
package com.stocklab.backtest.analytics;
import java.util.Objects;
import java.math.BigDecimal;
import java.util.List;

public class BacktestAnalyticsService {

    private final MaximumDrawdownCalculator drawdownCalculator =
            new MaximumDrawdownCalculator();

    private final WinRateCalculator winRateCalculator =
            new WinRateCalculator();

    private final ProfitFactorCalculator profitFactorCalculator =
            new ProfitFactorCalculator();

    private final TradePerformanceCalculator tradePerformanceCalculator =
            new TradePerformanceCalculator();

    private final RiskRewardCalculator riskRewardCalculator =
            new RiskRewardCalculator();

    public BacktestPerformanceReport generateReport(
        
            List<BigDecimal> equityCurve,
            int totalTrades,
            int winningTrades,
            int losingTrades,
            BigDecimal grossProfit,
            BigDecimal grossLoss) {
                Objects.requireNonNull(grossProfit, "Gross profit cannot be null");
Objects.requireNonNull(grossLoss, "Gross loss cannot be null");

if (grossProfit.compareTo(BigDecimal.ZERO) < 0
        || grossLoss.compareTo(BigDecimal.ZERO) < 0) {
    throw new IllegalArgumentException(
            "Gross profit and gross loss must be non-negative");
}

        if (equityCurve == null || equityCurve.isEmpty()) {
            throw new IllegalArgumentException(
                    "Equity curve cannot be empty");
        }

        if (totalTrades < 0 || winningTrades < 0 || losingTrades < 0
                || winningTrades + losingTrades > totalTrades) {
            throw new IllegalArgumentException(
                    "Invalid trade counts");
        }

        BigDecimal initialCapital = equityCurve.get(0);
        BigDecimal finalCapital =
                equityCurve.get(equityCurve.size() - 1);

        BigDecimal netProfit = grossProfit.subtract(grossLoss);

        BigDecimal winRate =
                winRateCalculator.calculateWinRate(
                        winningTrades, totalTrades);

        BigDecimal profitFactor =
                profitFactorCalculator.calculateProfitFactor(
                        grossProfit, grossLoss);

        BigDecimal averageWin =
                tradePerformanceCalculator.calculateAverageWin(
                        grossProfit, winningTrades);

        BigDecimal averageLoss =
                tradePerformanceCalculator.calculateAverageLoss(
                        grossLoss, losingTrades);

        BigDecimal riskReward =
                riskRewardCalculator.calculateRiskReward(
                        averageWin, averageLoss);

        BigDecimal maximumDrawdown =
                drawdownCalculator.calculateMaximumDrawdown(
                        equityCurve);

        return new BacktestPerformanceReport(
                initialCapital,
                finalCapital,
                netProfit,
                totalTrades,
                winningTrades,
                losingTrades,
                winRate,
                profitFactor,
                averageWin,
                averageLoss,
                riskReward,
                maximumDrawdown
        );
    }
}
