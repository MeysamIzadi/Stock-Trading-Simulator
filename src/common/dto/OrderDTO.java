package common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class OrderDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String type; // BUY or SELL
    private String stockSymbol;
    private int quantity;
    private BigDecimal price;
    private String timestamp;

    public OrderDTO(int id, String type, String stockSymbol, int quantity, BigDecimal price, String timestamp) {
        this.id = id;
        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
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

    public String getTimestamp() {
        return timestamp;
    }
}