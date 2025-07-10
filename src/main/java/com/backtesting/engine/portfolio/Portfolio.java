package com.backtesting.engine.portfolio;

import com.backtesting.engine.domain.entity.Trade;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Portfolio class to manage trading positions, cash, and portfolio state during backtesting.
 */
public class Portfolio {
    
    private BigDecimal initialCash;
    private BigDecimal currentCash;
    private Map<String, Position> positions;
    private BigDecimal totalValue;
    private LocalDateTime lastUpdate;
    private final Object lock = new Object();
    
    public Portfolio(BigDecimal initialCash) {
        this.initialCash = initialCash;
        this.currentCash = initialCash;
        this.positions = new ConcurrentHashMap<>();
        this.totalValue = initialCash;
        this.lastUpdate = LocalDateTime.now();
    }
    
    /**
     * Execute a trade and update portfolio
     */
    public void executeTrade(Trade trade) {
        synchronized (lock) {
            String symbol = trade.getSymbol();
            BigDecimal tradeValue = trade.getNetValue();
            
            switch (trade.getType()) {
                case BUY:
                    buyPosition(symbol, trade.getQuantity(), trade.getPrice(), tradeValue);
                    break;
                case SELL:
                    sellPosition(symbol, trade.getQuantity(), trade.getPrice(), tradeValue);
                    break;
                case SHORT:
                    shortPosition(symbol, trade.getQuantity(), trade.getPrice(), tradeValue);
                    break;
                case COVER:
                    coverPosition(symbol, trade.getQuantity(), trade.getPrice(), tradeValue);
                    break;
            }
            
            updateTotalValue();
            lastUpdate = LocalDateTime.now();
        }
    }
    
    private void buyPosition(String symbol, int quantity, BigDecimal price, BigDecimal tradeValue) {
        currentCash = currentCash.subtract(tradeValue);
        
        Position position = positions.get(symbol);
        if (position == null) {
            position = new Position(symbol);
            positions.put(symbol, position);
        }
        
        position.addShares(quantity, price);
    }
    
    private void sellPosition(String symbol, int quantity, BigDecimal price, BigDecimal tradeValue) {
        Position position = positions.get(symbol);
        if (position != null && position.getShares() >= quantity) {
            currentCash = currentCash.add(tradeValue);
            position.removeShares(quantity, price);
            
            if (position.getShares() == 0) {
                positions.remove(symbol);
            }
        }
    }
    
    private void shortPosition(String symbol, int quantity, BigDecimal price, BigDecimal tradeValue) {
        currentCash = currentCash.add(tradeValue);
        
        Position position = positions.get(symbol);
        if (position == null) {
            position = new Position(symbol);
            positions.put(symbol, position);
        }
        
        position.addShortShares(quantity, price);
    }
    
    private void coverPosition(String symbol, int quantity, BigDecimal price, BigDecimal tradeValue) {
        Position position = positions.get(symbol);
        if (position != null && position.getShortShares() >= quantity) {
            currentCash = currentCash.subtract(tradeValue);
            position.removeShortShares(quantity, price);
            
            if (position.getShares() == 0 && position.getShortShares() == 0) {
                positions.remove(symbol);
            }
        }
    }
    
    private void updateTotalValue() {
        BigDecimal positionsValue = positions.values().stream()
                .map(Position::getMarketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        this.totalValue = currentCash.add(positionsValue);
    }
    
    /**
     * Update position market values based on current prices
     */
    public void updateMarketValues(Map<String, BigDecimal> currentPrices) {
        synchronized (lock) {
            positions.values().forEach(position -> {
                BigDecimal currentPrice = currentPrices.get(position.getSymbol());
                if (currentPrice != null) {
                    position.updateMarketPrice(currentPrice);
                }
            });
            updateTotalValue();
            lastUpdate = LocalDateTime.now();
        }
    }
    
    /**
     * Get current portfolio value
     */
    public BigDecimal getTotalValue() {
        return totalValue;
    }
    
    /**
     * Get current cash balance
     */
    public BigDecimal getCurrentCash() {
        return currentCash;
    }
    
    /**
     * Get initial cash amount
     */
    public BigDecimal getInitialCash() {
        return initialCash;
    }
    
    /**
     * Get total return (percentage)
     */
    public BigDecimal getTotalReturn() {
        if (initialCash.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return totalValue.subtract(initialCash)
                .divide(initialCash, 6, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
    
    /**
     * Get all positions
     */
    public Map<String, Position> getPositions() {
        return new HashMap<>(positions);
    }
    
    /**
     * Get position for a specific symbol
     */
    public Position getPosition(String symbol) {
        return positions.get(symbol);
    }
    
    /**
     * Get last update time
     */
    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }
    
    /**
     * Reset portfolio to initial state
     */
    public void reset() {
        synchronized (lock) {
            this.currentCash = initialCash;
            this.positions.clear();
            this.totalValue = initialCash;
            this.lastUpdate = LocalDateTime.now();
        }
    }
    
    /**
     * Position class to track individual stock positions
     */
    public static class Position {
        private final String symbol;
        private int shares;
        private int shortShares;
        private BigDecimal averagePrice;
        private BigDecimal shortAveragePrice;
        private BigDecimal marketPrice;
        
        public Position(String symbol) {
            this.symbol = symbol;
            this.shares = 0;
            this.shortShares = 0;
            this.averagePrice = BigDecimal.ZERO;
            this.shortAveragePrice = BigDecimal.ZERO;
            this.marketPrice = BigDecimal.ZERO;
        }
        
        public void addShares(int quantity, BigDecimal price) {
            if (shares == 0) {
                averagePrice = price;
            } else {
                BigDecimal totalCost = averagePrice.multiply(BigDecimal.valueOf(shares))
                        .add(price.multiply(BigDecimal.valueOf(quantity)));
                shares += quantity;
                averagePrice = totalCost.divide(BigDecimal.valueOf(shares), 6, BigDecimal.ROUND_HALF_UP);
            }
            shares += quantity;
        }
        
        public void removeShares(int quantity, BigDecimal price) {
            if (shares >= quantity) {
                shares -= quantity;
            }
        }
        
        public void addShortShares(int quantity, BigDecimal price) {
            if (shortShares == 0) {
                shortAveragePrice = price;
            } else {
                BigDecimal totalCost = shortAveragePrice.multiply(BigDecimal.valueOf(shortShares))
                        .add(price.multiply(BigDecimal.valueOf(quantity)));
                shortShares += quantity;
                shortAveragePrice = totalCost.divide(BigDecimal.valueOf(shortShares), 6, BigDecimal.ROUND_HALF_UP);
            }
            shortShares += quantity;
        }
        
        public void removeShortShares(int quantity, BigDecimal price) {
            if (shortShares >= quantity) {
                shortShares -= quantity;
            }
        }
        
        public void updateMarketPrice(BigDecimal price) {
            this.marketPrice = price;
        }
        
        public BigDecimal getMarketValue() {
            BigDecimal longValue = BigDecimal.valueOf(shares).multiply(marketPrice);
            BigDecimal shortValue = BigDecimal.valueOf(shortShares).multiply(marketPrice);
            return longValue.subtract(shortValue);
        }
        
        // Getters
        public String getSymbol() { return symbol; }
        public int getShares() { return shares; }
        public int getShortShares() { return shortShares; }
        public BigDecimal getAveragePrice() { return averagePrice; }
        public BigDecimal getShortAveragePrice() { return shortAveragePrice; }
        public BigDecimal getMarketPrice() { return marketPrice; }
    }
}
