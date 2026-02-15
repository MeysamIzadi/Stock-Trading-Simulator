package client;

import common.Packet;
import common.PacketType;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdminUserClient extends Thread {

    private boolean isLoggedIn = false;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String adminId;

    public static Map<String, String> inputParser(String inputString) {
        String command;
        Map<String, String> params = new HashMap<>();
        inputString = inputString.trim();

        if (inputString.isEmpty()) {
            params.put("error", "Empty command");
            return params;
        }

        command = inputString.split("\\s+")[0].toLowerCase();
        params.put("command", command);

        Pattern pattern;
        Matcher matcher;

        switch (command) {
            case "login":
                pattern = Pattern.compile("-username (\\d{10})");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Missing or invalid username (10 digits required)");
                    return params;
                }
                params.put("username", matcher.group(1));

                pattern = Pattern.compile("-pass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Invalid password format");
                    return params;
                }
                params.put("password", matcher.group(1));
                break;

            case "logout":
                break;

            case "openmarket":
            case "closemarket":
            case "viewmarketlog":
                break;

            case "addstock":
                pattern = Pattern.compile("-symbol (\\w+)");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Missing or invalid symbol");
                    return params;
                }
                params.put("symbol", matcher.group(1));

                pattern = Pattern.compile("-name \"([^\"]+)\"");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Missing or invalid stock name (use quotes)");
                    return params;
                }
                params.put("name", matcher.group(1));

                pattern = Pattern.compile("-price (\\d+(\\.\\d+)?)");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Invalid initial price");
                    return params;
                }
                params.put("price", matcher.group(1));

                pattern = Pattern.compile("-qty (\\d+)");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Invalid initial quantity");
                    return params;
                }
                params.put("qty", matcher.group(1));
                break;

            case "removestock":
                pattern = Pattern.compile("-symbol (\\w+)");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Missing symbol");
                    return params;
                }
                params.put("symbol", matcher.group(1));
                break;

            case "changepass":
                pattern = Pattern.compile("-currentpass (\\S+) -newpass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Invalid format for change password");
                    return params;
                }
                params.put("currentPass", matcher.group(1));
                params.put("newPass", matcher.group(2));
                break;

            case "help":
                break;

            default:
                params.put("error", "Unknown command: " + command);
                break;
        }

        return params;
    }

    public static void main(String[] args) {
        new AdminUserClient().start();
    }

    @Override
    public void run() {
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
        String input;
        Map<String, String> parsed;
        int loginAttempts = 0;

        System.out.println("=== Admin User Console ===");

        // Show login help before first attempt
        System.out.println("\nAvailable command for login:");
        System.out.println("login -username <national-id> -pass <password>\n");

        while (!isLoggedIn && loginAttempts < 5) {
            System.out.println("Please login (attempt " + (loginAttempts + 1) + "/5)");
            System.out.print("Command: ");
            input = scanner.nextLine();

            parsed = inputParser(input);

            if ("login".equals(parsed.get("command")) && !parsed.containsKey("error")) {
                // Use CommandComponents enum for keys to match server expectations
                Map<CommandComponents, String> loginParams = new HashMap<>();
                loginParams.put(CommandComponents.USERNAME, parsed.get("username"));
                loginParams.put(CommandComponents.PASS, parsed.get("password"));

                Packet<Map<CommandComponents, String>> loginPacket =
                        new Packet<>(PacketType.LOGIN_REQ, loginParams, parsed.get("username"));

                sendPacket(loginPacket);

                // Wait a bit for login response
                try { Thread.sleep(500); } catch (Exception e) {}

            } else {
                System.out.println("Login failed: " + parsed.getOrDefault("error", "Invalid credentials"));
                loginAttempts++;
            }
        }

        if (!isLoggedIn) {
            System.out.println("Maximum login attempts reached. Exiting...");
            return;
        }

        System.out.println("\nWelcome to Admin Panel. Type 'help' for available commands.\n");

        while (isLoggedIn) {
            System.out.print("Admin> ");
            input = scanner.nextLine();

            if (input.trim().equalsIgnoreCase("help")) {
                printHelp();
                continue;
            }

            parsed = inputParser(input);

            if (parsed.containsKey("error")) {
                System.out.println("Error: " + parsed.get("error"));
                continue;
            }

            String cmd = parsed.get("command");
            processCommand(cmd, parsed);
        }

        scanner.close();
    }

    private void processCommand(String cmd, Map<String, String> parsed) {
        Map<String, String> commandParams = new HashMap<>();
        commandParams.put("adminCommand", cmd);

        switch (cmd) {
            case "openmarket":
                commandParams.put("action", "open");
                sendPacket(new Packet<>(PacketType.VIEW_MARKET_REQ, commandParams, adminId));
                break;

            case "closemarket":
                commandParams.put("action", "close");
                sendPacket(new Packet<>(PacketType.VIEW_MARKET_REQ, commandParams, adminId));
                break;

            case "addstock":
                commandParams.put("symbol", parsed.get("symbol"));
                commandParams.put("name", parsed.get("name"));
                commandParams.put("price", parsed.get("price"));
                commandParams.put("qty", parsed.get("qty"));
                commandParams.put("action", "add");
                sendPacket(new Packet<>(PacketType.VIEW_MARKET_REQ, commandParams, adminId));
                break;

            case "removestock":
                commandParams.put("symbol", parsed.get("symbol"));
                commandParams.put("action", "remove");
                sendPacket(new Packet<>(PacketType.VIEW_MARKET_REQ, commandParams, adminId));
                break;

            case "viewmarketlog":
                commandParams.put("action", "log");
                sendPacket(new Packet<>(PacketType.VIEW_MARKET_REQ, commandParams, adminId));
                break;

            case "changepass":
                commandParams.put("currentPass", parsed.get("currentPass"));
                commandParams.put("newPass", parsed.get("newPass"));
                commandParams.put("action", "changePass");
                sendPacket(new Packet<>(PacketType.CHANGE_PASS, commandParams, adminId));
                break;

            case "logout":
                isLoggedIn = false;
                System.out.println("Logged out successfully.");
                break;

            default:
                System.out.println("Unknown command. Type 'help' for list of commands.");
        }
    }

    private void listenToServer() {
        try {
            while (true) {
                Packet<?> packet = (Packet<?>) in.readObject();
                processServerPacket(packet);
            }
        } catch (Exception e) {
            System.out.println("\nDisconnected from server.");
        }
    }

    private void processServerPacket(Packet<?> packet) {
        switch (packet.getType()) {
            case LOGIN_RES:
                if (packet.getPayload() != null) {
                    isLoggedIn = true;
                    adminId = packet.getSender();
                    System.out.println("\n✓ Login successful! Welcome Admin " + adminId);
                } else {
                    System.out.println("\n✗ Login failed: username or password is incorrect");
                }
                break;

            case VIEW_MARKET_RES:
                System.out.println("\n[Server] " + packet.getPayload());
                break;

            case CHANGE_PASS_RES:
                System.out.println("\n[Server] " + packet.getPayload());
                break;

            case ERROR:
                System.out.println("\n[Error] " + packet.getPayload());
                break;

            default:
                System.out.println("\n[Unknown] Packet received: " + packet.getType());
        }

        if (isLoggedIn) {
            System.out.print("Admin> ");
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
        System.out.println("\n--- Available Admin Commands ---");
        System.out.println("openmarket                              → Open the trading market");
        System.out.println("closemarket                             → Close the trading market");
        System.out.println("addstock -symbol AAPL -name \"Apple Inc\" -price 150.00 -qty 1000");
        System.out.println("removestock -symbol AAPL                → Remove a stock from market");
        System.out.println("viewmarketlog                           → Generate and view market log");
        System.out.println("changepass -currentpass old -newpass new → Change admin password");
        System.out.println("logout                                  → Exit admin session");
        System.out.println("help                                    → Show this help message\n");
    }
}