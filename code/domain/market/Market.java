package domain.market;

import domain.asset.Stock;
import domain.order.Transaction;
import server.DatabaseManager;

import java.io.File;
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
    }

    public void closeMarket() {
        this.isOpen = false;
        System.out.println("Market is now CLOSED.");
    }

    public void addStock(Stock stock) {
        if (stocks.stream().anyMatch(s -> s.getSymbol().equals(stock.getSymbol()))) {
            throw new IllegalArgumentException("Stock with symbol '" + stock.getSymbol() + "' already exists.");
        }
        stocks.add(stock);
        orderBooks.put(stock.getSymbol(), new OrderBook(stock.getSymbol()));
        System.out.println("Stock added successfully: " + stock.getSymbol());
    }

    public void removeStock(String symbol) {
        if (stocks.removeIf(s -> s.getSymbol().equals(symbol))) {
            orderBooks.remove(symbol);
            System.out.println("Stock removed successfully: " + symbol);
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
        File logFile = new File("market_log_" + LocalDate.now() + ".txt");
        // TODO: Implement actual log writing to file
        System.out.println("Market log generated: " + logFile.getAbsolutePath());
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
    }

    public List<Stock> getAllStocks() {
        return Collections.unmodifiableList(stocks);
    }

    public Stock getStockBySymbol(String symbol) {
        return stocks.stream().filter(s -> s.getSymbol().equals(symbol)).findFirst().orElse(null);
    }
}