package com.backtesting.engine.controller;

import com.backtesting.engine.domain.entity.Backtest;
import com.backtesting.engine.domain.entity.Strategy;
import com.backtesting.engine.domain.entity.MarketData;
import com.backtesting.engine.service.BacktestingService;
import com.backtesting.engine.service.StrategyService;
import com.backtesting.engine.service.MarketDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * REST Controller for backtesting operations
 */
@RestController
@RequestMapping("/api/v1/backtesting")
@CrossOrigin(origins = "*")
public class BacktestingController {
    
    @Autowired
    private BacktestingService backtestingService;
    
    @Autowired
    private StrategyService strategyService;
    
    @Autowired
    private MarketDataService marketDataService;
    
    /**
     * Execute a backtest
     */
    @PostMapping("/execute")
    public ResponseEntity<Backtest> executeBacktest(@RequestBody BacktestingService.BacktestRequest request) {
        try {
            Backtest backtest = backtestingService.executeBacktest(request);
            return ResponseEntity.ok(backtest);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Execute a backtest asynchronously
     */
    @PostMapping("/execute/async")
    public ResponseEntity<Map<String, Object>> executeBacktestAsync(@RequestBody BacktestingService.BacktestRequest request) {
        try {
            CompletableFuture<Backtest> future = backtestingService.executeBacktestAsync(request);
            
            Map<String, Object> response = Map.of(
                "message", "Backtest started successfully",
                "status", "RUNNING",
                "backtestId", request.getName()
            );
            
            return ResponseEntity.accepted().body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get all available strategies
     */
    @GetMapping("/strategies")
    public ResponseEntity<List<Strategy>> getStrategies() {
        List<Strategy> strategies = strategyService.getAllStrategies();
        return ResponseEntity.ok(strategies);
    }
    
    /**
     * Get strategy by ID
     */
    @GetMapping("/strategies/{id}")
    public ResponseEntity<Strategy> getStrategy(@PathVariable Long id) {
        Strategy strategy = strategyService.getStrategyEntity(id);
        if (strategy != null) {
            return ResponseEntity.ok(strategy);
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Create a new strategy
     */
    @PostMapping("/strategies")
    public ResponseEntity<Strategy> createStrategy(@RequestBody Strategy strategy) {
        Strategy createdStrategy = strategyService.createStrategy(strategy);
        return ResponseEntity.ok(createdStrategy);
    }
    
    /**
     * Update strategy parameters
     */
    @PutMapping("/strategies/{id}/parameters")
    public ResponseEntity<Void> updateStrategyParameters(@PathVariable Long id, 
                                                      @RequestBody Map<String, Object> parameters) {
        strategyService.updateStrategyParameters(id, parameters);
        return ResponseEntity.ok().build();
    }
    
    /**
     * Get available symbols
     */
    @GetMapping("/symbols")
    public ResponseEntity<List<String>> getSymbols() {
        List<String> symbols = marketDataService.getAvailableSymbols();
        return ResponseEntity.ok(symbols);
    }
    
    /**
     * Get historical data for a symbol
     */
    @GetMapping("/data/{symbol}")
    public ResponseEntity<Map<String, Object>> getHistoricalData(
            @PathVariable String symbol,
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate,
            @RequestParam(defaultValue = "DAILY") String timeframe) {
        
        try {
            MarketData.Timeframe tf = MarketData.Timeframe.valueOf(timeframe.toUpperCase());
            List<MarketData> data = marketDataService.getHistoricalData(
                List.of(symbol), startDate, endDate, tf
            );
            
            Map<String, Object> response = Map.of(
                "symbol", symbol,
                "timeframe", timeframe,
                "startDate", startDate,
                "endDate", endDate,
                "dataPoints", data.size(),
                "data", data
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = Map.of(
            "status", "UP",
            "timestamp", LocalDateTime.now(),
            "service", "Trading Backtesting Engine"
        );
        
        return ResponseEntity.ok(health);
    }
    
    /**
     * Get system information
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = Map.of(
            "name", "Trading Backtesting Engine",
            "version", "1.0.0",
            "description", "Algorithmic Trading Backtesting Engine with Spring Boot",
            "features", List.of(
                "Historical data analysis",
                "Strategy backtesting",
                "Risk metrics calculation",
                "Portfolio optimization",
                "Real-time market data",
                "Performance analytics"
            ),
            "techStack", List.of(
                "Java 17",
                "Spring Boot 3.2.0",
                "PostgreSQL",
                "Redis",
                "Apache Kafka"
            )
        );
        
        return ResponseEntity.ok(info);
    }
}
