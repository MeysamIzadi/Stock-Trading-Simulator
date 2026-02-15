package server;

import common.Packet;
import common.PacketType;
import client.CommandComponents;

import domain.asset.Stock;
import domain.market.Market;
import domain.market.OrderBook;
import domain.order.Order;
import domain.order.OrderType;
import domain.user.*;

import java.io.*;
import java.math.BigDecimal;
import java.net.Socket;
import java.util.Map;
import java.util.UUID;

public class ClientHandler implements Runnable {

    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private User loggedUser;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    // ================= THREAD =================
    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            while (true) {
                Packet<?> packet = (Packet<?>) in.readObject();
                handlePacket(packet);
            }

        } catch (Exception e) {
            System.out.println("Client disconnected: " + socket.getInetAddress());
        } finally {
            close();
        }
    }

    // ================= ROUTER =================
    private void handlePacket(Packet<?> packet) {

        switch (packet.getType()) {

            case LOGIN_REQ -> handleLogin((Packet<Map<?, ?>>) packet);
            case BUY_REQ -> handleBuy((Packet<Map<?, ?>>) packet);
            case SELL_REQ -> handleSell((Packet<Map<?, ?>>) packet);
            case VIEW_PORTFOLIO_REQ -> handlePortfolio();

            default -> sendError("Unknown request");
        }
    }

    // ================= LOGIN =================
    private void handleLogin(Packet<Map<?, ?>> packet) {
        Map<?, ?> map = packet.getPayload();

        String id = (String) map.get(CommandComponents.ID);
        String name = (String) map.get(CommandComponents.NAME);
        String lastname = (String) map.get(CommandComponents.LASTNAME);
        String pass = (String) map.get(CommandComponents.PASS);

        if (name == null || lastname == null) {
            User user = UserRepository.findById(id);
            if (user != null && user.getPass().equals(pass)) {
                loggedUser = user;
                sendPacket(new Packet<>(PacketType.LOGIN_RES, loggedUser, id));
                return;
            }
        } else {
            User user = UserRepository.findUser(id, name, lastname, pass);
            if (user != null && user.getPass().equals(pass)) {
                loggedUser = user;
                sendPacket(new Packet<>(PacketType.LOGIN_RES, loggedUser, id));
                return;
            }
        }

        sendPacket(new Packet<>(PacketType.LOGIN_RES, null, id));
    }

    // ================= BUY =================
    private void handleBuy(Packet<Map<?, ?>> packet) {

        if (!(loggedUser instanceof RegularUser buyer)) {
            sendError("Only RegularUser can buy");
            return;
        }

        Map<?, ?> map = packet.getPayload();

        String symbol = (String) map.get(CommandComponents.SYMBOL);
        BigDecimal price = new BigDecimal((String) map.get(CommandComponents.PRICE));
        int qty = Integer.parseInt((String) map.get(CommandComponents.QUANTITY));

        Market market = Market.getInstance();

        if (!market.isMarketOpen()) {
            sendError("Market is closed");
            return;
        }

        Stock stock = market.getAllStocks()
                .stream()
                .filter(s -> s.getSymbol().equals(symbol))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Stock not found"));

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

        sendPacket(new Packet<>(PacketType.BUY_RES,
                "Buy order placed",
                buyer.getId()));
    }

    // ================= SELL =================
    private void handleSell(Packet<Map<?, ?>> packet) {

        if (!(loggedUser instanceof RegularUser seller)) {
            sendError("Only RegularUser can sell");
            return;
        }

        Map<?, ?> map = packet.getPayload();

        String symbol = (String) map.get(CommandComponents.SYMBOL);
        BigDecimal price = new BigDecimal((String) map.get(CommandComponents.PRICE));
        int qty = Integer.parseInt((String) map.get(CommandComponents.QUANTITY));

        Market market = Market.getInstance();

        if (!market.isMarketOpen()) {
            sendError("Market is closed");
            return;
        }

        Stock stock = market.getAllStocks()
                .stream()
                .filter(s -> s.getSymbol().equals(symbol))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        Order order = new Order(
                UUID.randomUUID().toString(),
                stock,
                OrderType.SELL,
                seller,
                price,
                BigDecimal.valueOf(qty)
        );

        market.getOrderBook(symbol).addOrder(order);

        sendPacket(new Packet<>(PacketType.SELL_RES,
                "Sell order placed",
                seller.getId()));
    }

    // ================= PORTFOLIO =================
    private void handlePortfolio() {

        if (!(loggedUser instanceof RegularUser user)) {
            sendError("Only RegularUser has portfolio");
            return;
        }

        String msg = "Balance: " + user.getBalance();

        sendPacket(new Packet<>(PacketType.VIEW_PORTFOLIO_RES,
                msg,
                user.getId()));
    }

    // ================= UTILS =================
    private void sendPacket(Packet<?> packet) {
        try {
            out.writeObject(packet);
            out.flush();
        } catch (Exception e) {
            System.out.println("Send failed");
        }
    }

    private void sendError(String msg) {
        sendPacket(new Packet<>(PacketType.ERROR, msg, "server"));
    }

    private void close() {
        try { socket.close(); } catch (Exception ignored) {}
    }
}