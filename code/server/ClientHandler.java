package server;

import common.Packet;
import common.PacketType;
import client.CommandComponents;

import domain.asset.Stock;
import domain.market.Market;
import domain.market.OrderBook;
import domain.order.Order;
import domain.order.OrderType;
import domain.order.Transaction;
import domain.user.*;

import java.io.*;
import java.math.BigDecimal;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ClientHandler implements Runnable {

    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private User loggedUser;
    private int failedLoginAttempts = 0;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            FileLogger.getInstance().log("INFO", "GUEST",
                    "New connection from: " + socket.getInetAddress());
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            while (true) {
                Packet<?> packet = (Packet<?>) in.readObject();
                handlePacket(packet);
            }
        } catch (EOFException e) {
            FileLogger.getInstance().log("INFO", (loggedUser != null ? loggedUser.getId() : "GUEST"),
                    "Client disconnected gracefully.");
        } catch (Exception e) {
            FileLogger.getInstance().log("ERROR", (loggedUser != null ? loggedUser.getId() : "GUEST"),
                    "Connection crashed: " + e.getMessage());
        } finally {
            close();
        }
    }

    @SuppressWarnings("unchecked")
    private void handlePacket(Packet<?> packet) {
        try {
            switch (packet.getType()) {
                case LOGIN_REQ:
                    handleLogin((Packet<Map<CommandComponents, String>>) packet);
                    break;
                case CHANGE_PASS:
                    handleChangePass((Packet<Map<CommandComponents, String>>) packet);
                    break;
                case ADD_REGULAR_USER_REQ:
                    handleAddRegularUser((Packet<Map<CommandComponents, String>>) packet);
                    break;
                case CHANGE_USERNAME:
                    handleChangeUsername((Packet<Map<CommandComponents, String>>) packet);
                    break;
                case CHANGE_NAME:
                    handleChangeName((Packet<Map<CommandComponents, String>>) packet);
                    break;
                case BAN:
                    handleBan((Packet<Map<CommandComponents, String>>) packet);
                    break;
                case UNBAN:
                    handleUnban((Packet<Map<CommandComponents, String>>) packet);
                    break;
                case BUY_REQ:
                    handleBuy((Packet<Map<CommandComponents, String>>) packet);
                    break;
                case SELL_REQ:
                    handleSell((Packet<Map<CommandComponents, String>>) packet);
                    break;
                case VIEW_PORTFOLIO_REQ:
                    handleViewPortfolio();
                    break;
                case VIEW_MARKET_REQ:
                    handleViewMarket((Packet<Map<String, String>>) packet); // Admin's market commands
                    break;
                case HISTORY_REQ:
                    handleHistory();
                    break;
                default:
                    sendError("Unknown request type");
            }
        } catch (Exception e) {
            sendError("Server error: " + e.getMessage());
        }
    }

    // ================= LOGIN =================
    private void handleLogin(Packet<Map<CommandComponents, String>> packet) {
        Map<CommandComponents, String> map = packet.getPayload();
        String id = map.get(CommandComponents.ID) != null ? map.get(CommandComponents.ID) : map.get(CommandComponents.USERNAME);
        String pass = map.get(CommandComponents.PASS);
        User user = UserRepository.findById(id);

        if (id == null || pass == null) {
            sendPacket(new Packet<>(PacketType.LOGIN_RES, null, packet.getSender()));
            return;
        }

        // Check if user is banned
        if (user instanceof RegularUser && ((RegularUser) user).isBanned()) {
            sendError("Your account is banned. Contact broker.");
            return;
        }

        // Authenticate
        user = UserRepository.findByIdAndPass(id, pass);

        if (user != null) {
            loggedUser = user;
            failedLoginAttempts = 0;
            FileLogger.getInstance().log("INFO", user.getId(), "Successful login.");
            sendPacket(new Packet<>(PacketType.LOGIN_RES, user, id));
        } else {
            failedLoginAttempts++;
            FileLogger.getInstance().log("WARN", "GUEST",
                    "Failed login attempt #" + failedLoginAttempts + " for ID: " + id);
            if (failedLoginAttempts >= 5) {
                sendError("Too many failed attempts. Disconnecting.");
                close();
            } else {
                sendPacket(new Packet<>(PacketType.LOGIN_RES, null, id));
            }
        }
    }

    // ================= CHANGE PASSWORD =================
    private void handleChangePass(Packet<Map<CommandComponents, String>> packet) {
        if (!checkLoggedIn()) return;

        Map<CommandComponents, String> map = packet.getPayload();
        String currentPass = map.get(CommandComponents.PASS);
        String newPass = map.get(CommandComponents.NEW_PASS);

        if (!loggedUser.getPass().equals(currentPass)) {
            sendError("Current password is incorrect");
            return;
        }

        try {
            loggedUser.setPass(newPass); // will validate format
            UserRepository.updateUser(loggedUser);
            sendPacket(new Packet<>(PacketType.CHANGE_PASS_RES, "Password changed successfully", loggedUser.getId()));
        } catch (IllegalArgumentException e) {
            sendError(e.getMessage());
        }
    }

    // ================= ADD REGULAR USER (Broker only) =================
    private void handleAddRegularUser(Packet<Map<CommandComponents, String>> packet) {
        if (!checkBroker()) return;

        Map<CommandComponents, String> map = packet.getPayload();
        String name = map.get(CommandComponents.NAME);
        String lastname = map.get(CommandComponents.LASTNAME);
        String id = map.get(CommandComponents.ID);
        String pass = "Temp@123"; // default temporary password, could be generated
        String postId = map.get(CommandComponents.POST_ID);
        String address = map.get(CommandComponents.ADDRESS);
        String balanceStr = map.get(CommandComponents.BALANCE);
        BigDecimal balance = balanceStr != null ? new BigDecimal(balanceStr) : BigDecimal.ZERO;

        try {
            // Use broker's method to create user (includes validation)
            BrokerUser broker = (BrokerUser) loggedUser;
            RegularUser newUser = broker.addRegularUser(name, lastname, id, pass, postId, address, balance);
            UserRepository.addUser(newUser);
            sendPacket(new Packet<>(PacketType.ADD_REGULAR_USER_RES, "User created successfully with ID: " + id, broker.getId()));
        } catch (IllegalArgumentException e) {
            sendError(e.getMessage());
        }
    }

    // ================= CHANGE USERNAME (Broker only) =================
    private void handleChangeUsername(Packet<Map<CommandComponents, String>> packet) {
        if (!checkBroker()) return;

        Map<CommandComponents, String> map = packet.getPayload();
        String targetId = map.get(CommandComponents.ID);
        String newName = map.get(CommandComponents.NEW_NAME);

        User target = UserRepository.findById(targetId);
        if (target == null) {
            sendError("User not found");
            return;
        }

        try {
            target.setName(newName);
            UserRepository.updateUser(target);
            sendPacket(new Packet<>(PacketType.CHANGE_USERNAME_RES, "Username updated", loggedUser.getId()));
        } catch (IllegalArgumentException e) {
            sendError(e.getMessage());
        }
    }

    // ================= CHANGE LASTNAME (Broker only) =================
    private void handleChangeName(Packet<Map<CommandComponents, String>> packet) {
        if (!checkBroker()) return;

        Map<CommandComponents, String> map = packet.getPayload();
        String targetId = map.get(CommandComponents.ID);
        String newLastname = map.get(CommandComponents.NEW_LASTNAME);

        User target = UserRepository.findById(targetId);
        if (target == null) {
            sendError("User not found");
            return;
        }

        try {
            target.setLastName(newLastname);
            UserRepository.updateUser(target);
            sendPacket(new Packet<>(PacketType.CHANGE_NAME_RES, "Lastname updated", loggedUser.getId()));
        } catch (IllegalArgumentException e) {
            sendError(e.getMessage());
        }
    }

    // ================= BAN (Broker only) =================
    private void handleBan(Packet<Map<CommandComponents, String>> packet) {
        if (!checkBroker()) return;

        Map<CommandComponents, String> map = packet.getPayload();
        String targetId = map.get(CommandComponents.ID);

        User target = UserRepository.findById(targetId);
        if (!(target instanceof RegularUser)) {
            sendError("Can only ban regular users");
            return;
        }

        ((RegularUser) target).setBanned(true);
        UserRepository.updateUser(target);
        FileLogger.getInstance().log("WARN", loggedUser.getId(), "BANNED user: " + targetId);

        sendPacket(new Packet<>(PacketType.BAN_RES, "User banned", loggedUser.getId()));
    }

    // ================= UNBAN (Broker only) =================
    private void handleUnban(Packet<Map<CommandComponents, String>> packet) {
        if (!checkBroker()) return;

        Map<CommandComponents, String> map = packet.getPayload();
        String targetId = map.get(CommandComponents.ID);

        User target = UserRepository.findById(targetId);
        if (!(target instanceof RegularUser)) {
            sendError("Can only unban regular users");
            return;
        }

        ((RegularUser) target).setBanned(false);
        UserRepository.updateUser(target);
        FileLogger.getInstance().log("INFO", loggedUser.getId(), "UNBANNED user: " + targetId);

        sendPacket(new Packet<>(PacketType.UNBAN_RES, "User unbanned", loggedUser.getId()));
    }

    // ================= BUY =================
    private void handleBuy(Packet<Map<CommandComponents, String>> packet) {
        if (!checkRegular()) return;
        RegularUser buyer = (RegularUser) loggedUser;
        if (buyer.isBanned()) {
            sendError("Your account is banned. Cannot trade.");
            return;
        }

        Map<CommandComponents, String> map = packet.getPayload();
        String symbol = map.get(CommandComponents.SYMBOL);
        BigDecimal price = new BigDecimal(map.get(CommandComponents.PRICE));
        int qty = Integer.parseInt(map.get(CommandComponents.QUANTITY));

        Market market = Market.getInstance();
        if (!market.isMarketOpen()) {
            sendError("Market is closed");
            return;
        }

        Stock stock = market.getStockBySymbol(symbol);
        if (stock == null) {
            sendError("Stock not found");
            return;
        }

        // Check if enough balance (simplified, actual check in OrderBook)
        BigDecimal totalCost = price.multiply(BigDecimal.valueOf(qty));
        if (buyer.getBalance().compareTo(totalCost) < 0) {
            sendError("Insufficient balance");
            return;
        }

        Order order = new Order(
                UUID.randomUUID().toString(),
                stock,
                OrderType.BUY,
                buyer,
                price,
                BigDecimal.valueOf(qty)
        );

        OrderBook book = market.getOrderBook(symbol);
        book.addOrder(order);

        FileLogger.getInstance().log("INFO", buyer.getId(),
                "Placed BUY order: " + qty + " shares of " + symbol + " at " + price);

        sendPacket(new Packet<>(PacketType.BUY_RES,
                "Buy order placed (ID: " + order.getOrderId() + ")", buyer.getId()));
    }

    // ================= SELL =================
    private void handleSell(Packet<Map<CommandComponents, String>> packet) {
        if (!checkRegular()) return;
        RegularUser seller = (RegularUser) loggedUser;
        if (seller.isBanned()) {
            sendError("Your account is banned. Cannot trade.");
            return;
        }

        Map<CommandComponents, String> map = packet.getPayload();
        String symbol = map.get(CommandComponents.SYMBOL);
        BigDecimal price = new BigDecimal(map.get(CommandComponents.PRICE));
        int qty = Integer.parseInt(map.get(CommandComponents.QUANTITY));

        Market market = Market.getInstance();
        if (!market.isMarketOpen()) {
            sendError("Market is closed");
            return;
        }

        Stock stock = market.getStockBySymbol(symbol);
        if (stock == null) {
            sendError("Stock not found");
            return;
        }

        // Check if user owns enough shares (simplified - not implemented)
        // For now assume they do

        Order order = new Order(
                UUID.randomUUID().toString(),
                stock,
                OrderType.SELL,
                seller,
                price,
                BigDecimal.valueOf(qty)
        );

        OrderBook book = market.getOrderBook(symbol);
        book.addOrder(order);
        FileLogger.getInstance().log("INFO", seller.getId(),
                "Placed SELL order: " + qty + " shares of " + symbol);

        sendPacket(new Packet<>(PacketType.SELL_RES,
                "Sell order placed (ID: " + order.getOrderId() + ")", seller.getId()));
    }

    // ================= VIEW PORTFOLIO =================
    private void handleViewPortfolio() {
        if (!checkRegular()) return;
        RegularUser user = (RegularUser) loggedUser;

        // In a real implementation, you'd fetch holdings from DB
        StringBuilder sb = new StringBuilder();
        sb.append("Balance: ").append(user.getBalance()).append("\n");
        sb.append("Holdings: (not implemented)");
        sendPacket(new Packet<>(PacketType.VIEW_PORTFOLIO_RES, sb.toString(), user.getId()));
    }

    // ================= VIEW MARKET (Admin commands) =================
    private void handleViewMarket(Packet<Map<String, String>> packet) {
        if (!checkAdmin()) return;

        Map<String, String> map = packet.getPayload();
        String adminCommand = map.get("adminCommand");
        String action = map.get("action");
        Market market = Market.getInstance();

        switch (adminCommand) {
            case "openmarket":
                market.openMarket();
                FileLogger.getInstance().log("INFO", loggedUser.getId(), "ADMIN opened the market.");
                sendPacket(new Packet<>(PacketType.VIEW_MARKET_RES, "Market opened", loggedUser.getId()));
                break;
            case "closemarket":
                market.closeMarket();
                FileLogger.getInstance().log("INFO", loggedUser.getId(), "ADMIN closed the market.");
                sendPacket(new Packet<>(PacketType.VIEW_MARKET_RES, "Market closed", loggedUser.getId()));
                break;
            case "addstock":
                try {
                    String symbol = map.get("symbol");
                    String name = map.get("name");
                    BigDecimal price = new BigDecimal(map.get("price"));
                    int qty = Integer.parseInt(map.get("qty"));
                    Stock stock = new Stock(symbol, name, price, qty);
                    market.addStock(stock);
                    // Persist stock to DB
                    DatabaseManager.getInstance().addStock(stock);
                    FileLogger.getInstance().log("INFO", loggedUser.getId(),
                            "ADMIN added stock: " + symbol);
                    sendPacket(new Packet<>(PacketType.VIEW_MARKET_RES, "Stock added", loggedUser.getId()));
                } catch (Exception e) {
                    sendError("Error adding stock: " + e.getMessage());
                }
                break;
            case "removestock":
                String symbol = map.get("symbol");
                market.removeStock(symbol);
                DatabaseManager.getInstance().removeStock(symbol);
                sendPacket(new Packet<>(PacketType.VIEW_MARKET_RES, "Stock removed", loggedUser.getId()));
                break;
            case "log":
                market.generateMarketLog();
                sendPacket(new Packet<>(PacketType.VIEW_MARKET_RES, "Market log generated", loggedUser.getId()));
                break;
            default:
                sendError("Unknown admin command");
        }
    }

    // ================= VIEW HISTORY =================
    private void handleHistory() {
        if (!checkRegular()) return;
        RegularUser user = (RegularUser) loggedUser;

        // Fetch transactions for this user from DB
        List<Transaction> transactions = DatabaseManager.getInstance().getTransactionsForUser(user.getId());
        StringBuilder sb = new StringBuilder("Transaction History:\n");
        for (Transaction t : transactions) {
            sb.append(t.toString()).append("\n");
        }
        sendPacket(new Packet<>(PacketType.HISTORY_RES, sb.toString(), user.getId()));
    }

    // ================= Helper checks =================
    private boolean checkLoggedIn() {
        if (loggedUser == null) {
            sendError("You must be logged in");
            return false;
        }
        return true;
    }

    private boolean checkRegular() {
        if (!checkLoggedIn()) return false;
        if (!(loggedUser instanceof RegularUser)) {
            sendError("This operation requires a regular user account");
            return false;
        }
        return true;
    }

    private boolean checkBroker() {
        if (!checkLoggedIn()) return false;
        if (!(loggedUser instanceof BrokerUser)) {
            sendError("This operation requires a broker account");
            return false;
        }
        return true;
    }

    private boolean checkAdmin() {
        if (!checkLoggedIn()) return false;
        if (!(loggedUser instanceof AdminUser)) {
            sendError("This operation requires an admin account");
            return false;
        }
        return true;
    }

    // ================= UTILS =================
    private void sendPacket(Packet<?> packet) {
        try {
            out.writeObject(packet);
            out.flush();
        } catch (Exception e) {
            System.out.println("Send failed: " + e.getMessage());
        }
    }

    private void sendError(String msg) {
        FileLogger.getInstance().log("ERROR", (loggedUser != null ? loggedUser.getId() : "GUEST"),
                "Sent Error to client: " + msg);
        sendPacket(new Packet<>(PacketType.ERROR, msg, "server"));
    }

    private void close() {
        try {
            if (socket != null) socket.close();
        } catch (Exception ignored) {}
    }
}