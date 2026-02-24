package client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

import common.Packet;
import common.PacketType;
import common.RegularRequsetType;
import common.dto.AuthDTO;
import common.dto.BuySellDTO;
import common.dto.ChangePasswordDTO;
import common.dto.StockDTO;
import server.model.DatabaseManager;
import server.util.ServerLogger;

public class RegularUserApp {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Scanner scanner;
    private RegularRequsetType requestType;
    private String userId;
    private String token;
    private RegularRequsetType request;
    // ======
    private Packet<?> response;

    public RegularUserApp() {
        try {
            socket = new Socket("localhost", 12345);

            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();

            in = new ObjectInputStream(socket.getInputStream());

            scanner = new Scanner(System.in);
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
        }
    }

    public void authenticate() {
        System.out.println("=====================Authentication page======================");
        String nationalId = getUserInput("|| Enter your national ID: ");
        String password = getUserInput("|| Enter your password: ");

        String nationalIdRegex = "^\\d{10}$";
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

        if (!nationalId.matches(nationalIdRegex)) {
            System.out.println("Invalid national ID format. It should be a 10-digit number.");
            authenticate();
            return;
        }
        if (!password.matches(passwordRegex)) {
            System.out.println(
                    "Invalid password format. It should be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one digit, and one special character.");
            authenticate();
            return;
        }

        sendPacket(new Packet(PacketType.REGULAR_AUTHENTICATION, new AuthDTO(nationalId, password), "RegularUserApp"));
        Packet<String> packet = (Packet<String>) receivePacket();
        if (packet != null && packet.getType() == PacketType.AUTH_SUCCESS) {
            System.out.println("Authentication successful.");
            this.userId = nationalId; // Assuming the user ID is the same as the national ID
            token = packet.getPayload(); // Assuming the token is sent as the payload of the AUTH_SUCCESS packet
            System.out.println("Authentication successful.");
        } else {
            System.out.println("Authentication failed. Please try again.");
            authenticate();
        }
    }

