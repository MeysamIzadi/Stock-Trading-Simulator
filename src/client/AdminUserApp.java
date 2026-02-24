package client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.net.Socket;
import java.util.Scanner;

import javax.naming.AuthenticationNotSupportedException;

import common.AdminRequsetType;
import common.Packet;
import common.PacketType;
import common.dto.AddBrokerDTO;
import common.dto.AddStockDTO;
import common.dto.AuthDTO;
import common.dto.RemoveStockDTO;
import common.dto.UpdateBrokerDTO;
import common.dto.UpdateStockDTO;

public class AdminUserApp {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Scanner scanner;
    private AdminRequsetType request;
    private String adminId; // store admin id after authentication
    private String token; // store token after authentication

    public AdminUserApp() {
        try {
            socket = new Socket("localhost", 12345);

            // مهم: همیشه اول OutputStream را بسازید و flush کنید
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();

            // سپس InputStream را بسازید تا از Deadlock جلوگیری شود
            in = new ObjectInputStream(socket.getInputStream());

            scanner = new Scanner(System.in);
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
        }
    }

    public void authenticateAdmin() {
        // get national-id adn password from user input and send it to server
        // check username and pass with regex, pass should contain at least 8
        // characters, at least one uppercase letter, at least one lowercase letter, at
        // least one digit and at least one special character
        // national-id should be 10 digits

        System.out.println("=====================Admin Authentication======================");
        String nationalId = getUserInput("|| Enter national ID: ");
        String password = getUserInput("|| Enter password: ");

        String nationalIdRegex = "^\\d{10}$";
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

        if (!nationalId.matches(nationalIdRegex)) {
            System.out.println("Invalid national ID. Must be 10 digits.");
            authenticateAdmin(); // ask for input again
            return;
        }

        if (!password.matches(passwordRegex)) {
            System.out.println(
                    "Invalid password. Must contain at least 8 characters, uppercase, lowercase, digit, and special character.");
            authenticateAdmin(); // ask for input again
            return;
        }

        sendPacket(new Packet<AuthDTO>(PacketType.ADMIN_AUTH, new AuthDTO(nationalId, password), "AdminApp"));
        Packet<String> packet = (Packet<String>) receivePacket();
        if (packet != null && packet.getType() == PacketType.AUTH_SUCCESS) {
            System.out.println("Authentication successful.");
            this.adminId = nationalId;
            this.token = packet.getPayload();
            getRequest(); // proceed to get request from admin
        } else {
            System.out.println("Authentication failed.");
            authenticateAdmin(); // ask for input again
            return;
        }
    }

