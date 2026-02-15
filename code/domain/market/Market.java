package domain.market;

import domain.asset.Stock;
import domain.order.Transaction;
import server.*;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class Market {
    private static Market instance;

    private boolean isOpen;
    private LocalDate marketDate;
    private final List<Stock> stocks;
    private final Map<String, OrderBook> orderBooks; // key: stock symbol
    private final List<Transaction> transactionLog;
    private DatabaseManager db = DatabaseManager.getInstance();

    private Market() {
        this.isOpen = false;
        this.marketDate = LocalDate.now();
        this.stocks = new ArrayList<>();
        this.orderBooks = new HashMap<>();
        this.transactionLog = new ArrayList<>();
        loadStocksFromDB();
    }

    private void loadStocksFromDB() {
        List<Stock> dbStocks = db.getAllStocks();
        stocks.addAll(dbStocks);
        for (Stock s : dbStocks) {
            orderBooks.put(s.getSymbol(), new OrderBook(s.getSymbol()));
        }
        FileLogger.getInstance().log("INFO", "SYSTEM",
                "Loaded " + dbStocks.size() + " stocks from database.");
    }

    public static synchronized Market getInstance() {
        if (instance == null) {
            instance = new Market();
        }
        return instance;
    }

    public void openMarket() {
        this.isOpen = true;
        System.out.println("Market is now OPEN on " + marketDate);
        FileLogger.getInstance().log("INFO", "ADMIN", "Market is now OPEN.");
    }

    public void closeMarket() {
        this.isOpen = false;
        System.out.println("Market is now CLOSED.");
        server.FileLogger.getInstance().log("INFO", "MARKET", "Market is now CLOSED.");
    }

    public void addStock(Stock stock) {
        if (stocks.stream().anyMatch(s -> s.getSymbol().equals(stock.getSymbol()))) {
            throw new IllegalArgumentException("Stock with symbol '" + stock.getSymbol() + "' already exists.");
        }
        stocks.add(stock);
        orderBooks.put(stock.getSymbol(), new OrderBook(stock.getSymbol()));
        System.out.println("Stock added successfully: " + stock.getSymbol());
        server.FileLogger.getInstance().log("INFO", "ADMIN",
                "New stock added to market: " + stock.getSymbol());
    }

    public void removeStock(String symbol) {
        if (stocks.removeIf(s -> s.getSymbol().equals(symbol))) {
            orderBooks.remove(symbol);
            System.out.println("Stock removed successfully: " + symbol);
            FileLogger.getInstance().log("WARN", "ADMIN",
                    "Stock removed from market: " + symbol);
        } else {
            System.out.println("Stock not found: " + symbol);
        }
    }

    public OrderBook getOrderBook(String symbol) {
        OrderBook book = orderBooks.get(symbol);
        if (book == null) {
            throw new IllegalArgumentException("No order book found for symbol: " + symbol);
        }
        return book;
    }

    public boolean isMarketOpen() {
        return isOpen;
    }

    public File generateMarketLog() {
        File logFile = new File("market_summary_" + LocalDate.now() + ".txt");
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile))) {
            writer.println("=== Market Summary Report ===");
            writer.println("Date: " + marketDate);
            writer.println("Status: " + (isOpen ? "OPEN" : "CLOSED"));
            writer.println("\n--- Stocks ---");
            for (Stock s : stocks) {
                writer.println(s.getSymbol() + " | Price: " + s.getCurrentPrice());
            }
            writer.println("\n--- Recent Transactions ---");
            for (Transaction t : transactionLog) {
                writer.println(t.toString());
            }
        } catch (IOException e) {
            server.FileLogger.getInstance().log("ERROR", "SYSTEM",
                    "Failed to generate market report: " + e.getMessage());
        }
        FileLogger.getInstance().log("INFO", "SYSTEM",
                "Market summary report generated: " + logFile.getName());
        return logFile;
    }

    public void exportTransactionsToJSON() {
        // TODO: Implement JSON export using Gson/Jackson
        System.out.println("Transactions exported to JSON (feature pending implementation).");
    }

    public List<Transaction> getTransactionLog() {
        return Collections.unmodifiableList(transactionLog);
    }

    void recordTransaction(Transaction transaction) {
        transactionLog.add(transaction);
        db.addTransaction(transaction);

        FileLogger.getInstance().log("INFO", "MARKET",
                            "TRADE EXECUTED: " + transaction.toString());
    }

    public List<Stock> getAllStocks() {
        return Collections.unmodifiableList(stocks);
    }

    public Stock getStockBySymbol(String symbol) {
        return stocks.stream().filter(s -> s.getSymbol().equals(symbol)).findFirst().orElse(null);
    }
}