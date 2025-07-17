package com.backtesting.engine.service;

import com.backtesting.engine.domain.entity.*;
import com.backtesting.engine.portfolio.Portfolio;
import com.backtesting.engine.strategy.TradingStrategy;
import com.backtesting.engine.strategy.TradingStrategy.TradeSignal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Core service for executing backtesting simulations
 */
@Service
public class BacktestingService {
    
    @Autowired
    private MarketDataService marketDataService;
    
    @Autowired
    private StrategyService strategyService;
    
    @Autowired
    private RiskManagementService riskManagementService;
    
    @Autowired
    private PerformanceMetricsService performanceMetricsService;
    
    private final ExecutorService executorService = Executors.newFixedThreadPool(4);
    
    /**
     * Execute a backtest for a given strategy and time period
     */
    @Transactional
    public Backtest executeBacktest(BacktestRequest request) {
        // Create backtest record
        Backtest backtest = createBacktestRecord(request);
        
        try {
            // Initialize strategy and portfolio
            TradingStrategy strategy = strategyService.getStrategy(request.getStrategyId());
            Portfolio portfolio = new Portfolio(request.getInitialCapital());
            
            // Initialize strategy with parameters
            strategy.initialize(request.getStrategyParameters(), portfolio);
            
            // Get historical data
            List<MarketData> historicalData = marketDataService.getHistoricalData(
                request.getSymbols(), request.getStartDate(), request.getEndDate(), 
                request.getTimeframe()
            );
            
            // Execute backtest
            BacktestResult result = executeBacktestSimulation(strategy, portfolio, historicalData, backtest);
            
            // Update backtest with results
            updateBacktestWithResults(backtest, result);
            
            return backtest;
            
        } catch (Exception e) {
            backtest.setStatus(Backtest.BacktestStatus.FAILED);
            // Log error details
            throw new RuntimeException("Backtest execution failed", e);
        }
    }
    
    /**
     * Execute backtest simulation
     */
    private BacktestResult executeBacktestSimulation(TradingStrategy strategy, Portfolio portfolio,
                                                   List<MarketData> historicalData, Backtest backtest) {
        
        List<Trade> trades = new ArrayList<>();
        List<PortfolioSnapshot> snapshots = new ArrayList<>();
        
        // Sort data by date
        historicalData.sort(Comparator.comparing(MarketData::getDate));
        
        // Initialize portfolio snapshot
        PortfolioSnapshot initialSnapshot = createPortfolioSnapshot(portfolio, historicalData.get(0).getDate(), backtest);
        snapshots.add(initialSnapshot);
        
        // Process each data point
        for (int i = 0; i < historicalData.size(); i++) {
            MarketData currentData = historicalData.get(i);
            
            // Get historical data for strategy analysis
            List<MarketData> strategyData = historicalData.subList(0, i + 1);
            
            // Generate trading signals
            List<TradeSignal> signals = strategy.processMarketData(currentData, strategyData);
            
            // Execute trades based on signals
            for (TradeSignal signal : signals) {
                if (shouldExecuteTrade(signal, portfolio, currentData)) {
                    Trade trade = executeTrade(signal, portfolio, currentData, backtest);
                    if (trade != null) {
                        trades.add(trade);
                    }
                }
            }
            
            // Update portfolio with current market prices
            Map<String, BigDecimal> currentPrices = new HashMap<>();
            currentPrices.put(currentData.getSymbol(), currentData.getClose());
            portfolio.updateMarketValues(currentPrices);
            
            // Create portfolio snapshot (daily)
            if (i % 1 == 0 || i == historicalData.size() - 1) {
                PortfolioSnapshot snapshot = createPortfolioSnapshot(portfolio, currentData.getDate(), backtest);
                snapshots.add(snapshot);
            }
        }
        
        // Calculate final performance metrics
        PerformanceMetrics metrics = performanceMetricsService.calculateMetrics(portfolio, trades, snapshots);
        
        return new BacktestResult(trades, snapshots, metrics);
    }
    
