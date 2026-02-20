package domain.market;

import domain.asset.Stock;
import domain.order.Transaction;
import domain.user.RegularUser;
import server.*;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Market {
    private static Market instance;

    private boolean isOpen;
    private LocalDate marketDate;
    private final Map<String, Stock> stocks;         // symbol -> stock
    private final Map<String, OrderBook> orderBooks; // key: stock symbol
    private final List<Transaction> transactionLog;
    private DatabaseManager db = DatabaseManager.getInstance();

    private Market() {
        this.isOpen = false;
        this.marketDate = LocalDate.now();
        this.stocks = new ConcurrentHashMap<>();
        this.orderBooks = new HashMap<>();
        this.transactionLog = Collections.synchronizedList(new ArrayList<>());
        loadStocksFromDB();
    }

    private void loadStocksFromDB() {
        List<Stock> dbStocks = db.getAllStocks();
        for (Stock s : dbStocks) {
            stocks.put(s.getSymbol(), s);
            orderBooks.put(s.getSymbol(), new OrderBook(s.getSymbol()));
        }
        FileLogger.getInstance().log("INFO", "SYSTEM",
                "Loaded " + dbStocks.size() + " stocks from database.");
    }

    public static synchronized Market getInstance() {
        if (instance == null) {
            synchronized (Market.class) {
                if (instance == null) instance = new Market();
            }
        }
        return instance;
    }

    public void openMarket() {
        this.isOpen = true;
        marketDate = LocalDate.now();
        System.out.println("Market is now OPEN on " + marketDate);
        FileLogger.getInstance().log("INFO", "ADMIN", "Market is now OPEN.");
    }

    public void closeMarket() {
        this.isOpen = false;
        System.out.println("Market is now CLOSED.");
        server.FileLogger.getInstance().log("INFO", "MARKET", "Market is now CLOSED.");
    }

    public synchronized void addStock(Stock stock) {
        if (stock == null) throw new IllegalArgumentException("stock is null");
        if (stocks.containsKey(stock.getSymbol())) throw new IllegalArgumentException("Stock already exists");
        stocks.put(stock.getSymbol(), stock);
        orderBooks.put(stock.getSymbol(), new OrderBook(stock.getSymbol()));
        System.out.println("Stock added successfully: " + stock.getSymbol());
        server.FileLogger.getInstance().log("INFO", "ADMIN",
                "New stock added to market: " + stock.getSymbol());
    }

    public synchronized void removeStock(String symbol) {
        if (symbol == null) throw new IllegalArgumentException("symbol is null");
        symbol = symbol.trim().toUpperCase();
        if (!stocks.containsKey(symbol)) throw new IllegalArgumentException("Stock not found");
        stocks.remove(symbol);
        orderBooks.remove(symbol);
        db.removeStock(symbol);
        System.out.println("Stock removed successfully: " + symbol);
        FileLogger.getInstance().log("WARN", "ADMIN",
                "Stock removed from market: " + symbol);
    }

    public OrderBook getOrderBook(String symbol) {
        if (symbol == null) throw new IllegalArgumentException("symbol is null");
        OrderBook book = orderBooks.get(symbol.trim().toUpperCase());
        if (book == null) {
            throw new IllegalArgumentException("No order book found for symbol: " + symbol);
        }
        return book;
    }

    public boolean isMarketOpen() {
        return isOpen;
    }

    public File generateMarketLog() {
        File logFile = new File("market_summary_" + marketDate + ".txt");
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile))) {
            writer.println("=== Market Summary Report ===");
            writer.println("Date: " + marketDate);
            writer.println("Status: " + (isOpen ? "OPEN" : "CLOSED"));
            writer.println("\n--- Stocks ---");
            for (Stock s : stocks.values()) writer.println(s);
            writer.println("\n--- Recent Transactions ---");
            synchronized (transactionLog) {
                for (Transaction t : transactionLog) {
                    writer.println(t.toString());
                }
            }
        } catch (IOException e) {
            FileLogger.getInstance().log("ERROR", "SYSTEM",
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
        if (transaction == null) return;
        transactionLog.add(transaction);
        db.addTransaction(transaction);
        updatePortfolio(transaction);
        FileLogger.getInstance().log("INFO", "MARKET",
                            "TRADE EXECUTED: " + transaction.toString());
    }

    public Collection<Stock> getAllStocks() {
        return Collections.unmodifiableCollection(stocks.values());
    }

    public Stock getStockBySymbol(String symbol) {
        if (symbol == null) return null;
        return stocks.get(symbol.trim().toUpperCase());
    }

    private void updatePortfolio(Transaction tx) {
        RegularUser buyer = tx.getBuyer();
        RegularUser seller = tx.getSeller();
        int qty = tx.getExecutedVolume().intValue();
        String symbol = tx.getStockSymbol();
        if (buyer != null) buyer.addShares(symbol, qty);
        if (seller != null) seller.removeShares(symbol, qty);
    }

    public String getMarketDepth() {
        StringBuilder sb = new StringBuilder();
        for (String symbol : orderBooks.keySet()) {
            sb.append(orderBooks.get(symbol).getMarketDepth()).append("\n");
        }
        return sb.toString();
    }
}