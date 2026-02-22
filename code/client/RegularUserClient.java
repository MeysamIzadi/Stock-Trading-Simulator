package client;

import common.Packet;
import common.PacketType;
import domain.user.RegularUser;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegularUserClient extends Thread {

    private volatile boolean isLoggedIn = false;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private RegularUser user;

    private int loginAttempts = 0;

    public static HashMap<CommandComponents, String> inputParser(String inputString) {
        HashMap<CommandComponents, String> params = new HashMap<>();
        inputString = inputString.trim();

        if (inputString.isEmpty()) {
            params.put(CommandComponents.ERROR, "Empty command");
            return params;
        }

        String command = inputString.split("\\s+")[0].toLowerCase();
        params.put(CommandComponents.COMMAND_TYPE, command);

        Matcher matcher;

        switch (command) {
            case "login":
                matcher = Pattern.compile("-id (\\d{10})").matcher(inputString);
                if (!matcher.find()) {
                    params.put(CommandComponents.ERROR, "Invalid ID");
                    return params;
                }
                params.put(CommandComponents.ID, matcher.group(1));

                matcher = Pattern.compile("-pass (\\S+)").matcher(inputString);
                if (!matcher.find()) {
                    params.put(CommandComponents.ERROR, "Missing password");
                    return params;
                }
                params.put(CommandComponents.PASS, matcher.group(1));
                break;

            case "buy":
            case "sell":
                matcher = Pattern.compile("-symbol (\\w+)").matcher(inputString);
                if (!matcher.find()) {
                    params.put(CommandComponents.ERROR, "Missing symbol");
                    return params;
                }
                params.put(CommandComponents.SYMBOL, matcher.group(1));

                matcher = Pattern.compile("-price (\\d+(\\.\\d+)?)").matcher(inputString);
                if (!matcher.find()) {
                    params.put(CommandComponents.ERROR, "Missing price");
                    return params;
                }
                params.put(CommandComponents.PRICE, matcher.group(1));

                matcher = Pattern.compile("-qty (\\d+)").matcher(inputString);
                if (!matcher.find()) {
                    params.put(CommandComponents.ERROR, "Missing quantity");
                    return params;
                }
                params.put(CommandComponents.QUANTITY, matcher.group(1));
                break;

            case "portfolio":
            case "market":
            case "history":
            case "logout":
            case "help":
            case "export":
            case "depth":
                break;

            case "changepass":
                matcher = Pattern.compile("-currentpass (\\S+) -newpass (\\S+)").matcher(inputString);
                if (!matcher.find()) {
                    params.put(CommandComponents.ERROR, "Invalid change password format");
                    return params;
                }
                params.put(CommandComponents.PASS, matcher.group(1));
                params.put(CommandComponents.NEW_PASS, matcher.group(2));
                break;

            default:
                params.put(CommandComponents.ERROR, "Unknown command");
        }
        return params;
    }

    public static void main(String[] args) {
        new RegularUserClient().start();
    }

    @Override
    public void run() {
        System.out.println("""
Commands before login:
login -id <national-id> -pass <password>
""");
        try {
            socket = new Socket("localhost", 1234);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            new Thread(this::listenToServer).start();
            handleUserInput();
        } catch (Exception e) {
            System.out.println("Cannot connect to server: " + e.getMessage());
        }
    }

    private void handleUserInput() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Regular User Console ===");

        // Show login help before first attempt
        System.out.println("login -id <national-id> -pass <password>");

        while (!isLoggedIn && loginAttempts < 5) {
            System.out.print("Command: ");
            HashMap<CommandComponents, String> parsed = inputParser(scanner.nextLine());

            if ("login".equals(parsed.get(CommandComponents.COMMAND_TYPE)) && !parsed.containsKey(CommandComponents.ERROR)) {
                HashMap<CommandComponents, String> loginParams = new HashMap<>();
                loginParams.put(CommandComponents.ID, parsed.get(CommandComponents.ID));
                loginParams.put(CommandComponents.PASS, parsed.get(CommandComponents.PASS));

                Packet<HashMap<CommandComponents, String>> loginPacket =
                        new Packet<>(PacketType.LOGIN_REQ, loginParams, parsed.get(CommandComponents.ID));

                sendPacket(loginPacket);

                try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            } else {
                System.out.println("Login failed: " + parsed.getOrDefault(CommandComponents.ERROR, "Invalid credentials"));
                loginAttempts++;
            }
        }

        if (!isLoggedIn) {
            System.out.println("Too many login attempts. Exiting...");
            return;
        }

        printHelp();

        while (isLoggedIn) {
            System.out.print(user.getId() + "> ");
            Map<CommandComponents, String> parsed = inputParser(scanner.nextLine());

            if (parsed.containsKey(CommandComponents.ERROR)) {
                System.out.println("Error: " + parsed.get(CommandComponents.ERROR));
                continue;
            }

            String cmd = parsed.get(CommandComponents.COMMAND_TYPE);
            processCommand(cmd, parsed);
        }
    }

    private void processCommand(String cmd, Map<CommandComponents, String> parsed){

        Packet<?> packet = null;

        switch (cmd) {

            case "logout":
                //sendPacket(new Packet<>(PacketType.LOGOUT_REQ,null,user.getId()));
                isLoggedIn = false;
                System.out.println("Logged out.");
                return;

            case "buy":
                packet = new Packet<>(PacketType.BUY_REQ, new HashMap<>(parsed), user.getId());
                break;

            case "sell":
                packet = new Packet<>(PacketType.SELL_REQ, new HashMap<>(parsed), user.getId());
                break;

            case "portfolio":
                packet = new Packet<>(PacketType.VIEW_PORTFOLIO_REQ, null, user.getId());
                break;

            case "market":
                packet = new Packet<>(PacketType.VIEW_MARKET_REQ, null, user.getId());
                break;

            case "history":
                packet = new Packet<>(PacketType.HISTORY_REQ, null, user.getId());
                break;

            case "changepass":
                packet = new Packet<>(PacketType.CHANGE_PASS, new HashMap<>(parsed), user.getId());
                break;

            case "help":
                printHelp();
                return;

            case "export":
                packet = new Packet<>(PacketType.EXPORT_REQ, null, user.getId());
                break;

            case "depth":
                packet = new Packet<>(PacketType.MARKET_DEPTH_REQ, null, user.getId());
                break;

            default:
                System.out.println("Unknown command.");
                return;
        }

        sendPacket(packet);
    }

    private void listenToServer() {
        try {
            while (true) {

                Packet<?> packet = (Packet<?>) in.readObject();
                processServerPacket(packet);
            }
        } catch (Exception e) {
            System.out.println("\nDisconnected from server.");
            close();
        }
    }

    private void processServerPacket(Packet<?> packet) {

        switch (packet.getType()) {
            case LOGIN_RES:
                if (packet.getPayload() != null) {
                    user = (RegularUser) packet.getPayload();
                    isLoggedIn = true;
                    System.out.println("\n✓ Login successful! Welcome " + user.getName());
                } else {
                    System.out.println("\n✗ Login failed: ID or password incorrect");
                    loginAttempts++;
                }
                break;

            case BUY_RES:
            case SELL_RES:
            case VIEW_PORTFOLIO_RES:
            case VIEW_MARKET_RES:
                System.out.println("\n=== MARKET ===");
                System.out.println(packet.getPayload());
                break;

            case HISTORY_RES:
                System.out.println("\n[Market Update] " + packet.getPayload());
                break;

            case CHANGE_PASS_RES:
                System.out.println("\n[Password Change] " + packet.getPayload());
                break;

            case ERROR:
                System.out.println("\n[Error] " + packet.getPayload());
                break;

            default:
                System.out.println("\n[Unknown] Packet received: " + packet.getType());
        }

        if (isLoggedIn && user != null) {
            System.out.print(user.getId() + "> ");
        }
    }

    private void sendPacket(Packet<?> packet) {
        try {
            out.writeObject(packet);
            out.flush();
        } catch (Exception e) {
            System.out.println("Failed to send packet: " + e.getMessage());
        }
    }

    private void printHelp() {
            System.out.println("""
================ AVAILABLE COMMANDS ================

--- Login ---
login -id <national-id> -pass <password>

--- Trading ---
buy  -symbol AAPL -price 150.50 -qty 10
sell -symbol AAPL -price 155.00 -qty 5

--- Portfolio ---
portfolio
    → Show your balance + owned stocks + total value

--- Market ---
market
    → Show list of all stocks with current prices

depth
    → Show overall market status (best buy/sell prices)

--- History ---
history
    → Show your buy/sell transaction history

--- Export ---
export json
export csv
    → Export your transactions to JSON / CSV file

--- Account ---
changepass -currentpass old -newpass New@1234
logout

--- Help ---
help

====================================================
""");
        }
    private void close() {
        try { if (socket != null) socket.close(); }
        catch (Exception ignored) {}
    }
}