    /**
     * Create a new backtest record
     */
    private Backtest createBacktestRecord(BacktestRequest request) {
        Backtest backtest = new Backtest(
            request.getName(),
            strategyService.getStrategyEntity(request.getStrategyId()),
            request.getStartDate(),
            request.getEndDate(),
            request.getInitialCapital()
        );
        
        // Save to database
        // backtestRepository.save(backtest);
        
        return backtest;
    }
    
    /**
     * Determine if a trade should be executed
     */
    private boolean shouldExecuteTrade(TradeSignal signal, Portfolio portfolio, MarketData marketData) {
        // Basic risk management checks
        return riskManagementService.validateTrade(signal, portfolio, marketData);
    }
    
    /**
     * Execute a trade based on signal
     */
    private Trade executeTrade(TradeSignal signal, Portfolio portfolio, MarketData marketData, Backtest backtest) {
        try {
            // Calculate position size
            int quantity = signal.getType() == TradeSignal.SignalType.BUY || 
                         signal.getType() == TradeSignal.SignalType.SELL ? 
                         portfolio.getPosition(signal.getSymbol()).getShares() : 0;
            
            if (quantity == 0) {
                quantity = 1; // Default minimum position
            }
            
            // Calculate transaction costs and slippage
            BigDecimal price = marketData.getClose();
            BigDecimal transactionCosts = calculateTransactionCosts(price, quantity);
            BigDecimal slippage = calculateSlippage(price, quantity);
            
            // Create trade entity
            Trade trade = new Trade(
                backtest,
                signal.getSymbol(),
                mapSignalTypeToTradeType(signal.getType()),
                marketData.getDate(),
                price,
                quantity,
                transactionCosts,
                slippage
            );
            
            // Execute trade in portfolio
            portfolio.executeTrade(trade);
            
            return trade;
            
        } catch (Exception e) {
            // Log error and continue
            return null;
        }
    }
    
    /**
     * Create portfolio snapshot
     */
    private PortfolioSnapshot createPortfolioSnapshot(Portfolio portfolio, LocalDateTime date, Backtest backtest) {
        return new PortfolioSnapshot(
            backtest,
            date,
            portfolio.getTotalValue(),
            portfolio.getCurrentCash(),
            portfolio.getTotalValue().subtract(portfolio.getCurrentCash()),
            portfolio.getTotalReturn(),
            BigDecimal.ZERO, // Daily return calculated separately
            portfolio.getTotalReturn(),
            BigDecimal.ZERO, // Max drawdown calculated separately
            BigDecimal.ZERO, // Volatility calculated separately
            BigDecimal.ZERO  // Sharpe ratio calculated separately
        );
    }
    
    /**
     * Update backtest with final results
     */
    private void updateBacktestWithResults(Backtest backtest, BacktestResult result) {
        PerformanceMetrics metrics = result.getMetrics();
        
        backtest.setFinalCapital(result.getFinalPortfolioValue());
        backtest.setTotalReturn(metrics.getTotalReturn());
        backtest.setAnnualizedReturn(metrics.getAnnualizedReturn());
        backtest.setSharpeRatio(metrics.getSharpeRatio());
        backtest.setMaxDrawdown(metrics.getMaxDrawdown());
        backtest.setTotalTrades(result.getTrades().size());
        backtest.setWinningTrades((int) result.getTrades().stream()
            .filter(t -> t.getType() == Trade.TradeType.SELL || t.getType() == Trade.TradeType.COVER)
            .count());
        backtest.setWinRate(metrics.getWinRate());
        backtest.setStatus(Backtest.BacktestStatus.COMPLETED);
        
        // Save results
        // backtestRepository.save(backtest);
    }
    
    /**
     * Calculate transaction costs
     */
    private BigDecimal calculateTransactionCosts(BigDecimal price, int quantity) {
        BigDecimal tradeValue = price.multiply(BigDecimal.valueOf(quantity));
        return tradeValue.multiply(BigDecimal.valueOf(0.001)); // 0.1% transaction cost
    }
    
    /**
     * Calculate slippage
     */
    private BigDecimal calculateSlippage(BigDecimal price, int quantity) {
        BigDecimal tradeValue = price.multiply(BigDecimal.valueOf(quantity));
        return tradeValue.multiply(BigDecimal.valueOf(0.0005)); // 0.05% slippage
    }
    
