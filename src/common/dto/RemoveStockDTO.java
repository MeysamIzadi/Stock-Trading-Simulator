package common.dto;

import java.io.Serializable;

public class RemoveStockDTO implements Serializable {
    private String stockSymbol;

    public RemoveStockDTO(String stockSymbol) {
        this.stockSymbol = stockSymbol;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }
}
