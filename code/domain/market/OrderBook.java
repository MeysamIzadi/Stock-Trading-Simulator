package domain.market;

import domain.order.*;
import domain.user.RegularUser;
import server.FileLogger;

import java.math.BigDecimal;
import java.util.*;

public class OrderBook {
    private final String stockSymbol;

    // Buy orders: highest price first (Max Heap)
    private final PriorityQueue<Order> buyOrders = new PriorityQueue<>(
            Comparator.comparing(Order::getPrice).reversed()
    );

    // Sell orders: lowest price first (Min Heap)
    private final PriorityQueue<Order> sellOrders = new PriorityQueue<>(
            Comparator.comparing(Order::getPrice)
    );

    public OrderBook(String stockSymbol) {
        this.stockSymbol = stockSymbol;
    }

    public void addOrder(Order order) {
        if (!order.getStock().getSymbol().equals(stockSymbol)) {
            throw new IllegalArgumentException("Order stock symbol does not match this order book.");
        }

        if (order.getType() == OrderType.BUY) {
            buyOrders.offer(order);
        } else {
            sellOrders.offer(order);
        }

        System.out.println("Order " + order.getOrderId() + " added to " + stockSymbol + " order book.");
        matchOrders(); // Automatically attempt matching
    }

    public boolean cancelOrder(String orderId) {
        boolean removed = buyOrders.removeIf(o -> o.getOrderId().equals(orderId)) ||
                sellOrders.removeIf(o -> o.getOrderId().equals(orderId));

        if (removed) {
            System.out.println("Order " + orderId + " cancelled successfully.");
        } else {
            System.out.println("Order " + orderId + " not found for cancellation.");
        }
        return removed;
    }

    private void matchOrders() {
        Market market = Market.getInstance();

        while (!buyOrders.isEmpty() && !sellOrders.isEmpty()) {
            Order bestBuy = buyOrders.peek();
            Order bestSell = sellOrders.peek();

            if (bestBuy.getPrice().compareTo(bestSell.getPrice()) < 0) {
                break; // No match possible
            }

            BigDecimal executedPrice = bestSell.getPrice(); // Seller's price priority
            BigDecimal executedVolume = bestBuy.getRemainingVolume()
                    .min(bestSell.getRemainingVolume());

            // Create transaction
            Transaction transaction = new Transaction(
                    bestBuy.getOrderId(),
                    bestSell.getOrderId(),
                    executedPrice,
                    executedVolume,
                    bestBuy.getOwner(),
                    bestSell.getOwner()
            );

            // Update orders
            bestBuy.fill(executedVolume);
            bestSell.fill(executedVolume);

            // Transfer funds
            RegularUser buyer = bestBuy.getOwner();
            RegularUser seller = bestSell.getOwner();
            BigDecimal totalAmount = executedPrice.multiply(executedVolume);

            boolean buyerPaid = buyer.withdrawFromBalance(totalAmount);
            boolean sellerReceived = seller.depositToBalance(totalAmount);

            if (buyerPaid && sellerReceived) {
                FileLogger.getInstance().log("INFO", "MATCHER",
                        "Successfully matched: " + executedVolume + " shares at " + stockSymbol);
            } else {
                FileLogger.getInstance().log("WARN", "MATCHER",
                        "Trade failed: Insufficient funds for buyer " + buyer.getId());
                continue;
            }

            market.recordTransaction(transaction);

            // Remove fully filled orders
            if (bestBuy.isFilled()) buyOrders.poll();
            if (bestSell.isFilled()) sellOrders.poll();
        }
    }

    public BigDecimal getBestBuyPrice() {
        return buyOrders.isEmpty() ? BigDecimal.ZERO : buyOrders.peek().getPrice();
    }

    public BigDecimal getBestSellPrice() {
        return sellOrders.isEmpty() ? BigDecimal.ZERO : sellOrders.peek().getPrice();
    }

    public String getMarketDepth() {
        return String.format("Symbol: %s | Best Buy: %s | Best Sell: %s | Buy Orders: %d | Sell Orders: %d",
                stockSymbol, getBestBuyPrice(), getBestSellPrice(), buyOrders.size(), sellOrders.size());
    }

    @Override
    public String toString() {
        return "OrderBook{" + stockSymbol + " | Buy orders: " + buyOrders.size() + " | Sell orders: " + sellOrders.size() + '}';
    }
}