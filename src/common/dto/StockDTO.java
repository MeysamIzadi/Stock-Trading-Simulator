package common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class StockDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String symbol;
    private String name;
    private BigDecimal price;
    private int quantity;

    public StockDTO(String symbol, String name, BigDecimal price, int quantity) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    // Getters
    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}