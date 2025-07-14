package com.backtesting.engine.service;

import com.backtesting.engine.domain.entity.Strategy;
import com.backtesting.engine.strategy.TradingStrategy;
import com.backtesting.engine.strategy.impl.SimpleMovingAverageStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Service for managing trading strategies
 */
@Service
public class StrategyService {
    
    @Autowired
    private SimpleMovingAverageStrategy simpleMovingAverageStrategy;
    
    private final Map<Long, TradingStrategy> strategyCache = new HashMap<>();
    private final Map<Long, Strategy> strategyEntities = new HashMap<>();
    
    public StrategyService() {
        // Initialize with some default strategies
        initializeDefaultStrategies();
    }
    
    /**
     * Get strategy by ID
     */
    public TradingStrategy getStrategy(Long strategyId) {
        return strategyCache.computeIfAbsent(strategyId, this::loadStrategy);
    }
    
    /**
     * Get strategy entity by ID
     */
    public Strategy getStrategyEntity(Long strategyId) {
        return strategyEntities.computeIfAbsent(strategyId, this::loadStrategyEntity);
    }
    
    /**
     * Get all available strategies
     */
    public List<Strategy> getAllStrategies() {
        return new ArrayList<>(strategyEntities.values());
    }
    
    /**
     * Create a new strategy
     */
    public Strategy createStrategy(Strategy strategy) {
        // TODO: Implement database persistence
        // strategy = strategyRepository.save(strategy);
        strategyEntities.put(strategy.getId(), strategy);
        return strategy;
    }
    
    /**
     * Update strategy parameters
     */
    public void updateStrategyParameters(Long strategyId, Map<String, Object> parameters) {
        TradingStrategy strategy = getStrategy(strategyId);
        if (strategy != null) {
            strategy.updateParameters(parameters);
        }
    }
    
    /**
     * Load strategy implementation
     */
    private TradingStrategy loadStrategy(Long strategyId) {
        // TODO: Implement actual strategy loading from database
        // For now, return default strategies based on ID
        
        switch (strategyId.intValue()) {
            case 1:
                return simpleMovingAverageStrategy;
            default:
                return simpleMovingAverageStrategy;
        }
    }
    
    /**
     * Load strategy entity
     */
    private Strategy loadStrategyEntity(Long strategyId) {
        // TODO: Implement actual entity loading from database
        // For now, return mock entities
        
        switch (strategyId.intValue()) {
            case 1:
                return new Strategy(
                    "Simple Moving Average Crossover",
                    "Basic trend-following strategy using moving average crossovers",
                    Strategy.StrategyType.TREND_FOLLOWING,
                    "SimpleMovingAverageStrategy"
                );
            default:
                return new Strategy(
                    "Default Strategy",
                    "Default trading strategy",
                    Strategy.StrategyType.CUSTOM,
                    "DefaultStrategy"
                );
        }
    }
    
    /**
     * Initialize default strategies
     */
    private void initializeDefaultStrategies() {
        Strategy smaStrategy = new Strategy(
            "Simple Moving Average Crossover",
            "Basic trend-following strategy using moving average crossovers",
            Strategy.StrategyType.TREND_FOLLOWING,
            "SimpleMovingAverageStrategy"
        );
        smaStrategy.setId(1L);
        
        strategyEntities.put(1L, smaStrategy);
        strategyCache.put(1L, simpleMovingAverageStrategy);
    }
}
