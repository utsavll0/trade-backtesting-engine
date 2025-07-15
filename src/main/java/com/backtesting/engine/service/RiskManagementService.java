package com.backtesting.engine.service;

import com.backtesting.engine.domain.entity.MarketData;
import com.backtesting.engine.portfolio.Portfolio;
import com.backtesting.engine.strategy.TradingStrategy.TradeSignal;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service for managing risk and validating trades
 */
@Service
public class RiskManagementService {
    
    @Value("${backtesting.risk.max-position-size:0.1}")
    private double maxPositionSize;
    
    @Value("${backtesting.risk.max-drawdown:0.25}")
    private double maxDrawdown;
    
    @Value("${backtesting.risk.max-daily-loss:0.05}")
    private double maxDailyLoss;
    
    /**
     * Validate if a trade should be executed based on risk parameters
     */
    public boolean validateTrade(TradeSignal signal, Portfolio portfolio, MarketData marketData) {
        // Check position size limits
        if (!validatePositionSize(signal, portfolio, marketData)) {
            return false;
        }
        
        // Check drawdown limits
        if (!validateDrawdown(portfolio)) {
            return false;
        }
        
        // Check daily loss limits
        if (!validateDailyLoss(portfolio)) {
            return false;
        }
        
        // Check volatility limits
        if (!validateVolatility(portfolio)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate position size limits
     */
    private boolean validatePositionSize(TradeSignal signal, Portfolio portfolio, MarketData marketData) {
        if (signal.getType() == TradeSignal.SignalType.BUY || signal.getType() == TradeSignal.SignalType.SHORT) {
            BigDecimal portfolioValue = portfolio.getTotalValue();
            BigDecimal tradeValue = marketData.getClose().multiply(BigDecimal.valueOf(100)); // Assume 100 shares
            
            BigDecimal positionSizeRatio = tradeValue.divide(portfolioValue, 4, RoundingMode.HALF_UP);
            
            return positionSizeRatio.compareTo(BigDecimal.valueOf(maxPositionSize)) <= 0;
        }
        
        return true;
    }
    
    /**
     * Validate drawdown limits
     */
    private boolean validateDrawdown(Portfolio portfolio) {
        BigDecimal totalReturn = portfolio.getTotalReturn();
        BigDecimal maxDrawdownThreshold = BigDecimal.valueOf(maxDrawdown * 100);
        
        return totalReturn.compareTo(maxDrawdownThreshold.negate()) >= 0;
    }
    
    /**
     * Validate daily loss limits
     */
    private boolean validateDailyLoss(Portfolio portfolio) {
        // TODO: Implement daily loss calculation
        // For now, return true
        return true;
    }
    
    /**
     * Validate volatility limits
     */
    private boolean validateVolatility(Portfolio portfolio) {
        // TODO: Implement volatility calculation
        // For now, return true
        return true;
    }
    
    /**
     * Calculate Value at Risk (VaR) for the portfolio
     */
    public BigDecimal calculateVaR(Portfolio portfolio, double confidenceLevel, int timeHorizon) {
        // TODO: Implement VaR calculation
        // For now, return a simple estimate
        BigDecimal portfolioValue = portfolio.getTotalValue();
        BigDecimal volatility = BigDecimal.valueOf(0.15); // 15% annual volatility
        BigDecimal timeFactor = BigDecimal.valueOf(Math.sqrt(timeHorizon / 252.0)); // Daily to annual
        
        BigDecimal var = portfolioValue.multiply(volatility).multiply(timeFactor)
                .multiply(BigDecimal.valueOf(confidenceLevel));
        
        return var;
    }
    
    /**
     * Calculate maximum position size based on risk parameters
     */
    public int calculateMaxPositionSize(String symbol, BigDecimal price, Portfolio portfolio) {
        BigDecimal portfolioValue = portfolio.getTotalValue();
        BigDecimal maxPositionValue = portfolioValue.multiply(BigDecimal.valueOf(maxPositionSize));
        
        return maxPositionValue.divide(price, 0, RoundingMode.DOWN).intValue();
    }
    
    /**
     * Check if portfolio is within risk limits
     */
    public boolean isPortfolioWithinRiskLimits(Portfolio portfolio) {
        return validateDrawdown(portfolio) && validateDailyLoss(portfolio) && validateVolatility(portfolio);
    }
    
    /**
     * Get risk metrics for the portfolio
     */
    public RiskMetrics getRiskMetrics(Portfolio portfolio) {
        BigDecimal totalReturn = portfolio.getTotalReturn();
        BigDecimal maxDrawdownValue = totalReturn.compareTo(BigDecimal.ZERO) < 0 ? totalReturn : BigDecimal.ZERO;
        
        return new RiskMetrics(
            totalReturn,
            maxDrawdownValue,
            calculateVaR(portfolio, 0.95, 1), // 95% VaR, 1 day
            calculateVaR(portfolio, 0.99, 1)  // 99% VaR, 1 day
        );
    }
    
    /**
     * Risk metrics data class
     */
    public static class RiskMetrics {
        private final BigDecimal totalReturn;
        private final BigDecimal maxDrawdown;
        private final BigDecimal var95;
        private final BigDecimal var99;
        
        public RiskMetrics(BigDecimal totalReturn, BigDecimal maxDrawdown, BigDecimal var95, BigDecimal var99) {
            this.totalReturn = totalReturn;
            this.maxDrawdown = maxDrawdown;
            this.var95 = var95;
            this.var99 = var99;
        }
        
        // Getters
        public BigDecimal getTotalReturn() { return totalReturn; }
        public BigDecimal getMaxDrawdown() { return maxDrawdown; }
        public BigDecimal getVar95() { return var95; }
        public BigDecimal getVar99() { return var99; }
    }
}
