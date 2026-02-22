package server;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileLogger {
    private static volatile FileLogger instance;
    private static final String LOG_FILE = "market_activity.log";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private FileLogger() {}

    public static FileLogger getInstance() {
        if (instance == null) {
            synchronized (FileLogger.class) {
                if (instance == null) instance = new FileLogger();
            }
        }
        return instance;
    }

    public synchronized void log(String level, String userId, String message) {
        checkLogRotation();
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            String timestamp = LocalDateTime.now().format(formatter);
            String threadName = Thread.currentThread().getName();
            out.printf("[%s] [%s] [%s] [%s]: %s%n",
                    timestamp,
                    (level == null ? "INFO" : level.toUpperCase()),
                    threadName,
                    (userId == null ? "SYSTEM" : userId),
                    (message == null ? "" : message));
        } catch (IOException e) {
            System.err.println("Logging failed: " + e.getMessage());
        }
    }

    private void checkLogRotation() {
        File file = new File(LOG_FILE);
        if (file.exists() && file.length() > MAX_FILE_SIZE) {
            file.renameTo(new File("market_activity_" + System.currentTimeMillis() + ".log.old"));
        }
    }
}