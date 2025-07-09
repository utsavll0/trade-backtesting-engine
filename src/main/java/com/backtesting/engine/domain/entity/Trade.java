package com.backtesting.engine.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trades", indexes = {
    @Index(name = "idx_backtest_date", columnList = "backtest_id, execution_date"),
    @Index(name = "idx_symbol_date", columnList = "symbol, execution_date")
})
public class Trade {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "backtest_id", nullable = false)
    private Backtest backtest;
    
    @Column(nullable = false)
    private String symbol;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TradeType type;
    
    @Column(nullable = false)
    private LocalDateTime executionDate;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal price;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal totalValue;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal transactionCosts;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal slippage;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal netValue;
    
    @Column(columnDefinition = "TEXT")
    private String reason;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    public enum TradeType {
        BUY, SELL, SHORT, COVER
    }
    
    // Default constructor
    public Trade() {}
    
    // Constructor with required fields
    public Trade(Backtest backtest, String symbol, TradeType type, LocalDateTime executionDate,
                BigDecimal price, Integer quantity, BigDecimal transactionCosts, BigDecimal slippage) {
        this.backtest = backtest;
        this.symbol = symbol;
        this.type = type;
        this.executionDate = executionDate;
        this.price = price;
        this.quantity = quantity;
        this.transactionCosts = transactionCosts;
        this.slippage = slippage;
        this.totalValue = price.multiply(BigDecimal.valueOf(quantity));
        this.netValue = this.totalValue.add(transactionCosts).add(slippage);
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Backtest getBacktest() { return backtest; }
    public void setBacktest(Backtest backtest) { this.backtest = backtest; }
    
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    
    public TradeType getType() { return type; }
    public void setType(TradeType type) { this.type = type; }
    
    public LocalDateTime getExecutionDate() { return executionDate; }
    public void setExecutionDate(LocalDateTime executionDate) { this.executionDate = executionDate; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }
    
    public BigDecimal getTransactionCosts() { return transactionCosts; }
    public void setTransactionCosts(BigDecimal transactionCosts) { this.transactionCosts = transactionCosts; }
    
    public BigDecimal getSlippage() { return slippage; }
    public void setSlippage(BigDecimal slippage) { this.slippage = slippage; }
    
    public BigDecimal getNetValue() { return netValue; }
    public void setNetValue(BigDecimal netValue) { this.netValue = netValue; }
    
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