    public void getRequest() {
        System.out.println("=====================Request page======================");
        System.out.println("|| 1. View Market Status");
        System.out.println("|| 2. view Stocks");
        System.out.println("|| 3. View Transactions");
        System.out.println("|| 4. buy Stock");
        System.out.println("|| 5. sell Stock");
        System.out.println("|| 6. Portfolio");
        System.out.println("|| 7. Export Portfolio");
        System.out.println("|| 8. Change password");
        System.out.println("|| 9. View Pending Orders");
        System.out.println("|| 10. Cancel an Order");
        System.out.println("|| 11. View Wallet Balance");
        System.out.println("|| 12. Withdraw Funds");
        System.out.println("|| 13. View Stock Logs");
        System.out.println("|| 14. Logout");

        String choice = getUserInput("|| Enter your choice: ");
        try {
            int choiceNum = Integer.parseInt(choice);
            if (choiceNum < 1 || choiceNum > 14) {
                System.out.println("|| Invalid choice. Please enter a number between 1 and 14.");
                getRequest();
                return;
            }
            request = RegularRequsetType.values()[choiceNum - 1];

            switch (request) {
                case VIEW_MARKET_STATUS:
                    sendPacket(new Packet(PacketType.VIEW_MARKET_STATUS, null, userId, token));
                    response = (Packet<String>) receivePacket();
                    if (response != null && response.getPayload() instanceof String) {
                        response = (Packet<String>) response;
                        System.out.println("|| Market Status: " + response.getPayload());
                    }
                    break;

                //
                case VIEW_STOCKS:
                    sendPacket(new Packet<>(PacketType.VIEW_STOCKS, null, this.userId, token));
                    Packet<?> rawStockResponse = receivePacket();

                    if (rawStockResponse.getType() == PacketType.ERROR) {
                        System.out.println("|| Error: " + rawStockResponse.getPayload());
                    } else if (rawStockResponse.getPayload() instanceof java.util.ArrayList) {
                        @SuppressWarnings("unchecked")
                        java.util.ArrayList<common.dto.StockDTO> stocks = (java.util.ArrayList<common.dto.StockDTO>) rawStockResponse
                                .getPayload();

                        System.out
                                .println("\n|| =========================== MARKET STOCKS ===========================");
                        System.out.printf("|| %-10s | %-20s | %-12s | %-10s\n", "Symbol", "Name", "Price ($)",
                                "Quantity");
                        System.out.println("|| ---------------------------------------------------------------------");

                        if (stocks.isEmpty()) {
                            System.out.println("|| No stocks available in the market.");
                        } else {
                            for (common.dto.StockDTO stock : stocks) {
                                System.out.printf("|| %-10s | %-20s | %-12.2f | %-10d\n",
                                        stock.getSymbol(), stock.getName(), stock.getPrice(), stock.getQuantity());
                            }
                        }
                        System.out
                                .println("|| =====================================================================\n");
                    }
                    break;
                //

                //
                case VIEW_TRANSACTIONS:
                    sendPacket(new Packet<>(PacketType.VIEW_TRANSACTIONS, null, userId, token));
                    Packet<?> rawTxResponse = receivePacket();

                    if (rawTxResponse.getType() == PacketType.ERROR) {
                        System.out.println("|| Error: " + rawTxResponse.getPayload());
                    } else if (rawTxResponse.getPayload() instanceof java.util.ArrayList) {
                        @SuppressWarnings("unchecked")
                        java.util.ArrayList<common.dto.TransactionDTO> transactions = (java.util.ArrayList<common.dto.TransactionDTO>) rawTxResponse
                                .getPayload();

                        System.out.println(
                                "\n|| ============================== TRANSACTION HISTORY ==============================");
                        System.out.printf("|| %-20s | %-6s | %-10s | %-10s | %-12s\n", "Date & Time", "Type", "Symbol",
                                "Quantity", "Price ($)");
                        System.out.println(
                                "|| ---------------------------------------------------------------------------------");

                        if (transactions.isEmpty()) {
                            System.out.println("|| No transactions found in your history.");
                        } else {
                            for (common.dto.TransactionDTO tx : transactions) {
                                System.out.printf("|| %-20s | %-6s | %-10s | %-10d | %-12.2f\n",
                                        tx.getTimestamp(), tx.getType(), tx.getStockSymbol(), tx.getQuantity(),
                                        tx.getPrice());
                            }
                        }
                        System.out.println(
                                "|| =================================================================================\n");
                    }
                    break;

                //

                case BUY_STOCK:
                    String stockSymbol = getUserInput("Enter stock symbol to buy: ");
                    int quantity = Integer.parseInt(getUserInput("Enter quantity to buy: "));
                    BigDecimal price = new BigDecimal(getUserInput("|| Enter your proposed price ($): "));
                    sendPacket(new Packet(PacketType.BUY_STOCK, new BuySellDTO(stockSymbol, quantity, price), userId,
                            token));
                    response = (Packet<String>) receivePacket();
                    System.out.println(response.getPayload());
                    break;

                case SELL_STOCK:
                    String sellStockSymbol = getUserInput("|| Enter stock symbol to sell: ");
                    int sellQuantity = Integer.parseInt(getUserInput("|| Enter quantity to sell: "));
                    BigDecimal sellPrice = new BigDecimal(getUserInput("|| Enter your proposed price ($): "));
                    sendPacket(new Packet(PacketType.SELL_STOCK,
                            new BuySellDTO(sellStockSymbol, sellQuantity, sellPrice), userId,
                            token));
                    response = receivePacket();
                    if (response != null && response.getPayload() instanceof String) {
                        response = (Packet<String>) response;
                        System.out.println("|| " + response.getPayload());
                    } else {
                        System.out.println("|| Received no response or unexpected form server");
                    }
                    break;

                case PORTFOLIO:
                    sendPacket(new Packet<>(PacketType.PORTFOLIO, null, userId, token));
                    Packet<?> rawPortfolioResponse = receivePacket();

                    if (rawPortfolioResponse.getType() == PacketType.ERROR) {
                        System.out.println("|| Error: " + rawPortfolioResponse.getPayload());
                    } else if (rawPortfolioResponse.getPayload() instanceof java.util.ArrayList) {
                        @SuppressWarnings("unchecked")
                        java.util.ArrayList<common.dto.PortfolioDTO> portfolio = (java.util.ArrayList<common.dto.PortfolioDTO>) rawPortfolioResponse
                                .getPayload();

                        System.out.println(
                                "\n|| ================================= YOUR PORTFOLIO =================================");
                        System.out.printf("|| %-10s | %-15s | %-10s | %-12s | %-12s\n", "Symbol", "Name", "Quantity",
                                "Price ($)", "Total ($)");
                        System.out.println(
                                "|| ----------------------------------------------------------------------------------");

                        if (portfolio.isEmpty()) {
                            System.out.println("|| Your portfolio is empty.");
                        } else {
                            double grandTotal = 0.0;
                            for (common.dto.PortfolioDTO item : portfolio) {
                                double totalValue = item.getTotalValue();
                                grandTotal += totalValue;
                                System.out.printf("|| %-10s | %-15s | %-10d | %-12.2f | %-12.2f\n",
                                        item.getStockSymbol(), item.getStockName(), item.getQuantity(),
                                        item.getCurrentPrice(), totalValue);
                            }
                            System.out.println(
                                    "|| ----------------------------------------------------------------------------------");
                            System.out.printf("|| GRAND TOTAL: $%.2f\n", grandTotal);
                        }
                        System.out.println(
                                "|| ==================================================================================\n");
                    }
                    break;

                case EXPORT_PORTFOLIO:
                    sendPacket(new Packet<>(PacketType.EXPORT_PORTFOLIO, null, userId, token));
                    Packet<?> rawExportResponse = receivePacket();

                    if (rawExportResponse.getType() == PacketType.ERROR) {
                        System.out.println("|| Error: " + rawExportResponse.getPayload());
                    } else if (rawExportResponse.getPayload() instanceof java.util.ArrayList) {
                        @SuppressWarnings("unchecked")
                        java.util.ArrayList<common.dto.PortfolioDTO> portfolioToExport = (java.util.ArrayList<common.dto.PortfolioDTO>) rawExportResponse
                                .getPayload();

                        if (portfolioToExport.isEmpty()) {
                            System.out.println("|| Your portfolio is empty. Nothing to export.");
                        } else {
                            // ساخت فایل CSV (مخفف Comma-Separated Values) که در اکسل باز می‌شود
                            String fileName = "portfolio_export_" + userId + ".csv";
                            try (java.io.PrintWriter writer = new java.io.PrintWriter(fileName)) {

                                // نوشتن تیترهای فایل اکسل
                                writer.println("Symbol,Name,Quantity,Current Price($),Total Value($)");

                                double grandTotal = 0.0;
                                for (common.dto.PortfolioDTO item : portfolioToExport) {
                                    writer.println(item.getStockSymbol() + "," +
                                            item.getStockName() + "," +
                                            item.getQuantity() + "," +
                                            item.getCurrentPrice() + "," +
                                            item.getTotalValue());
                                    grandTotal += item.getTotalValue();
                                }
                                writer.println(",,,,"); // چند ستون خالی برای زیبایی
                                writer.println("GRAND TOTAL,,,," + grandTotal);

                                System.out.println("|| Portfolio exported successfully!");
                                System.out.println("|| File saved as: " + fileName + " in your project directory.");
                            } catch (java.io.IOException e) {
                                System.out.println("|| Error saving the file: " + e.getMessage());
                            }
                        }
                    }
                    break;

                case CHANGE_PASSWORD:
                    String oldPassword = getUserInput("Enter old password: ");
                    String newPassword = getUserInput("Enter new password: ");
                    sendPacket(new Packet(PacketType.CHANGE_PASSWORD, new ChangePasswordDTO(oldPassword, newPassword),
                            userId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| " + response.getPayload());
                    break;
                //
                case VIEW_ORDERS:
                    sendPacket(new Packet<>(PacketType.VIEW_ORDERS, null, userId, token));
                    Packet<?> rawOrdersResponse = receivePacket();

                    if (rawOrdersResponse.getType() == PacketType.ERROR) {
                        System.out.println("|| Error: " + rawOrdersResponse.getPayload());
                    } else if (rawOrdersResponse.getPayload() instanceof java.util.ArrayList) {
                        @SuppressWarnings("unchecked")
                        java.util.ArrayList<common.dto.OrderDTO> orders = (java.util.ArrayList<common.dto.OrderDTO>) rawOrdersResponse
                                .getPayload();

                        System.out.println(
                                "\n|| ============================== PENDING ORDERS ==============================");
                        System.out.printf("|| %-10s | %-6s | %-10s | %-10s | %-12s | %-20s\n", "Order ID", "Type",
                                "Symbol", "Quantity", "Price ($)", "Timestamp");
                        System.out.println(
                                "|| --------------------------------------------------------------------------------------");

                        if (orders.isEmpty()) {
                            System.out.println("|| You have no pending orders.");
                        } else {
                            for (common.dto.OrderDTO order : orders) {
                                System.out.printf("|| %-10d | %-6s | %-10s | %-10d | %-12.2f | %-20s\n",
                                        order.getId(), order.getType(), order.getStockSymbol(), order.getQuantity(),
                                        order.getPrice(), order.getTimestamp());
                            }
                        }
                        System.out.println(
                                "|| ======================================================================================\n");
                    }
                    break;

                case CANCEL_ORDER:
                    String orderIdInput = getUserInput("|| Enter the Order ID you want to cancel: ");
                    try {
                        int orderId = Integer.parseInt(orderIdInput);
                        // استفاده از DTO مخصوص لغو سفارش که در بخش قبلی ساختیم
                        sendPacket(new Packet<>(PacketType.CANCEL_ORDER, new common.dto.CancelOrderDTO(orderId), userId,
                                token));

                        response = receivePacket();
                        if (response != null && response.getPayload() instanceof String) {
                            System.out.println("|| " + response.getPayload());
                        } else {
                            System.out.println("|| Error: Received unexpected response from server.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("|| Invalid Order ID. Please enter a valid number.");
                    }
                    break;
                //
                //
                case VIEW_BALANCE:
                    sendPacket(new Packet<>(PacketType.VIEW_BALANCE, null, userId, token));
                    response = receivePacket();
                    if (response != null)
                        System.out.println("|| Current Wallet Balance: $" + response.getPayload());
                    break;

                case WITHDRAW_FUNDS:
                    try {
                        BigDecimal withdrawAmount = new BigDecimal(getUserInput("|| Enter amount to withdraw ($): "));
                        sendPacket(new Packet<>(PacketType.WITHDRAW_FUNDS,
                                new common.dto.FinancialDTO(userId, withdrawAmount), userId, token));
                        response = receivePacket();
                        System.out.println("|| " + response.getPayload());
                    } catch (NumberFormatException e) {
                        System.out.println("|| Invalid amount format.");
                    }
                    break;
                //
                case VIEW_STOCK_LOGS:
                    exportPortfolioData();
                    break;
                case LOGOUT:
                    sendPacket(new Packet(PacketType.LOGOUT, null, userId, token));
                    response = receivePacket();
                    if (response != null && response.getPayload() instanceof String) {
                        response = (Packet<String>) response;
                        System.out.println(response.getPayload());
                    } else {
                        System.out.println("|| Recived no response or unexpected form server");
                    }
                    break;

                default:
                    break;
            }
        } catch (NumberFormatException e) {
            System.out.println("|| Invalid input. Please enter a number between 1 and 14.");
            getRequest();
            return;
        }

        if (request != RegularRequsetType.LOGOUT) {
            getRequest();
            return;
        } else {
            System.out.println("|| The program terminated");
            try {
                if (socket != null && !socket.isClosed())
                    socket.close();
                if (scanner != null)
                    scanner.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String getUserInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    public void sendPacket(Packet<?> packet) {
        try {
            out.writeObject(packet);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Packet<?> receivePacket() {
        try {
            return (Packet<?>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void exportPortfolioData() {
        // ۱. دریافت لیست پورتفوی از سرور
        sendPacket(new Packet<>(PacketType.EXPORT_PORTFOLIO, null, this.userId, token));
        Packet<?> response = receivePacket();

        if (response.getType() == PacketType.ERROR) {
            System.out.println("|| Error fetching portfolio: " + response.getPayload());
            return;
        }

        if (!(response.getPayload() instanceof java.util.ArrayList)) {
            System.out.println("|| Error: Unexpected response format from server.");
            return;
        }

        @SuppressWarnings("unchecked")
        java.util.ArrayList<common.dto.PortfolioDTO> portfolio = (java.util.ArrayList<common.dto.PortfolioDTO>) response
                .getPayload();

        if (portfolio.isEmpty()) {
            System.out.println("|| Your portfolio is empty. Nothing to export.");
            return;
        }

        // ۲. انتخاب فرمت توسط کاربر
        System.out.println("|| Select Export Format:");
        System.out.println("|| 1. CSV (Excel Supported)");
        System.out.println("|| 2. JSON");
        String formatChoice = getUserInput("|| Enter your choice (1 or 2): ");

        if (!formatChoice.equals("1") && !formatChoice.equals("2")) {
            System.out.println("|| Invalid choice. Operation cancelled.");
            return;
        }
        boolean isJson = formatChoice.equals("2");

        // ۳. دریافت مسیر و ایجاد ایمن پوشه‌ها
        String dirPath = getUserInput(
                "|| Enter the directory path to save the file (e.g., C:\\exports or /home/user/exports): ");
        java.io.File dir = new java.io.File(dirPath);

        if (!dir.exists()) {
            System.out.println("|| Directory does not exist. Attempting to create it...");
            if (!dir.mkdirs()) {
                System.out.println(
                        "|| Error: Could not create directory. Please check your path format and write permissions.");
                return;
            }
        }

        String fileName = isJson ? "portfolio_export_" + this.userId + ".json"
                : "portfolio_export_" + this.userId + ".csv";
        java.io.File file = new java.io.File(dir, fileName);

        // ۴. استریم امن برای نوشتن داده‌ها
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(file))) {
            if (isJson) {
                writer.println("[");
                for (int i = 0; i < portfolio.size(); i++) {
                    common.dto.PortfolioDTO p = portfolio.get(i);
                    writer.println("  {");
                    writer.println("    \"symbol\": \"" + p.getStockSymbol() + "\",");
                    writer.println("    \"name\": \"" + p.getStockName() + "\",");
                    writer.println("    \"quantity\": " + p.getQuantity() + ",");
                    writer.println("    \"currentPrice\": " + p.getCurrentPrice() + ",");
                    writer.println("    \"totalValue\": " + p.getTotalValue());
                    writer.print("  }");
                    if (i < portfolio.size() - 1) {
                        writer.println(",");
                    } else {
                        writer.println();
                    }
                }
                writer.println("]");
            } else {
                writer.println("Symbol,Name,Quantity,Current Price($),Total Value($)");
                double grandTotal = 0;
                for (common.dto.PortfolioDTO p : portfolio) {
                    writer.println(p.getStockSymbol() + "," + p.getStockName() + "," + p.getQuantity() + ","
                            + p.getCurrentPrice() + "," + p.getTotalValue());
                    grandTotal += p.getTotalValue();
                }
                writer.println(",,,,");
                writer.println("GRAND TOTAL,,,," + grandTotal);
            }
            System.out.println("|| Success! Portfolio successfully saved at: " + file.getAbsolutePath());
        } catch (java.io.IOException e) {
            System.out.println("|| CRASH PREVENTED: Error writing to file: " + e.getMessage());
            System.out.println(
                    "|| Hint: Make sure the file is not currently open in another program and you have write access.");
        }
    }

}