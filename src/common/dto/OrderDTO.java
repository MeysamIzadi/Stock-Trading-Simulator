package common.dto;

import java.io.Serializable;

public class OrderDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String type; // BUY or SELL
    private String stockSymbol;
    private int quantity;
    private double price;
    private String timestamp;

    public OrderDTO(int id, String type, String stockSymbol, int quantity, double price, String timestamp) {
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

    public double getPrice() {
        return price;
    }

    public String getTimestamp() {
        return timestamp;
    }
}