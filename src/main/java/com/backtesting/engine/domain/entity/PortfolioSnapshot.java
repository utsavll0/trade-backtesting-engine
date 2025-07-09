package com.backtesting.engine.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "portfolio_snapshots", indexes = {
    @Index(name = "idx_backtest_date", columnList = "backtest_id, snapshot_date"),
    @Index(name = "idx_snapshot_date", columnList = "snapshot_date")
})
public class PortfolioSnapshot {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "backtest_id", nullable = false)
    private Backtest backtest;
    
    @Column(nullable = false)
    private LocalDateTime snapshotDate;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal totalValue;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal cash;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal investedValue;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal totalReturn;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal dailyReturn;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal cumulativeReturn;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal maxDrawdown;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal volatility;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal sharpeRatio;
    
    @Column(columnDefinition = "TEXT")
    private String positions; // JSON representation of current positions
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    // Default constructor
    public PortfolioSnapshot() {}
    
    // Constructor with required fields
    public PortfolioSnapshot(Backtest backtest, LocalDateTime snapshotDate, BigDecimal totalValue,
                           BigDecimal cash, BigDecimal investedValue, BigDecimal totalReturn,
                           BigDecimal dailyReturn, BigDecimal cumulativeReturn, BigDecimal maxDrawdown,
                           BigDecimal volatility, BigDecimal sharpeRatio) {
        this.backtest = backtest;
        this.snapshotDate = snapshotDate;
        this.totalValue = totalValue;
        this.cash = cash;
        this.investedValue = investedValue;
        this.totalReturn = totalReturn;
        this.dailyReturn = dailyReturn;
        this.cumulativeReturn = cumulativeReturn;
        this.maxDrawdown = maxDrawdown;
        this.volatility = volatility;
        this.sharpeRatio = sharpeRatio;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Backtest getBacktest() { return backtest; }
    public void setBacktest(Backtest backtest) { this.backtest = backtest; }
    
    public LocalDateTime getSnapshotDate() { return snapshotDate; }
    public void setSnapshotDate(LocalDateTime snapshotDate) { this.snapshotDate = snapshotDate; }
    
    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }
    
    public BigDecimal getCash() { return cash; }
    public void setCash(BigDecimal cash) { this.cash = cash; }
    
    public BigDecimal getInvestedValue() { return investedValue; }
    public void setInvestedValue(BigDecimal investedValue) { this.investedValue = investedValue; }
    
    public BigDecimal getTotalReturn() { return totalReturn; }
    public void setTotalReturn(BigDecimal totalReturn) { this.totalReturn = totalReturn; }
    
    public BigDecimal getDailyReturn() { return dailyReturn; }
    public void setDailyReturn(BigDecimal dailyReturn) { this.dailyReturn = dailyReturn; }
    
    public BigDecimal getCumulativeReturn() { return cumulativeReturn; }
    public void setCumulativeReturn(BigDecimal cumulativeReturn) { this.cumulativeReturn = cumulativeReturn; }
    
    public BigDecimal getMaxDrawdown() { return maxDrawdown; }
    public void setMaxDrawdown(BigDecimal maxDrawdown) { this.maxDrawdown = maxDrawdown; }
    
    public BigDecimal getVolatility() { return volatility; }
    public void setVolatility(BigDecimal volatility) { this.volatility = volatility; }
    
    public BigDecimal getSharpeRatio() { return sharpeRatio; }
    public void setSharpeRatio(BigDecimal sharpeRatio) { this.sharpeRatio = sharpeRatio; }
    
    public String getPositions() { return positions; }
    public void setPositions(String positions) { this.positions = positions; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