    public void getRequest() {
        String brokerId;
        String brokerName;
        String brokerLastName;
        String brokerPassword;
        String postId;
        Packet<String> response;

        System.out.println("=====================Admin Requests======================");
        System.out.println("|| 1.  Open Market");
        System.out.println("|| 2.  Close Market");
        System.out.println("|| 3.  Add Broker User");
        System.out.println("|| 4.  Remove Broker User");
        System.out.println("|| 5.  Update Broker User");
        System.out.println("|| 6.  View Users");
        System.out.println("|| 7.  Add Stock");
        System.out.println("|| 8.  Remove Stock");
        System.out.println("|| 9.  Update Stock");
        System.out.println("|| 10. View Stocks");
        System.out.println("|| 11. View Transactions");
        System.out.println("|| 12. View Market Status");
        System.out.println("|| 13. Export Stocks Data (CSV/JSON)");
        System.out.println("|| 14. Logout");

        String choice = getUserInput("|| Enter your choice: ");
        try {
            int choiceInt = Integer.parseInt(choice);
            if (choiceInt < 1 || choiceInt > 14) {
                throw new NumberFormatException();
            }
            request = AdminRequsetType.values()[choiceInt - 1];
            // send request to server
            switch (request) {
                case OPEN_MARKET:
                    sendPacket(new Packet<>(PacketType.OPEN_MARKET, null, this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;

                case CLOSE_MARKET:
                    sendPacket(new Packet(PacketType.CLOSE_MARKET, null, this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;
                case ADD_BROKER_USER:
                    // get broker user info from admin and send it to server
                    while (true) {
                        brokerId = getUserInput("|| Enter broker ID (10 digits): ");
                        if (!brokerId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid broker ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        brokerName = getUserInput("|| Enter broker name: ");
                        if (brokerName.trim().isEmpty()) {
                            System.out.println("|| Broker name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        brokerLastName = getUserInput("|| Enter broker last name: ");
                        if (brokerLastName.trim().isEmpty()) {
                            System.out.println("|| Broker last name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        postId = getUserInput("|| Enter post ID (10 digits): ");
                        if (!postId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid post ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        brokerPassword = getUserInput("|| Enter broker password: ");
                        if (!brokerPassword
                                .matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
                            System.out.println(
                                    "|| Invalid password. Must contain at least 8 characters, uppercase, lowercase, digit, and special character.");
                            continue;
                        }
                        break;
                    }
                    sendPacket(new Packet<AddBrokerDTO>(PacketType.ADD_BROKER_USER,
                            new AddBrokerDTO(brokerId, brokerName, brokerLastName, brokerPassword, postId),
                            this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;
                case REMOVE_BROKER_USER:
                    // get broker id from admin and send it to server
                    while (true) {
                        brokerId = getUserInput("|| Enter broker ID to remove (10 digits): ");
                        if (!brokerId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid broker ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    sendPacket(new Packet<>(PacketType.REMOVE_BROKER_USER, brokerId, this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;

                case UPDATE_BROKER_USER:
                    // get broker user info from admin and send it to server
                    while (true) {
                        brokerId = getUserInput("|| Enter broker ID to update (10 digits): ");
                        if (!brokerId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid broker ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        brokerName = getUserInput("|| Enter new broker name: ");
                        if (brokerName.trim().isEmpty()) {
                            System.out.println("|| Broker name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        brokerLastName = getUserInput("|| Enter new broker last name: ");
                        if (brokerLastName.trim().isEmpty()) {
                            System.out.println("|| Broker last name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        postId = getUserInput("|| Enter new post ID (10 digits): ");
                        if (!postId.matches("^\\d{10}$")) {
                            System.out.println("|| Invalid post ID. Must be 10 digits.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        brokerPassword = getUserInput("|| Enter new broker password: ");
                        if (!brokerPassword
                                .matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")) {
                            System.out.println(
                                    "|| Invalid password. Must contain at least 8 characters, uppercase, lowercase, digit, and special character.");
                            continue;
                        }
                        break;
                    }
                    sendPacket(new Packet<UpdateBrokerDTO>(PacketType.UPDATE_BROKER_USER,
                            new UpdateBrokerDTO(brokerId, brokerName, brokerLastName, brokerPassword, postId),
                            this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;
                // ---
                case VIEW_USERS:
                    sendPacket(new Packet<>(PacketType.VIEW_USERS, null, this.adminId, token));
                    Packet<?> rawResponse = receivePacket(); // اول پکت را می‌گیریم

                    // چک می‌کنیم اروری رخ ندادته باشد
                    if (rawResponse.getType() == PacketType.ERROR) {
                        System.out.println("|| Error: " + rawResponse.getPayload());
                    }
                    // چک می‌کنیم که دیتا واقعاً لیستی از کاربرها باشد
                    else if (rawResponse.getPayload() instanceof java.util.ArrayList) {
                        @SuppressWarnings("unchecked")
                        java.util.ArrayList<common.dto.UserDTO> users = (java.util.ArrayList<common.dto.UserDTO>) rawResponse
                                .getPayload();

                        System.out.println("\n|| =========================== SYSTEM USERS ===========================");
                        System.out.printf("|| %-12s | %-12s | %-15s | %-10s | %-8s\n", "National ID", "Name",
                                "Last Name", "Role", "Status");
                        System.out.println("|| --------------------------------------------------------------------");

                        if (users.isEmpty()) {
                            System.out.println("|| No users found.");
                        } else {
                            for (common.dto.UserDTO user : users) {
                                String status = user.isBanned() ? "BANNED" : "ACTIVE";
                                System.out.printf("|| %-12s | %-12s | %-15s | %-10s | %-8s\n",
                                        user.getNationalId(), user.getName(), user.getLastName(), user.getRole(),
                                        status);
                            }
                        }
                        System.out.println("|| ====================================================================\n");
                    }
                    break;
                // ---
                case ADD_STOCK:
                    String stockName;
                    String StockSymbol;
                    BigDecimal stockPrice;
                    String StockQuantity;
                    while (true) {
                        stockName = getUserInput("|| Enter stock name: ");
                        if (stockName.trim().isEmpty()) {
                            System.out.println("|| Stock name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        StockSymbol = getUserInput("|| Enter stock symbol: ");
                        if (StockSymbol.trim().isEmpty()) {
                            System.out.println("|| Stock symbol cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        String priceInput = getUserInput("|| Enter stock price: ");
                        try {
                            stockPrice = new BigDecimal(priceInput);
                            if (stockPrice.compareTo(BigDecimal.ZERO) <= 0) {
                                System.out.println("|| Stock price must be greater than zero.");
                                continue;
                            }
                            break;
                        } catch (NumberFormatException e) {
                            System.out.println("|| Invalid stock price. Please enter a valid number.");
                        }
                    }
                    while (true) {
                        StockQuantity = getUserInput("|| Enter stock quantity: ");
                        try {
                            int quantity = Integer.parseInt(StockQuantity);
                            if (quantity <= 0) {
                                System.out.println("|| Stock quantity must be greater than zero.");
                                continue;
                            }
                            break;
                        } catch (NumberFormatException e) {
                            System.out.println("|| Invalid stock quantity. Please enter a valid integer.");
                        }
                    }
                    int purchaseLimit;
                    while (true) {
                        purchaseLimit = Integer.parseInt(getUserInput("|| Enter purchase limit for this stock: "));
                        if (purchaseLimit <= 0) {
                            System.out.println("|| Purchase limit must be greater than zero.");
                            continue;
                        }
                        break;
                    }
                    sendPacket(new Packet<>(PacketType.ADD_STOCK,
                            new AddStockDTO(stockName, StockSymbol, stockPrice, StockQuantity, purchaseLimit),
                            this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload()); // it can be change with a
                                                                                             // query of data
                    break;
                case REMOVE_STOCK:
                    String stockSymbolToRemove;
                    while (true) {
                        stockSymbolToRemove = getUserInput("|| Enter stock symbol to remove: ");
                        if (stockSymbolToRemove.trim().isEmpty()) {
                            System.out.println("|| Stock symbol cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    sendPacket(new Packet<>(PacketType.REMOVE_STOCK, new RemoveStockDTO(stockSymbolToRemove),
                            this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;
                case UPDATE_STOCK:
                    String stockSymbol;
                    String newStockName;
                    String newStockQuantity;
                    BigDecimal newStockPrice;
                    int quantity;
                    while (true) {
                        stockSymbol = getUserInput("|| Enter stock symbol for update: ");
                        if (stockSymbol.trim().isEmpty()) {
                            System.out.println("|| Stock symbol cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        newStockName = getUserInput("|| Enter new stock name: ");
                        if (newStockName.trim().isEmpty()) {
                            System.out.println("|| New stock name cannot be empty.");
                            continue;
                        }
                        break;
                    }
                    while (true) {
                        String priceInput = getUserInput("|| Enter new stock price: ");
                        try {
                            newStockPrice = new BigDecimal(priceInput);
                            if (newStockPrice.compareTo(BigDecimal.ZERO) <= 0) {
                                System.out.println("|| New stock price must be greater than zero.");
                                continue;
                            }
                            break;
                        } catch (NumberFormatException e) {
                            System.out.println("|| Invalid new stock price. Please enter a valid number.");
                        }
                    }
                    while (true) {
                        newStockQuantity = getUserInput("|| Enter new stock quantity: ");
                        try {
                            quantity = Integer.parseInt(newStockQuantity);
                            if (quantity <= 0) {
                                System.out.println("|| New stock quantity must be greater than zero.");
                                continue;
                            }
                            break;
                        } catch (NumberFormatException e) {
                            System.out.println("|| Invalid new stock quantity. Please enter a valid integer.");
                        }
                    }
                    sendPacket(new Packet<>(PacketType.UPDATE_STOCK,
                            new UpdateStockDTO(stockSymbol, newStockName, newStockPrice, quantity),
                            this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;

                //
                case VIEW_STOCKS:
                    sendPacket(new Packet<>(PacketType.VIEW_STOCKS, null, this.adminId, token));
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
                case VIEW_TRANSACTIONS:
                    // تغییر مهم: ارسال پکت مخصوص ادمین
                    sendPacket(new Packet<>(PacketType.ADMIN_VIEW_TRANSACTIONS, null, this.adminId, token));
                    Packet<?> rawTxResponse = receivePacket();

                    if (rawTxResponse.getType() == PacketType.ERROR) {
                        System.out.println("|| Error: " + rawTxResponse.getPayload());
                    } else if (rawTxResponse.getPayload() instanceof java.util.ArrayList) {
                        @SuppressWarnings("unchecked")
                        java.util.ArrayList<common.dto.AdminTransactionDTO> transactions = (java.util.ArrayList<common.dto.AdminTransactionDTO>) rawTxResponse
                                .getPayload();

                        System.out.println(
                                "\n|| ===================================== ALL SYSTEM TRANSACTIONS =====================================");
                        System.out.printf("|| %-20s | %-12s | %-6s | %-10s | %-10s | %-12s\n", "Date & Time", "User ID",
                                "Type", "Symbol", "Quantity", "Price ($)");
                        System.out.println(
                                "|| ---------------------------------------------------------------------------------------------------");

                        if (transactions.isEmpty()) {
                            System.out.println("|| No transactions have occurred in the market yet.");
                        } else {
                            for (common.dto.AdminTransactionDTO tx : transactions) {
                                System.out.printf("|| %-20s | %-12s | %-6s | %-10s | %-10d | %-12.2f\n",
                                        tx.getTimestamp(), tx.getUserId(), tx.getType(), tx.getStockSymbol(),
                                        tx.getQuantity(), tx.getPrice());
                            }
                        }
                        System.out.println(
                                "|| ===================================================================================================\n");
                    } else {
                        System.out.println("|| Server response: " + rawTxResponse.getPayload());
                    }
                    break; // پایان کیس مربوط به مشاهده تراکنش‌ها
                case VIEW_MARKET_STATUS:
                    sendPacket(new Packet<>(PacketType.VIEW_MARKET_STATUS, null, this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;
                case GET_STOCK_LOGS:
                    exportStocksData();
                    break;
                case LOGOUT:
                    sendPacket(new Packet<>(PacketType.LOGOUT, null, this.adminId, token));
                    response = (Packet<String>) receivePacket();
                    System.out.println("|| Response from server: " + response.getPayload());
                    break;
                default:
                    break;
            }
        } catch (NumberFormatException e) {
            System.out.println("|| Invalid choice. Please enter a number between 1 and 12.");
            getRequest(); // ask for input again
            return;
        }

        if (request != AdminRequsetType.LOGOUT) {
            getRequest();
            return;
        } else {
            System.out.println("|| Logged out successfully.");
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String getUserInput(String prompt) {
        System.out.printf("%-25s", prompt);
        String input = scanner.nextLine();
        return input;

    }

    public void sendToServer(String nationalId, String password) {
        // create a packet and send it to server
        Packet<String> packet = new Packet<>(PacketType.ADMIN_AUTH, nationalId + ":" + password, "AdminUserApp");
        // send packet to server
        sendPacket(packet);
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

    private void exportStocksData() {
        // ۱. دریافت لیست سهام‌ها از سرور
        sendPacket(new Packet<>(PacketType.VIEW_STOCKS, null, this.adminId, token));
        Packet<?> response = receivePacket();

        if (response.getType() == PacketType.ERROR) {
            System.out.println("|| Error fetching stocks: " + response.getPayload());
            return;
        }

        if (!(response.getPayload() instanceof java.util.ArrayList)) {
            System.out.println("|| Error: Unexpected response format from server.");
            return;
        }

        @SuppressWarnings("unchecked")
        java.util.ArrayList<common.dto.StockDTO> stocks = (java.util.ArrayList<common.dto.StockDTO>) response
                .getPayload();

        if (stocks.isEmpty()) {
            System.out.println("|| No stocks available in the market to export.");
            return;
        }

        // ۲. پرسش از کاربر برای نوع فرمت
        System.out.println("|| Select Export Format:");
        System.out.println("|| 1. CSV (Excel Supported)");
        System.out.println("|| 2. JSON");
        String formatChoice = getUserInput("|| Enter your choice (1 or 2): ");

        if (!formatChoice.equals("1") && !formatChoice.equals("2")) {
            System.out.println("|| Invalid choice. Operation cancelled.");
            return;
        }
        boolean isJson = formatChoice.equals("2");

        // ۳. پرسش برای مسیر ذخیره‌سازی و مدیریت خودکار تفاوت‌های ویندوز/لینوکس
        String dirPath = getUserInput(
                "|| Enter the directory path to save the file (e.g., C:\\exports or /home/user/exports): ");
        java.io.File dir = new java.io.File(dirPath);

        if (!dir.exists()) {
            System.out.println("|| Directory does not exist. Attempting to create it...");
            if (!dir.mkdirs()) { // ساخت پوشه‌های تو در تو در صورت نیاز
                System.out.println(
                        "|| Error: Could not create directory. Please check your path format and write permissions.");
                return;
            }
        }

        String fileName = isJson ? "stocks_export.json" : "stocks_export.csv";
        java.io.File file = new java.io.File(dir, fileName);

        // ۴. ایجاد فایل با مدیریت امن استریم‌ها (try-with-resources)
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(file))) {
            if (isJson) {
                // ساختار دستی و ایمن JSON
                writer.println("[");
                for (int i = 0; i < stocks.size(); i++) {
                    common.dto.StockDTO s = stocks.get(i);
                    writer.println("  {");
                    writer.println("    \"symbol\": \"" + s.getSymbol() + "\",");
                    writer.println("    \"name\": \"" + s.getName() + "\",");
                    writer.println("    \"price\": " + s.getPrice() + ",");
                    writer.println("    \"quantity\": " + s.getQuantity());
                    writer.print("  }");
                    if (i < stocks.size() - 1) {
                        writer.println(",");
                    } else {
                        writer.println();
                    }
                }
                writer.println("]");
            } else {
                // ساختار استاندارد CSV
                writer.println("Symbol,Name,Price,Quantity");
                for (common.dto.StockDTO s : stocks) {
                    writer.println(s.getSymbol() + "," + s.getName() + "," + s.getPrice() + "," + s.getQuantity());
                }
            }
            System.out.println("|| Success! File successfully saved at: " + file.getAbsolutePath());
        } catch (java.io.IOException e) {
            System.out.println("|| CRASH PREVENTED: Error writing to file: " + e.getMessage());
            System.out.println(
                    "|| Hint: Make sure the file is not currently open in another program and you have write access.");
        }
    }
}