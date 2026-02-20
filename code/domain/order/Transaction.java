package domain.order;

import domain.user.RegularUser;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.HashMap;

public class Transaction {
    private final String transactionId;
    private final String buyOrderId;
    private final String sellOrderId;
    private final String stockSymbol;
    private final BigDecimal executedPrice;
    private final BigDecimal executedVolume;
    private final Instant executionTime;
    private final RegularUser buyer;
    private final RegularUser seller;

    public Transaction(String buyOrderId, String sellOrderId, String stockSymbol, BigDecimal executedPrice,
            BigDecimal executedVolume, RegularUser buyer, RegularUser seller) {
        this.transactionId = UUID.randomUUID().toString();
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.stockSymbol = stockSymbol == null ? "" : stockSymbol.trim().toUpperCase();
        this.executedPrice = executedPrice;
        this.executedVolume = executedVolume;
        this.executionTime = Instant.now();
        this.buyer = buyer;
        this.seller = seller;
    }

    // Getters
    public String getTransactionId() {
        return transactionId;
    }

    public String getBuyOrderId() {
        return buyOrderId;
    }

    public String getSellOrderId() {
        return sellOrderId;
    }

    public String getStockSymbol() { return stockSymbol; }

    public BigDecimal getExecutedPrice() {
        return executedPrice;
    }

    public BigDecimal getExecutedVolume() {
        return executedVolume;
    }

    public Instant getExecutionTime() {
        return executionTime;
    }

    public RegularUser getBuyer() {
        return buyer;
    }

    public RegularUser getSeller() {
        return seller;
    }

    @Override
    public String toString() {
        return String.format("Transaction{id='%s', price=%s, volume=%s, buyer=%s, seller=%s}",
                transactionId, executedPrice, executedVolume,
                buyer != null ? buyer.getName() : "N/A",
                seller != null ? seller.getName() : "N/A");
    }
}