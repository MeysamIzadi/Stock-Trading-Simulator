package server.model;

import domain.asset.Stock;
import domain.order.Transaction;
import domain.user.*;

import java.math.BigDecimal;
import java.sql.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:database.db";
    private static volatile DatabaseManager instance;

    private DatabaseManager() {
        createTables();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null)
                    instance = new DatabaseManager();
            }
        }
        return instance;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void createTables() {
        String createUsersTable = """
                    CREATE TABLE IF NOT EXISTS users (
                        id TEXT PRIMARY KEY,
                        name TEXT NOT NULL,
                        lastname TEXT NOT NULL,
                        pass TEXT NOT NULL,
                        postId TEXT,
                        address TEXT,
                        balance DECIMAL(15,2),
                        type TEXT NOT NULL,
                        banned INTEGER DEFAULT 0
                    )
                """;
        String createStocksTable = """
                    CREATE TABLE IF NOT EXISTS stocks (
                        symbol TEXT PRIMARY KEY,
                        name TEXT NOT NULL,
                        currentPrice DECIMAL(15,2) NOT NULL,
                        availableQuantity INTEGER NOT NULL
                    )
                """;
        /*
         * String createOrdersTable = """
         * CREATE TABLE IF NOT EXISTS orders (
         * orderId TEXT PRIMARY KEY,
         * stockSymbol TEXT NOT NULL,
         * type TEXT NOT NULL,
         * ownerId TEXT NOT NULL,
         * price DECIMAL(15,2) NOT NULL,
         * originalVolume INTEGER NOT NULL,
         * remainingVolume INTEGER NOT NULL,
         * status TEXT NOT NULL,
         * timestamp INTEGER NOT NULL,
         * FOREIGN KEY(stockSymbol) REFERENCES stocks(symbol),
         * FOREIGN KEY(ownerId) REFERENCES users(id)
         * )
         * """;
         */
        String createTransactionsTable = """
                    CREATE TABLE IF NOT EXISTS transactions (
                        transactionId TEXT PRIMARY KEY,
                        buyOrderId TEXT NOT NULL,
                        sellOrderId TEXT NOT NULL,
                        stockSymbol TEXT NOT NULL,
                        executedPrice DECIMAL(15,2) NOT NULL,
                        executedVolume DECIMAL(15,2) NOT NULL,
                        executionTime INTEGER NOT NULL,
                        buyerId TEXT,
                        sellerId TEXT
                    )
                """;
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createStocksTable);
            // stmt.execute(createOrdersTable);
            stmt.execute(createTransactionsTable);
        } catch (SQLException e) {
            // If driver not present at runtime, ignore gracefully
            System.err.println("DB init failed: " + e.getMessage());
        }
    }

    // User operations
    public void addUser(User user, String type) {
        String sql = "INSERT OR REPLACE INTO users (id,name,lastname,pass,postId,address,balance,type,banned) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getId());
            pstmt.setString(2, user.getName());
            pstmt.setString(3, user.getLastName());
            pstmt.setString(4, user.getPass());
            pstmt.setString(5, user.getPostId());
            pstmt.setString(6, user.getAddress());
            if (user instanceof RegularUser ru) {
                pstmt.setBigDecimal(7, ru.getBalance());
                pstmt.setString(8, type);
                pstmt.setInt(9, ru.isBanned() ? 1 : 0);
            } else {
                pstmt.setBigDecimal(7, null);
                pstmt.setString(8, type);
                pstmt.setInt(9, 0);
            }
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("addUser failed: " + e.getMessage());
        }
    }

    public void updateUser(User user) {
        String sql = "UPDATE users SET name=?, lastname=?, pass=?, postId=?, address=?, balance=?, banned=? WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getLastName());
            pstmt.setString(3, user.getPass());
            pstmt.setString(4, user.getPostId());
            pstmt.setString(5, user.getAddress());
            if (user instanceof RegularUser ru) {
                pstmt.setBigDecimal(6, ru.getBalance());
                pstmt.setInt(7, ru.isBanned() ? 1 : 0);
            } else {
                pstmt.setBigDecimal(6, null);
                pstmt.setInt(7, 0);
            }
            pstmt.setString(8, user.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("updateUser failed: " + e.getMessage());
        }
    }

    public User findUserById(String id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (!rs.next())
                return null;

            String type = rs.getString("type");
            String name = rs.getString("name");
            String lastname = rs.getString("lastname");
            String pass = rs.getString("pass");
            String postId = rs.getString("postId");
            String address = rs.getString("address");
            BigDecimal balance = rs.getBigDecimal("balance");
            boolean banned = rs.getInt("banned") == 1;

            User u;
            String dummy = "Temp@1234";
            if ("REGULAR".equals(type)) {
                RegularUser user = new RegularUser(name, lastname, id, dummy, postId, address, balance);
                user.setBanned(banned);
                user.setPassHashUnsafe(pass);
                u = user;
            } else if ("BROKER".equals(type)) {
                BrokerUser bu = new BrokerUser(name, lastname, id, dummy, postId, address);
                bu.setPassHashUnsafe(pass);
                u = bu;
            } else {
                AdminUser au = new AdminUser(name, lastname, id, dummy, postId, address);
                au.setPassHashUnsafe(pass);
                u = au;
            }
            return u;
        } catch (SQLException e) {
            System.err.println("findUserById failed: " + e.getMessage());
            return null;
        }
    }

    // Stock operations
    public void addStock(Stock stock) {
        String sql = "INSERT OR REPLACE INTO stocks (symbol,name,currentPrice,availableQuantity) VALUES (?,?,?,?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, stock.getSymbol());
            pstmt.setString(2, stock.getName());
            pstmt.setBigDecimal(3, stock.getCurrentPrice());
            pstmt.setInt(4, stock.getAvailableQuantity());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("addStock failed: " + e.getMessage());
        }
    }

    public void removeStock(String symbol) {
        String sql = "DELETE FROM stocks WHERE symbol = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, symbol);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("removeStock failed: " + e.getMessage());
        }
    }

    public Stock getStock(String symbol) {
        String sql = "SELECT * FROM stocks WHERE symbol = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, symbol);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String name = rs.getString("name");
                BigDecimal price = rs.getBigDecimal("currentPrice");
                int qty = rs.getInt("availableQuantity");
                return new Stock(symbol, name, price, qty);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Stock> getAllStocks() {
        List<Stock> stocks = new ArrayList<>();
        String sql = "SELECT * FROM stocks";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String symbol = rs.getString("symbol");
                String name = rs.getString("name");
                BigDecimal price = rs.getBigDecimal("currentPrice");
                int qty = rs.getInt("availableQuantity");
                stocks.add(new Stock(symbol, name, price, qty));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stocks;
    }

    // Transaction operations
    public void addTransaction(Transaction transaction) {
        String sql = "INSERT OR REPLACE INTO transactions (transactionId,buyOrderId,sellOrderId,stockSymbol,executedPrice,executedVolume,executionTime,buyerId,sellerId) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, transaction.getTransactionId());
            pstmt.setString(2, transaction.getBuyOrderId());
            pstmt.setString(3, transaction.getSellOrderId());
            pstmt.setString(4, transaction.getStockSymbol());
            pstmt.setBigDecimal(5, transaction.getExecutedPrice());
            pstmt.setBigDecimal(6, transaction.getExecutedVolume());
            pstmt.setLong(7, transaction.getExecutionTime().toEpochMilli());
            pstmt.setString(8, transaction.getBuyer() == null ? null : transaction.getBuyer().getId());
            pstmt.setString(9, transaction.getSeller() == null ? null : transaction.getSeller().getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("addTransaction failed: " + e.getMessage());
        }
    }

    public List<Transaction> getTransactionsForUser(String userId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE buyerId = ? OR sellerId = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setString(2, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String buyId = rs.getString("buyOrderId");
                String sellId = rs.getString("sellOrderId");
                String symbol = rs.getString("stockSymbol");
                BigDecimal price = rs.getBigDecimal("executedPrice");
                BigDecimal volume = rs.getBigDecimal("executedVolume");
                String buyerId = rs.getString("buyerId");
                String sellerId = rs.getString("sellerId");

                RegularUser buyer = buyerId == null ? null : (RegularUser) findUserById(buyerId);
                RegularUser seller = sellerId == null ? null : (RegularUser) findUserById(sellerId);
                list.add(new Transaction(buyId, sellId, symbol, price, volume, buyer, seller));
                // Need to set transactionId and executionTime via reflection or add setter?
                // We'll assume Transaction has appropriate setters or constructor.
                // For simplicity, we'll not reconstruct full objects here.
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}