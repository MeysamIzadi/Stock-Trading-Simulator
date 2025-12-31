package domain.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import domain.asset.*;
import domain.user.*;

public class Order {

    private final String orderId;
    private final Stock stock;
    private final OrderType type;
    private final RegularUser owner;
    private final Instant timestamp;

    private final BigDecimal price;
    private final BigDecimal originalVolume;
    private BigDecimal remainingVolume;

    private OrderStatus status;

    public Order(
            String orderId,
            Stock stock,
            OrderType type,
            RegularUser owner,
            BigDecimal price,
            BigDecimal volume) {
        if (orderId == null || orderId.isBlank())
            // here you should check for non-reapeating IDs //TODO
            throw new IllegalArgumentException("orderId is invalid");

        if (price == null || price.signum() <= 0)
            throw new IllegalArgumentException("price must be positive");

        if (volume == null || volume.signum() <= 0)
            throw new IllegalArgumentException("volume must be positive");

        this.orderId = orderId;
        this.stock = Objects.requireNonNull(stock, "stock cannot be null");
        this.type = Objects.requireNonNull(type, "type cannot be null");
        this.owner = Objects.requireNonNull(owner, "owner cannot be null");

        this.price = price;
        this.originalVolume = volume;
        this.remainingVolume = volume;

        this.timestamp = Instant.now();
        this.status = OrderStatus.OPEN;
    }

    // ===================== GETTERS =====================

    public String getOrderId() {
        return orderId;
    }

    public Stock getStock() {
        return stock;
    }

    public OrderType getType() {
        return type;
    }

    public RegularUser getOwner() {
        return owner;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getOriginalVolume() {
        return originalVolume;
    }

    public BigDecimal getRemainingVolume() {
        return remainingVolume;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public boolean isFilled() {
        return remainingVolume.signum() == 0;
    }

    public void fill(BigDecimal executedVolume) {
        if (status != OrderStatus.OPEN)
            throw new IllegalStateException("order is not open");

        if (executedVolume == null || executedVolume.signum() <= 0)
            throw new IllegalArgumentException("executed volume must be positive");

        if (executedVolume.compareTo(remainingVolume) > 0)
            throw new IllegalArgumentException("executed volume exceeds remaining volume");

        remainingVolume = remainingVolume.subtract(executedVolume);

        if (remainingVolume.signum() == 0) {
            status = OrderStatus.FILLED;
        }
    }

    public void cancel() {
        if (status != OrderStatus.OPEN)
            throw new IllegalStateException("Only OPEN orders can be cancelled");

        status = OrderStatus.CANCELLED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Order order))
            return false;
        return orderId.equals(order.orderId);
    }

    @Override
    public int hashCode() {
        return orderId.hashCode();
    }

    @Override
    public String toString() {
        return "domain.order.Order{" +
                "id='" + orderId + '\'' +
                ", stock=" + stock.getSymbol() +
                ", type=" + type +
                ", price=" + price +
                ", remaining=" + remainingVolume +
                ", status=" + status +
                '}';
    }
}
