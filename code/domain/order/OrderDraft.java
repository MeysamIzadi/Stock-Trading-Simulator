package domain.order;

import java.math.BigDecimal;

public class OrderDraft {

    private BigDecimal price;
    private BigDecimal volume;
    private OrderType type;
    private String stockSymbol;

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setVolume(BigDecimal volume) {
        this.volume = volume;
    }

    public void setType(OrderType type) {
        this.type = type;
    }

    public void setStockSymbol(String stockSymbol) {
        this.stockSymbol = stockSymbol;
    }

    public boolean isComplete() {
        return price != null && volume != null && type != null && stockSymbol != null;
    }
}