    /**
     * Map signal type to trade type
     */
    private Trade.TradeType mapSignalTypeToTradeType(TradeSignal.SignalType signalType) {
        switch (signalType) {
            case BUY: return Trade.TradeType.BUY;
            case SELL: return Trade.TradeType.SELL;
            case SHORT: return Trade.TradeType.SHORT;
            case COVER: return Trade.TradeType.COVER;
            default: return Trade.TradeType.BUY;
        }
    }
    
    /**
     * Execute backtest asynchronously
     */
    public CompletableFuture<Backtest> executeBacktestAsync(BacktestRequest request) {
        return CompletableFuture.supplyAsync(() -> executeBacktest(request), executorService);
    }
    
    // Inner classes for request and result
    public static class BacktestRequest {
        private String name;
        private Long strategyId;
        private List<String> symbols;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private BigDecimal initialCapital;
        private MarketData.Timeframe timeframe;
        private Map<String, Object> strategyParameters;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public Long getStrategyId() { return strategyId; }
        public void setStrategyId(Long strategyId) { this.strategyId = strategyId; }
        
        public List<String> getSymbols() { return symbols; }
        public void setSymbols(List<String> symbols) { this.symbols = symbols; }
        
        public LocalDateTime getStartDate() { return startDate; }
        public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
        
        public LocalDateTime getEndDate() { return endDate; }
        public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
        
        public BigDecimal getInitialCapital() { return initialCapital; }
        public void setInitialCapital(BigDecimal initialCapital) { this.initialCapital = initialCapital; }
        
        public MarketData.Timeframe getTimeframe() { return timeframe; }
        public void setTimeframe(MarketData.Timeframe timeframe) { this.timeframe = timeframe; }
        
        public Map<String, Object> getStrategyParameters() { return strategyParameters; }
        public void setStrategyParameters(Map<String, Object> strategyParameters) { this.strategyParameters = strategyParameters; }
    }
    
    public static class BacktestResult {
        private final List<Trade> trades;
        private final List<PortfolioSnapshot> snapshots;
        private final PerformanceMetrics metrics;
        
        public BacktestResult(List<Trade> trades, List<PortfolioSnapshot> snapshots, PerformanceMetrics metrics) {
            this.trades = trades;
            this.snapshots = snapshots;
            this.metrics = metrics;
        }
        
        public List<Trade> getTrades() { return trades; }
        public List<PortfolioSnapshot> getSnapshots() { return snapshots; }
        public PerformanceMetrics getMetrics() { return metrics; }
        public BigDecimal getFinalPortfolioValue() { 
            return snapshots.isEmpty() ? BigDecimal.ZERO : snapshots.get(snapshots.size() - 1).getTotalValue(); 
        }
    }
    
    public static class PerformanceMetrics {
        private final BigDecimal totalReturn;
        private final BigDecimal annualizedReturn;
        private final BigDecimal sharpeRatio;
        private final BigDecimal maxDrawdown;
        private final BigDecimal winRate;
        private final BigDecimal volatility;
        
        public PerformanceMetrics(BigDecimal totalReturn, BigDecimal annualizedReturn, 
                                BigDecimal sharpeRatio, BigDecimal maxDrawdown, 
                                BigDecimal winRate, BigDecimal volatility) {
            this.totalReturn = totalReturn;
            this.annualizedReturn = annualizedReturn;
            this.sharpeRatio = sharpeRatio;
            this.maxDrawdown = maxDrawdown;
            this.winRate = winRate;
            this.volatility = volatility;
        }
        
        // Getters
        public BigDecimal getTotalReturn() { return totalReturn; }
        public BigDecimal getAnnualizedReturn() { return annualizedReturn; }
        public BigDecimal getSharpeRatio() { return sharpeRatio; }
        public BigDecimal getMaxDrawdown() { return maxDrawdown; }
        public BigDecimal getWinRate() { return winRate; }
        public BigDecimal getVolatility() { return volatility; }
    }
}
