package common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class BuySellDTO implements Serializable {
    private String stockSymbol;
    private int quantity;
    private BigDecimal price;

    public BuySellDTO(String stockSymbol, int quantity, BigDecimal price) {
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
