package domain.user;

import domain.asset.Stock;
import domain.market.Market;
import domain.market.OrderBook;
import domain.order.Order;
import domain.order.OrderType;
import server.FileLogger;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

public class RegularUser extends User implements Serializable {
    private BigDecimal balance;
    private boolean isBanned = false;
    
    // Tracks the quantity of stocks owned by this user (Symbol -> Quantity)
    private final Map<String, Integer> portfolio = new HashMap<>();

    // -------constructor
    public RegularUser(String name, String lastName, String id,
                       String pass, String postId, String address, BigDecimal balance) {
        super(name, lastName, id, pass, postId, address);
        this.balance = (balance == null) ? BigDecimal.ZERO : balance;
        if (this.balance.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Balance cannot be negative");
    }

    // -----setters
    public void setBalance(BigDecimal balance) {
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        this.balance = balance;
    }

    public void setBanned(boolean banned) {
        this.isBanned = banned;
    }

    // ---------getters
    public BigDecimal getBalance() {
        return balance;
    }

    public boolean isBanned() {
        return isBanned;
    }
    
    public Map<String, Integer> getPortfolio() {
        return Collections.unmodifiableMap(new HashMap<>(portfolio)); // Return copy to protect encapsulation
    }

    // ------- Financial Methods
    public boolean depositToBalance(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Error: Deposit amount must be positive.");
            return false;
        }
        balance = balance.add(amount);
        FileLogger.getInstance().log("INFO", this.id,
                "Deposit: " + amount + " | New Balance: " + balance);
        return true;
    }

    public boolean withdrawFromBalance(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Error: Withdrawal amount must be positive.");
            return false;
        }
        if (balance.compareTo(amount) < 0) {
            System.out.printf("Insufficient balance. Account balance: %,.2f%n", this.balance);
            return false;
        }
        balance = balance.subtract(amount);
        FileLogger.getInstance().log("INFO", id, "Withdraw: " + amount + " | New Balance: " + balance);
        return true;
    }

    // ------- Portfolio Management Methods (Used by OrderBook/Market)
    public void addShares(String symbol, int quantity) {
        symbol = symbol == null ? "" : symbol.trim().toUpperCase();
        if (quantity <= 0) return;
        portfolio.put(symbol, portfolio.getOrDefault(symbol, 0) + quantity);
    }

    public void removeShares(String symbol, int quantity) {
        symbol = symbol == null ? "" : symbol.trim().toUpperCase();
        int current = portfolio.getOrDefault(symbol, 0);
        if (quantity <= 0) return;
        if (current < quantity) {
            throw new IllegalStateException("Cannot remove more shares than owned.");
        }
        portfolio.put(symbol, current - quantity);
    }

    // ------- Order Creation Methods
    public void createBuyOrder(BigDecimal price, int quantity, String symbol) {
        Market market = Market.getInstance();

        if (!market.isMarketOpen()) {
            System.out.println("Error: Market is closed. Cannot place buy order.");
            return;
        }

        if (this.isBanned) {
            System.out.println("Error: User is banned.");
            return;
        }

        // Find the stock object from the market
        Stock stock = market.getAllStocks().stream()
                .filter(s -> s.getSymbol().equals(symbol))
                .findFirst()
                .orElse(null);

        if (stock == null) {
            System.out.println("Error: Stock '" + symbol + "' not found in market.");
            return;
        }

        // Pre-check balance (Note: Actual deduction happens upon execution in OrderBook)
        BigDecimal estimatedCost = price.multiply(BigDecimal.valueOf(quantity));
        if (balance.compareTo(estimatedCost) < 0) {
            System.out.println("Error: Insufficient balance for this order. Required: " + estimatedCost);
            return;
        }

        Order order = new Order(
                UUID.randomUUID().toString(),
                stock,
                OrderType.BUY,
                this,
                price,
                BigDecimal.valueOf(quantity)
        );

        OrderBook orderBook = market.getOrderBook(symbol);
        orderBook.addOrder(order);
        System.out.println("Buy order placed: " + order.getOrderId());
    }

    public void createSellOrder(BigDecimal price, int quantity, String symbol) {
        Market market = Market.getInstance();

        if (!market.isMarketOpen()) {
            System.out.println("Error: Market is closed. Cannot place sell order.");
            return;
        }

        if (this.isBanned) {
            System.out.println("Error: User is banned.");
            return;
        }

        Stock stock = market.getAllStocks().stream()
                .filter(s -> s.getSymbol().equals(symbol))
                .findFirst()
                .orElse(null);

        if (stock == null) {
            System.out.println("Error: Stock '" + symbol + "' not found in market.");
            return;
        }

        // Check if user owns enough shares to sell
        int ownedQuantity = portfolio.getOrDefault(symbol, 0);
        if (ownedQuantity < quantity) {
            System.out.println("Error: Insufficient shares. Owned: " + ownedQuantity + ", Trying to sell: " + quantity);
            return;
        }

        Order order = new Order(
                UUID.randomUUID().toString(),
                stock,
                OrderType.SELL,
                this,
                price,
                BigDecimal.valueOf(quantity)
        );

        OrderBook orderBook = market.getOrderBook(symbol);
        orderBook.addOrder(order);
        System.out.println("Sell order placed: " + order.getOrderId());
    }
}