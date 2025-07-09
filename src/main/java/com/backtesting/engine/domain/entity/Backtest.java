package com.backtesting.engine.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "backtests")
public class Backtest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "strategy_id", nullable = false)
    private Strategy strategy;
    
    @Column(nullable = false)
    private LocalDateTime startDate;
    
    @Column(nullable = false)
    private LocalDateTime endDate;
    
    @Column(nullable = false)
    private BigDecimal initialCapital;
    
    @Column(nullable = false)
    private BigDecimal finalCapital;
    
    @Column(nullable = false)
    private BigDecimal totalReturn;
    
    @Column(nullable = false)
    private BigDecimal annualizedReturn;
    
    @Column(nullable = false)
    private BigDecimal sharpeRatio;
    
    @Column(nullable = false)
    private BigDecimal maxDrawdown;
    
    @Column(nullable = false)
    private Integer totalTrades;
    
    @Column(nullable = false)
    private Integer winningTrades;
    
    @Column(nullable = false)
    private BigDecimal winRate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BacktestStatus status;
    
    @Column(columnDefinition = "TEXT")
    private String parameters;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "backtest", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Trade> trades;
    
    @OneToMany(mappedBy = "backtest", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PortfolioSnapshot> portfolioSnapshots;
    
    public enum BacktestStatus {
        PENDING, RUNNING, COMPLETED, FAILED, CANCELLED
    }
    
    // Default constructor
    public Backtest() {}
    
    // Constructor with required fields
    public Backtest(String name, Strategy strategy, LocalDateTime startDate, LocalDateTime endDate, 
                   BigDecimal initialCapital) {
        this.name = name;
        this.strategy = strategy;
        this.startDate = startDate;
        this.endDate = endDate;
        this.initialCapital = initialCapital;
        this.status = BacktestStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Strategy getStrategy() { return strategy; }
    public void setStrategy(Strategy strategy) { this.strategy = strategy; }
    
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    
    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    
    public BigDecimal getInitialCapital() { return initialCapital; }
    public void setInitialCapital(BigDecimal initialCapital) { this.initialCapital = initialCapital; }
    
    public BigDecimal getFinalCapital() { return finalCapital; }
    public void setFinalCapital(BigDecimal finalCapital) { this.finalCapital = finalCapital; }
    
    public BigDecimal getTotalReturn() { return totalReturn; }
    public void setTotalReturn(BigDecimal totalReturn) { this.totalReturn = totalReturn; }
    
    public BigDecimal getAnnualizedReturn() { return annualizedReturn; }
    public void setAnnualizedReturn(BigDecimal annualizedReturn) { this.annualizedReturn = annualizedReturn; }
    
    public BigDecimal getSharpeRatio() { return sharpeRatio; }
    public void setSharpeRatio(BigDecimal sharpeRatio) { this.sharpeRatio = sharpeRatio; }
    
    public BigDecimal getMaxDrawdown() { return maxDrawdown; }
    public void setMaxDrawdown(BigDecimal maxDrawdown) { this.maxDrawdown = maxDrawdown; }
    
    public Integer getTotalTrades() { return totalTrades; }
    public void setTotalTrades(Integer totalTrades) { this.totalTrades = totalTrades; }
    
    public Integer getWinningTrades() { return winningTrades; }
    public void setWinningTrades(Integer winningTrades) { this.winningTrades = winningTrades; }
    
    public BigDecimal getWinRate() { return winRate; }
    public void setWinRate(BigDecimal winRate) { this.winRate = winRate; }
    
    public BacktestStatus getStatus() { return status; }
    public void setStatus(BacktestStatus status) { this.status = status; }
    
    public String getParameters() { return parameters; }
    public void setParameters(String parameters) { this.parameters = parameters; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public List<Trade> getTrades() { return trades; }
    public void setTrades(List<Trade> trades) { this.trades = trades; }
    
    public List<PortfolioSnapshot> getPortfolioSnapshots() { return portfolioSnapshots; }
    public void setPortfolioSnapshots(List<PortfolioSnapshot> portfolioSnapshots) { this.portfolioSnapshots = portfolioSnapshots; }
}
