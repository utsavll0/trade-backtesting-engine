package com.backtesting.engine.strategy;

import com.backtesting.engine.domain.entity.MarketData;
import com.backtesting.engine.domain.entity.Trade;
import com.backtesting.engine.portfolio.Portfolio;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Core interface for all trading strategies in the backtesting engine.
 * Implementations must provide logic for generating trading signals and managing positions.
 */
public interface TradingStrategy {
    
    /**
     * Initialize the strategy with parameters and portfolio
     * @param parameters Strategy-specific parameters
     * @param portfolio The portfolio to trade with
     */
    void initialize(Map<String, Object> parameters, Portfolio portfolio);
    
    /**
     * Process new market data and generate trading signals
     * @param marketData New market data point
     * @param historicalData Historical market data for analysis
     * @return List of trading signals/decisions
     */
    List<TradeSignal> processMarketData(MarketData marketData, List<MarketData> historicalData);
    
    /**
     * Calculate position sizes based on current portfolio and market conditions
     * @param signal The trading signal
     * @param currentPrice Current market price
     * @param portfolio Current portfolio state
     * @return Calculated position size
     */
    int calculatePositionSize(TradeSignal signal, double currentPrice, Portfolio portfolio);
    
    /**
     * Get strategy name
     * @return Strategy name
     */
    String getStrategyName();
    
    /**
     * Get strategy description
     * @return Strategy description
     */
    String getStrategyDescription();
    
    /**
     * Get strategy type
     * @return Strategy type
     */
    StrategyType getStrategyType();
    
    /**
     * Check if strategy is ready to trade
     * @return true if ready, false otherwise
     */
    boolean isReady();
    
    /**
     * Reset strategy state (useful for backtesting)
     */
    void reset();
    
    /**
     * Get current strategy parameters
     * @return Map of current parameters
     */
    Map<String, Object> getParameters();
    
    /**
     * Update strategy parameters
     * @param parameters New parameters
     */
    void updateParameters(Map<String, Object> parameters);
    
    /**
     * Trading signal data class
     */
    class TradeSignal {
        private final String symbol;
        private final SignalType type;
        private final double price;
        private final LocalDateTime timestamp;
        private final double confidence;
        private final String reason;
        
        public TradeSignal(String symbol, SignalType type, double price, 
                          LocalDateTime timestamp, double confidence, String reason) {
            this.symbol = symbol;
            this.type = type;
            this.price = price;
            this.timestamp = timestamp;
            this.confidence = confidence;
            this.reason = reason;
        }
        
        // Getters
        public String getSymbol() { return symbol; }
        public SignalType getType() { return type; }
        public double getPrice() { return price; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public double getConfidence() { return confidence; }
        public String getReason() { return reason; }
        
        public enum SignalType {
            BUY, SELL, HOLD, SHORT, COVER
        }
    }
    
    enum StrategyType {
        MEAN_REVERSION, TREND_FOLLOWING, MOMENTUM, ARBITRAGE, 
        STATISTICAL_ARBITRAGE, MACHINE_LEARNING, CUSTOM
    }
}
