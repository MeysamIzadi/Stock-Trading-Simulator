package common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class AddStockDTO implements Serializable {
    private String stockName;
    private String stockSymbol;
    private BigDecimal stockPrice;
    private String stockQuantity;
    private int purchaseLimit;

    public AddStockDTO(String stockName, String stockSymbol, BigDecimal stockPrice, String stockQuantity,
            int purchaseLimit) {
        this.stockName = stockName;
        this.stockSymbol = stockSymbol;
        this.stockPrice = stockPrice;
        this.stockQuantity = stockQuantity;
        this.purchaseLimit = purchaseLimit;
    }

    public String getStockName() {
        return stockName;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public BigDecimal getStockPrice() {
        return stockPrice;
    }

    public String getStockQuantity() {
        return stockQuantity;
    }

    public int getPurchaseLimit() {
        return purchaseLimit;
    }
}
