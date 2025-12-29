package domain.order;

import java.math.BigDecimal;

public class OrderDraft {

    private BigDecimal price;
    private BigDecimal volume;
    private OrderType type;
    private String stockSymbol;

    public void setPrice(BigDecimal price) {
        if(price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        this.price = price;
    }

    public void setVolume(BigDecimal volume) {
        if(volume == null || volume.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Volume must be greater than zero");
        }
        this.volume = volume;
    }

    public void setType(OrderType type) {
        if(type == null) {
            throw new NullPointerException("Type must not be null");
        }
        this.type = type;
    }

    public void setStockSymbol(String stockSymbol) {
        this.stockSymbol = stockSymbol;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getVolume() {
        return volume;
    }

    public OrderType getType() {
        return type;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public boolean isComplete() {
        return price != null && volume != null && type != null && stockSymbol != null;
    }
}
