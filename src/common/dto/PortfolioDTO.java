package common.dto;

import java.io.Serializable;

public class PortfolioDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String stockSymbol;
    private String stockName;
    private int quantity;
    private double currentPrice;

    public PortfolioDTO(String stockSymbol, String stockName, int quantity, double currentPrice) {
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

    public double getCurrentPrice() {
        return currentPrice;
    }

    // محاسبه ارزش کل این سهم در پورتفوی
    public double getTotalValue() {
        return quantity * currentPrice;
    }
}