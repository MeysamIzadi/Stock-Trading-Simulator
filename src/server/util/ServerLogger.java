package server.util;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class ServerLogger {
    private static final Logger logger = Logger.getLogger("StockServerLog");
    private static FileHandler fileHandler;

    // بلوک استاتیک برای مقداردهی اولیه در زمان اجرای برنامه
    static {
        try {
            // ساخت فایل لاگ. آرگومان دوم (true) یعنی لاگ‌های جدید به انتهای فایل اضافه شوند
            // (Append)
            fileHandler = new FileHandler("server_logs.txt", true);

            // فرمت ساده و خوانا برای لاگ‌ها
            SimpleFormatter formatter = new SimpleFormatter();
            fileHandler.setFormatter(formatter);

            logger.addHandler(fileHandler);
            logger.setLevel(Level.ALL);

            logger.info("========================================");
            logger.info("Server Logger Initialized Successfully.");
        } catch (IOException e) {
            System.err.println("CRITICAL ERROR: Could not initialize log file.");
            e.printStackTrace();
        }
    }

    public static void info(String message) {
        logger.info(message);
    }

    public static void warning(String message) {
        logger.warning(message);
    }

    public static void severe(String message, Throwable error) {
        logger.log(Level.SEVERE, message, error);
    }
}