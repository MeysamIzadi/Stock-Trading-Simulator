import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class Stock implements Asset {

    private final String symbol;
    private final String name;
    private double currentPrice;
    private int availableQuantity;


    public static class PriceRecord {
        private final double price;
        private final LocalDateTime timestamp;

        public PriceRecord(double price) {
            this.price = price;
            this.timestamp = LocalDateTime.now();
        }

        public double getPrice() { return price; }
        public LocalDateTime getTimestamp() { return timestamp; }

        @Override
        public String toString() {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return "[" + timestamp.format(fmt) + "] " + price;
        }
    }

    private final List<PriceRecord> priceHistory = new ArrayList<>();

    // -------- Constructor --------

    public Stock(String symbol, String name, double currentPrice, int availableQuantity) {
        if (currentPrice <= 0) throw new IllegalArgumentException("Price must be positive");
        if (availableQuantity < 0) throw new IllegalArgumentException("Initial quantity cannot be negative");

        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
        this.availableQuantity = availableQuantity;

        priceHistory.add(new PriceRecord(currentPrice));
    }

    // -------- Getters --------

    @Override
    public String getSymbol() { return symbol; }

    @Override
    public String getName() { return name; }

    @Override
    public double getCurrentPrice() { return currentPrice; }

    @Override
    public int getAvailableQuantity() { return availableQuantity; }

    public List<PriceRecord> getPriceHistory() {
        return new ArrayList<>(priceHistory);
    }


    // -------- Behavior Methods --------

    public void updatePrice(double newPrice) {
        if (newPrice <= 0)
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

    @Override
    public double getAveragePrice() {
        return priceHistory
                .stream()
                .mapToDouble(PriceRecord::getPrice)
                .average()
                .orElse(currentPrice);
    }

    @Override
    public String toString() {
        return String.format(
                " Product: %s\n" +
                        " Symbol: %s\n" +
                        " Price: $%.2f\n" +
                        " Available Quantity: %d",
                name, symbol, currentPrice, availableQuantity
        );
    }

}