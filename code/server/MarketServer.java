package server;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MarketServer {
    private static final int PORT = 1234;
    private static final ExecutorService pool = Executors.newCachedThreadPool();

    public static void main(String[] args) {
        DatabaseManager.getInstance();

        System.out.println("Database path: "
                + new File("database.db").getAbsolutePath());

        System.out.println("Market Server running on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New connection from: " + clientSocket.getInetAddress());
                
                pool.execute(new ClientHandler(clientSocket));
            }
        } catch (IOException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }
}