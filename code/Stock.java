import java.util.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Stock implements Asset {

    private final String symbol;
    private final String name;
    private BigDecimal currentPrice;
    private int availableQuantity;

    public static class PriceRecord {
        private final BigDecimal price;
        private final LocalDateTime timestamp;

        public PriceRecord(BigDecimal price) {
            this.price = price;
            this.timestamp = LocalDateTime.now();
        }

        public BigDecimal getPrice() {
            return price;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        @Override
        public String toString() {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return "[" + timestamp.format(fmt) + "] " + price;
        }
    }

    private final List<PriceRecord> priceHistory = new ArrayList<>();
    // this will store all price records (has time and price both)
    // this is for each stock so should be for each instance

    // -------- Constructor --------

    public Stock(String symbol, String name, BigDecimal currentPrice, int availableQuantity) {
        if (currentPrice.compareTo(new BigDecimal(0)) <= 0)
            throw new IllegalArgumentException("Price must be positive");
        if (availableQuantity < 0)
            throw new IllegalArgumentException("Initial quantity cannot be negative");

        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
        this.availableQuantity = availableQuantity;

        priceHistory.add(new PriceRecord(currentPrice));
    }

    // -------- Getters --------

    @Override
    public String getSymbol() {
        return symbol;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    @Override
    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public List<PriceRecord> getPriceHistory() {
        return new ArrayList<>(priceHistory);
    }

    // -------- Behavior Methods --------

    public void updatePrice(BigDecimal newPrice) {
        if (newPrice.compareTo(new BigDecimal(0)) > 0)
            throw new IllegalArgumentException("Price must be > 0");

        this.currentPrice = newPrice;
        priceHistory.add(new PriceRecord(newPrice));
    }

    @Override
    public void adjustQuantity(int amount) {
        int newQty = this.availableQuantity + amount;
        if (newQty < 0)
            throw new IllegalStateException("Stock quantity cannot be negative");

        this.availableQuantity = newQty;
    }

    public BigDecimal getAveragePrice() {
        if (priceHistory == null) {
            return new BigDecimal(0);
        }
        BigDecimal sum = new BigDecimal(0);
        for (PriceRecord record : priceHistory) {
            sum = sum.add(record.getPrice());
        }
        return sum.divide(new BigDecimal(priceHistory.size()), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return String.format(
                " Product: %s\n" +
                        " Symbol: %s\n" +
                        " Price: $%.2f\n" +
                        " Available Quantity: %d",
                name, symbol, currentPrice, availableQuantity);
    }

}