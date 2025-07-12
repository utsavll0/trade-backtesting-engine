package com.backtesting.engine.strategy.impl;

import com.backtesting.engine.domain.entity.MarketData;
import com.backtesting.engine.portfolio.Portfolio;
import com.backtesting.engine.strategy.TradingStrategy;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Simple Moving Average Crossover Strategy
 * Generates buy/sell signals based on short and long-term moving average crossovers
 */
@Component
public class SimpleMovingAverageStrategy implements TradingStrategy {
    
    private Map<String, List<Double>> priceHistory;
    private Map<String, Integer> shortPeriod;
    private Map<String, Integer> longPeriod;
    private Portfolio portfolio;
    private boolean isInitialized;
    
    public SimpleMovingAverageStrategy() {
        this.priceHistory = new HashMap<>();
        this.shortPeriod = new HashMap<>();
        this.longPeriod = new HashMap<>();
        this.isInitialized = false;
    }
    
    @Override
    public void initialize(Map<String, Object> parameters, Portfolio portfolio) {
        this.portfolio = portfolio;
        
        // Set default parameters if not provided
        this.shortPeriod = (Map<String, Integer>) parameters.getOrDefault("shortPeriod", 
            Map.of("default", 20));
        this.longPeriod = (Map<String, Integer>) parameters.getOrDefault("longPeriod", 
            Map.of("default", 50));
        
        this.isInitialized = true;
    }
    
    @Override
    public List<TradeSignal> processMarketData(MarketData marketData, List<MarketData> historicalData) {
        if (!isInitialized) {
            return Collections.emptyList();
        }
        
        String symbol = marketData.getSymbol();
        double currentPrice = marketData.getClose().doubleValue();
        
        // Update price history
        priceHistory.computeIfAbsent(symbol, k -> new ArrayList<>()).add(currentPrice);
        
        // Get periods for this symbol
        int shortPeriodValue = shortPeriod.getOrDefault(symbol, shortPeriod.get("default"));
        int longPeriodValue = longPeriod.getOrDefault(symbol, longPeriod.get("default"));
        
        List<TradeSignal> signals = new ArrayList<>();
        
        if (priceHistory.get(symbol).size() >= longPeriodValue) {
            double shortMA = calculateSMA(symbol, shortPeriodValue);
            double longMA = calculateSMA(symbol, longPeriodValue);
            
            // Generate signals based on MA crossover
            if (shortMA > longMA && shortMA > 0 && longMA > 0) {
                // Golden cross - buy signal
                signals.add(new TradeSignal(symbol, TradeSignal.SignalType.BUY, currentPrice, 
                    marketData.getDate(), 0.8, "Golden cross: Short MA above Long MA"));
            } else if (shortMA < longMA && shortMA > 0 && longMA > 0) {
                // Death cross - sell signal
                signals.add(new TradeSignal(symbol, TradeSignal.SignalType.SELL, currentPrice, 
                    marketData.getDate(), 0.8, "Death cross: Short MA below Long MA"));
            }
        }
        
        return signals;
    }
    
    @Override
    public int calculatePositionSize(TradeSignal signal, double currentPrice, Portfolio portfolio) {
        // Simple position sizing: invest 10% of portfolio in each position
        BigDecimal portfolioValue = portfolio.getTotalValue();
        BigDecimal positionValue = portfolioValue.multiply(BigDecimal.valueOf(0.1));
        BigDecimal shares = positionValue.divide(BigDecimal.valueOf(currentPrice), 0, BigDecimal.ROUND_DOWN);
        
        return shares.intValue();
    }
    
    @Override
    public String getStrategyName() {
        return "Simple Moving Average Crossover";
    }
    
    @Override
    public String getStrategyDescription() {
        return "Generates buy/sell signals based on short and long-term moving average crossovers";
    }
    
    @Override
    public StrategyType getStrategyType() {
        return StrategyType.TREND_FOLLOWING;
    }
    
    @Override
    public boolean isReady() {
        return isInitialized;
    }
    
    @Override
    public void reset() {
        priceHistory.clear();
        isInitialized = false;
    }
    
    @Override
    public Map<String, Object> getParameters() {
        Map<String, Object> params = new HashMap<>();
        params.put("shortPeriod", shortPeriod);
        params.put("longPeriod", longPeriod);
        return params;
    }
    
    @Override
    public void updateParameters(Map<String, Object> parameters) {
        if (parameters.containsKey("shortPeriod")) {
            this.shortPeriod = (Map<String, Integer>) parameters.get("shortPeriod");
        }
        if (parameters.containsKey("longPeriod")) {
            this.longPeriod = (Map<String, Integer>) parameters.get("longPeriod");
        }
    }
    
    /**
     * Calculate Simple Moving Average for a symbol
     */
    private double calculateSMA(String symbol, int period) {
        List<Double> prices = priceHistory.get(symbol);
        if (prices.size() < period) {
            return 0.0;
        }
        
        DescriptiveStatistics stats = new DescriptiveStatistics();
        for (int i = prices.size() - period; i < prices.size(); i++) {
            stats.addValue(prices.get(i));
        }
        
        return stats.getMean();
    }
}
