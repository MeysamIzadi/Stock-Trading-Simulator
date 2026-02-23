package common.dto;

import java.io.Serializable;

public class AdminTransactionDTO implements Serializable {
    private String userId;
    private String type;
    private String stockSymbol;
    private int quantity;
    private double price;
    private String timestamp;

    public AdminTransactionDTO(String userId, String type, String stockSymbol, int quantity, double price,
            String timestamp) {
        this.userId = userId;
        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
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