package server.core;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import server.model.DatabaseManager;
import server.util.ServerLogger;

public class MainServer {
    private static final int PORT = 12345;
    // استخر نخ‌ها: به صورت خودکار برای هر کلاینت یک Thread می‌سازد و مدیریت می‌کند
    private static final ExecutorService clientPool = Executors.newCachedThreadPool();

    public static void main(String[] args) {
        ServerLogger.info("====================================");
        ServerLogger.info("Initializing Stock Market Server...");

        // ۱. راه‌اندازی دیتابیس
        DatabaseManager.initializeDatabase();

        // ۲. باز کردن پورت شبکه
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            ServerLogger.info("Server is successfully running and listening on port " + PORT);

            // ۳. حلقه بی‌نهایت برای پذیرش کلاینت‌ها
            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ServerLogger.info("New connection attempt from: " + clientSocket.getRemoteSocketAddress());

                    // سپردن کلاینت جدید به Thread Pool
                    clientPool.execute(new ClientHandler(clientSocket));

                } catch (IOException e) {
                    ServerLogger.warning("Failed to accept a client connection: " + e.getMessage());
                    // دقت کنید: در اینجا break نمی‌گذاریم تا اگر یک اتصال خراب شد، سرور برای بقیه
                    // از کار نیفتد
                }
            }
        } catch (IOException e) {
            ServerLogger.severe("CRITICAL: Server crashed on port " + PORT, e);
        } finally {
            clientPool.shutdown();
            ServerLogger.info("Server is totally shut down.");
        }
    }
}