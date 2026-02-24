package common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class PortfolioDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String stockSymbol;
    private String stockName;
    private int quantity;
    private BigDecimal currentPrice;

    public PortfolioDTO(String stockSymbol, String stockName, int quantity, BigDecimal currentPrice) {
        this.stockSymbol = stockSymbol;
        this.stockName = stockName;
        this.quantity = quantity;
        this.currentPrice = currentPrice;
    }

    // Getters
    public String getStockSymbol() {
        return stockSymbol;
    }

    public String getStockName() {
        return stockName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    // محاسبه ارزش کل این سهم در پورتفوی
    public BigDecimal getTotalValue() {
        return currentPrice.multiply(BigDecimal.valueOf(quantity));
    }
}