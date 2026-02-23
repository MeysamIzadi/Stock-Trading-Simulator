package server.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import server.util.ServerLogger;

public class DatabaseManager {
    // مسیر فایل دیتابیس در پوشه پروژه
    private static final String URL = "jdbc:sqlite:stock_market.db";

    // متد دریافت اتصال امن به دیتابیس
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // این متد یک بار در زمان استارت شدن سرور فراخوانی می‌شود
    public static synchronized void initializeDatabase() {
        ServerLogger.info("Initializing database tables...");

        // ساخت جدول کاربران (نقش‌ها می‌تواند ADMIN, BROKER, REGULAR باشد)
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                + "national_id TEXT PRIMARY KEY, "
                + "name TEXT, "
                + "last_name TEXT, "
                + "password TEXT NOT NULL, "
                + "role TEXT NOT NULL, "
                + "post_id TEXT, "
                + "balance DECIMAL(15,2) DEFAULT 0.0, "
                + "is_banned BOOLEAN DEFAULT 0"
                + ");";

        // اینا را شک دارم که باید انیجا باشند یا نه----
        String createPortfolioTable = "CREATE TABLE IF NOT EXISTS portfolio ("
                + "national_id TEXT, "
                + "stock_symbol TEXT, "
                + "quantity INTEGER NOT NULL, "
                + "PRIMARY KEY (national_id, stock_symbol)"
                + ");";

        String createTransactionsTable = "CREATE TABLE IF NOT EXISTS transactions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "national_id TEXT, "
                + "type TEXT, " // BUY یا SELL
                + "stock_symbol TEXT, "
                + "quantity INTEGER, "
                + "price DECIMAL(15,2), "
                + "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP"
                + ");";

        String createStocksTable = "CREATE TABLE IF NOT EXISTS stocks ("
                + "symbol TEXT PRIMARY KEY, "
                + "name TEXT NOT NULL, "
                + "price DECIMAL(15,2) NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "purchase_limit INTEGER NOT NULL DEFAULT 0" // <--- سقف خرید اضافه شد
                + ");";

        // جدول کاملاً جدید برای سفارشات در انتظار معامله
        String createOrdersTable = "CREATE TABLE IF NOT EXISTS orders ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "national_id TEXT NOT NULL, "
                + "type TEXT NOT NULL, " // مقدار BUY یا SELL
                + "stock_symbol TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "price DECIMAL(15,2) NOT NULL, "
                + "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP"
                + ");";
        // ----------------------------------------------
        // استفاده از try-with-resources برای اطمینان از بسته شدن کانکشن در هر شرایطی
        // (حتی زمان رخ دادن ارور)
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {

            stmt.execute(createUsersTable);
            stmt.execute(createStocksTable);
            stmt.execute(createPortfolioTable);
            stmt.execute(createTransactionsTable);
            stmt.execute(createOrdersTable);
            stmt.execute(createStocksTable);

            // در آینده جداول Portfolio و Transactions را هم اینجا اضافه می‌کنیم

            ServerLogger.info("Database tables verified/created successfully.");

            // اضافه کردن ادمین پیش‌فرض اگر وجود نداشت
            createDefaultAdmin(conn);

        } catch (SQLException e) {
            ServerLogger.severe("Failed to initialize database!", e);
        }
    }

    private static void createDefaultAdmin(Connection conn) {
        String adminSql = "INSERT OR IGNORE INTO users (national_id, password, role) VALUES ('8888888888', '@Meysam888', 'ADMIN')";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(adminSql);
            ServerLogger.info("Default Admin account checked.");
        } catch (SQLException e) {
            ServerLogger.severe("Could not create default admin.", e);
        }
    }
}