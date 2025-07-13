package com.backtesting.engine.service;

import com.backtesting.engine.domain.entity.MarketData;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * Service for managing market data operations
 */
@Service
public class MarketDataService {
    
    /**
     * Get historical market data for specified symbols and time period
     */
    @Cacheable(value = "marketData", key = "#symbols.toString() + '_' + #startDate + '_' + #endDate + '_' + #timeframe")
    public List<MarketData> getHistoricalData(List<String> symbols, LocalDateTime startDate, 
                                            LocalDateTime endDate, MarketData.Timeframe timeframe) {
        // TODO: Implement actual data retrieval from database or external sources
        // For now, return mock data
        
        List<MarketData> data = new ArrayList<>();
        
        for (String symbol : symbols) {
            LocalDateTime currentDate = startDate;
            double basePrice = 100.0; // Starting price
            
            while (!currentDate.isAfter(endDate)) {
                // Generate mock OHLC data
                double open = basePrice + (Math.random() - 0.5) * 2;
                double high = Math.max(open, basePrice + (Math.random() - 0.5) * 3);
                double low = Math.min(open, basePrice + (Math.random() - 0.5) * 3);
                double close = basePrice + (Math.random() - 0.5) * 2;
                long volume = (long) (1000000 + Math.random() * 5000000);
                
                MarketData marketData = new MarketData(
                    symbol, currentDate, 
                    java.math.BigDecimal.valueOf(open),
                    java.math.BigDecimal.valueOf(high),
                    java.math.BigDecimal.valueOf(low),
                    java.math.BigDecimal.valueOf(close),
                    volume, timeframe
                );
                
                data.add(marketData);
                
                // Move to next period
                switch (timeframe) {
                    case DAILY:
                        currentDate = currentDate.plusDays(1);
                        break;
                    case WEEKLY:
                        currentDate = currentDate.plusWeeks(1);
                        break;
                    case MONTHLY:
                        currentDate = currentDate.plusMonths(1);
                        break;
                    default:
                        currentDate = currentDate.plusDays(1);
                }
                
                // Update base price with some trend
                basePrice = close + (Math.random() - 0.5) * 0.5;
            }
        }
        
        return data;
    }
    
    /**
     * Get latest market data for specified symbols
     */
    @Cacheable(value = "latestMarketData", key = "#symbols.toString()")
    public Map<String, MarketData> getLatestMarketData(List<String> symbols) {
        Map<String, MarketData> latestData = new HashMap<>();
        
        for (String symbol : symbols) {
            // TODO: Implement actual latest data retrieval
            // For now, return mock data
            double price = 100.0 + (Math.random() - 0.5) * 10;
            
            MarketData marketData = new MarketData(
                symbol, LocalDateTime.now(),
                java.math.BigDecimal.valueOf(price),
                java.math.BigDecimal.valueOf(price + 1),
                java.math.BigDecimal.valueOf(price - 1),
                java.math.BigDecimal.valueOf(price),
                1000000L, MarketData.Timeframe.DAILY
            );
            
            latestData.put(symbol, marketData);
        }
        
        return latestData;
    }
    
    /**
     * Save market data to database
     */
    public void saveMarketData(List<MarketData> marketDataList) {
        // TODO: Implement database persistence
        // marketDataRepository.saveAll(marketDataList);
    }
    
    /**
     * Clear market data cache
     */
    @CacheEvict(value = "marketData", allEntries = true)
    public void clearMarketDataCache() {
        // Cache will be cleared automatically
    }
    
    /**
     * Get available symbols
     */
    public List<String> getAvailableSymbols() {
        // TODO: Implement actual symbol retrieval
        return List.of("AAPL", "GOOGL", "MSFT", "AMZN", "TSLA", "SPY", "QQQ");
    }
}
