package com.backtesting.engine.service;

import com.backtesting.engine.domain.entity.PortfolioSnapshot;
import com.backtesting.engine.domain.entity.Trade;
import com.backtesting.engine.portfolio.Portfolio;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;

/**
 * Service for calculating performance metrics and risk statistics
 */
@Service
public class PerformanceMetricsService {
    
    @Value("${backtesting.performance.risk-free-rate:0.02}")
    private double riskFreeRate;
    
    /**
     * Calculate comprehensive performance metrics for a backtest
     */
    public BacktestingService.PerformanceMetrics calculateMetrics(Portfolio portfolio, 
                                                                List<Trade> trades, 
                                                                List<PortfolioSnapshot> snapshots) {
        
        BigDecimal totalReturn = calculateTotalReturn(portfolio);
        BigDecimal annualizedReturn = calculateAnnualizedReturn(portfolio, snapshots);
        BigDecimal sharpeRatio = calculateSharpeRatio(portfolio, snapshots);
        BigDecimal maxDrawdown = calculateMaxDrawdown(snapshots);
        BigDecimal winRate = calculateWinRate(trades);
        BigDecimal volatility = calculateVolatility(snapshots);
        
        return new BacktestingService.PerformanceMetrics(
            totalReturn, annualizedReturn, sharpeRatio, maxDrawdown, winRate, volatility
        );
    }
    
    /**
     * Calculate total return percentage
     */
    private BigDecimal calculateTotalReturn(Portfolio portfolio) {
        return portfolio.getTotalReturn();
    }
    
    /**
     * Calculate annualized return
     */
    private BigDecimal calculateAnnualizedReturn(Portfolio portfolio, List<PortfolioSnapshot> snapshots) {
        if (snapshots.size() < 2) {
            return BigDecimal.ZERO;
        }
        
        LocalDateTime startDate = snapshots.get(0).getSnapshotDate();
        LocalDateTime endDate = snapshots.get(snapshots.size() - 1).getSnapshotDate();
        
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal totalReturn = portfolio.getTotalReturn().divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);
        BigDecimal annualizedReturn = BigDecimal.ONE.add(totalReturn)
                .pow(1)
                .subtract(BigDecimal.ONE)
                .multiply(BigDecimal.valueOf(365.0 / days))
                .multiply(BigDecimal.valueOf(100));
        
