package common.dto;

import java.io.Serializable;

public class BuySellDTO implements Serializable {
    private String stockSymbol;
    private int quantity;
    private double price;

    public BuySellDTO(String stockSymbol, int quantity, double price) {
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

    public double getPrice() {
        return price;
    }
}
