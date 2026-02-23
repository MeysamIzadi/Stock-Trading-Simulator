package common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class UpdateStockDTO implements Serializable {
    private String stockSymbol;
    private String newName;
    private BigDecimal newPrice;
    private int newQuantity;

    public UpdateStockDTO(String stockSymbol, String newName, BigDecimal newPrice, int newQuantity) {
        this.stockSymbol = stockSymbol;
        this.newName = newName;
        this.newPrice = newPrice;
        this.newQuantity = newQuantity;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public BigDecimal getNewPrice() {
        return newPrice;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public String getNewName() {
        return newName;
    }

}