        return annualizedReturn;
    }
    
    /**
     * Calculate Sharpe ratio
     */
    private BigDecimal calculateSharpeRatio(Portfolio portfolio, List<PortfolioSnapshot> snapshots) {
        if (snapshots.size() < 2) {
            return BigDecimal.ZERO;
        }
        
        List<BigDecimal> returns = calculateDailyReturns(snapshots);
        BigDecimal averageReturn = calculateAverageReturn(returns);
        BigDecimal volatility = calculateVolatilityFromReturns(returns);
        
        if (volatility.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal excessReturn = averageReturn.subtract(BigDecimal.valueOf(riskFreeRate / 252.0));
        BigDecimal sharpeRatio = excessReturn.divide(volatility, 6, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(Math.sqrt(252.0))); // Annualize
        
        return sharpeRatio;
    }
    
    /**
     * Calculate maximum drawdown
     */
    private BigDecimal calculateMaxDrawdown(List<PortfolioSnapshot> snapshots) {
        if (snapshots.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal maxDrawdown = BigDecimal.ZERO;
        BigDecimal peak = snapshots.get(0).getTotalValue();
        
        for (PortfolioSnapshot snapshot : snapshots) {
            BigDecimal currentValue = snapshot.getTotalValue();
            
            if (currentValue.compareTo(peak) > 0) {
                peak = currentValue;
            }
            
            BigDecimal drawdown = peak.subtract(currentValue).divide(peak, 6, RoundingMode.HALF_UP);
            if (drawdown.compareTo(maxDrawdown) > 0) {
                maxDrawdown = drawdown;
            }
        }
        
        return maxDrawdown.multiply(BigDecimal.valueOf(100)); // Convert to percentage
    }
    
    /**
     * Calculate win rate
     */
    private BigDecimal calculateWinRate(List<Trade> trades) {
        if (trades.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        long winningTrades = trades.stream()
                .filter(trade -> trade.getType() == Trade.TradeType.SELL || trade.getType() == Trade.TradeType.COVER)
                .count();
        
        return BigDecimal.valueOf(winningTrades)
                .divide(BigDecimal.valueOf(trades.size()), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
    
    /**
     * Calculate portfolio volatility
     */
    private BigDecimal calculateVolatility(List<PortfolioSnapshot> snapshots) {
        List<BigDecimal> returns = calculateDailyReturns(snapshots);
        return calculateVolatilityFromReturns(returns).multiply(BigDecimal.valueOf(Math.sqrt(252.0))); // Annualize
    }
    
    /**
     * Calculate daily returns from portfolio snapshots
     */
    private List<BigDecimal> calculateDailyReturns(List<PortfolioSnapshot> snapshots) {
        List<BigDecimal> returns = new ArrayList<>();
        
        for (int i = 1; i < snapshots.size(); i++) {
            BigDecimal previousValue = snapshots.get(i - 1).getTotalValue();
            BigDecimal currentValue = snapshots.get(i).getTotalValue();
            
            if (previousValue.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal dailyReturn = currentValue.subtract(previousValue)
                        .divide(previousValue, 6, RoundingMode.HALF_UP);
                returns.add(dailyReturn);
            }
        }
        
        return returns;
    }
    
    /**
     * Calculate average return
     */
    private BigDecimal calculateAverageReturn(List<BigDecimal> returns) {
        if (returns.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal sum = returns.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(returns.size()), 6, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate volatility from returns
     */
    private BigDecimal calculateVolatilityFromReturns(List<BigDecimal> returns) {
        if (returns.size() < 2) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal averageReturn = calculateAverageReturn(returns);
        
        BigDecimal sumSquaredDiff = returns.stream()
                .map(ret -> ret.subtract(averageReturn).pow(2))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal variance = sumSquaredDiff.divide(BigDecimal.valueOf(returns.size() - 1), 6, RoundingMode.HALF_UP);
        
        return BigDecimal.valueOf(Math.sqrt(variance.doubleValue()));
    }
    
    /**
     * Calculate Sortino ratio
     */
    public BigDecimal calculateSortinoRatio(Portfolio portfolio, List<PortfolioSnapshot> snapshots) {
        if (snapshots.size() < 2) {
            return BigDecimal.ZERO;
        }
        
        List<BigDecimal> returns = calculateDailyReturns(snapshots);
        BigDecimal averageReturn = calculateAverageReturn(returns);
        BigDecimal downsideDeviation = calculateDownsideDeviation(returns, averageReturn);
        
        if (downsideDeviation.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal excessReturn = averageReturn.subtract(BigDecimal.valueOf(riskFreeRate / 252.0));
        BigDecimal sortinoRatio = excessReturn.divide(downsideDeviation, 6, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(Math.sqrt(252.0))); // Annualize
        
        return sortinoRatio;
    }
    
    /**
     * Calculate downside deviation
     */
    private BigDecimal calculateDownsideDeviation(List<BigDecimal> returns, BigDecimal targetReturn) {
        List<BigDecimal> downsideReturns = returns.stream()
                .filter(ret -> ret.compareTo(targetReturn) < 0)
                .map(ret -> targetReturn.subtract(ret).pow(2))
                .toList();
        
        if (downsideReturns.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal sumSquaredDownside = downsideReturns.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return BigDecimal.valueOf(Math.sqrt(sumSquaredDownside.divide(
                BigDecimal.valueOf(downsideReturns.size()), 6, RoundingMode.HALF_UP).doubleValue()));
    }
    
    /**
     * Calculate Calmar ratio
     */
    public BigDecimal calculateCalmarRatio(Portfolio portfolio, List<PortfolioSnapshot> snapshots) {
        BigDecimal annualizedReturn = calculateAnnualizedReturn(portfolio, snapshots);
        BigDecimal maxDrawdown = calculateMaxDrawdown(snapshots);
        
        if (maxDrawdown.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        return annualizedReturn.divide(maxDrawdown, 6, RoundingMode.HALF_UP);
    }
}
