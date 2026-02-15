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

    private boolean isLoggedIn = false;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private RegularUser user;

    public static Map<CommandComponents, String> inputParser(String inputString) {
        Map<CommandComponents, String> params = new HashMap<>();
        inputString = inputString.trim();
        if (inputString.isEmpty()) {
            params.put(CommandComponents.COMMAND_TYPE, "unknown");
            return params;
        }

        String command = inputString.split("\\s+")[0].toLowerCase();
        params.put(CommandComponents.COMMAND_TYPE, command);

        Pattern pattern;
        Matcher matcher;

        switch (command) {
            case "login":
                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    params.put(CommandComponents.ID, matcher.group(1));
                } else {
                    params.put(CommandComponents.ERROR, "Missing or invalid ID");
                    return params;
                }

                pattern = Pattern.compile("-pass (\\S+)");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    params.put(CommandComponents.PASS, matcher.group(1));
                } else {
                    params.put(CommandComponents.ERROR, "Missing password");
                    return params;
                }
                break;

            case "buy":
            case "sell":
                pattern = Pattern.compile("-symbol (\\w+)");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    params.put(CommandComponents.SYMBOL, matcher.group(1));
                } else {
                    params.put(CommandComponents.ERROR, "Missing symbol");
                    return params;
                }

                pattern = Pattern.compile("-price (\\d+(\\.\\d+)?)");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    params.put(CommandComponents.PRICE, matcher.group(1));
                } else {
                    params.put(CommandComponents.ERROR, "Missing price");
                    return params;
                }

                pattern = Pattern.compile("-qty (\\d+)");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    params.put(CommandComponents.QUANTITY, matcher.group(1));
                } else {
                    params.put(CommandComponents.ERROR, "Missing quantity");
                    return params;
                }
                break;

            case "portfolio":
            case "market":
            case "history":
            case "logout":
                break;

            case "changepass":
                pattern = Pattern.compile("-currentpass (\\S+) -newpass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    params.put(CommandComponents.PASS, matcher.group(1));
                    params.put(CommandComponents.NEW_PASS, matcher.group(2));
                } else {
                    params.put(CommandComponents.ERROR, "Invalid change password format");
                }
                break;

            case "help":
                break;

            default:
                params.put(CommandComponents.COMMAND_TYPE, "unknown");
                break;
        }
        return params;
    }

    public static void main(String[] args) {
        new RegularUserClient().start();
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
        Map<CommandComponents, String> parsed;
        int loginAttempts = 0;

        System.out.println("=== Regular User Console ===");

        // Show login help before first attempt
        System.out.println("\nAvailable command for login:");
        System.out.println("login -id <national-id> -pass <password>\n");

        while (!isLoggedIn && loginAttempts < 5) {
            System.out.println("Please login (attempt " + (loginAttempts + 1) + "/5)");
            System.out.print("Command: ");
            input = scanner.nextLine();

            parsed = inputParser(input);

            if ("login".equals(parsed.get(CommandComponents.COMMAND_TYPE)) && !parsed.containsKey(CommandComponents.ERROR)) {
                Map<CommandComponents, String> loginParams = new HashMap<>();
                loginParams.put(CommandComponents.ID, parsed.get(CommandComponents.ID));
                loginParams.put(CommandComponents.PASS, parsed.get(CommandComponents.PASS));

                Packet<Map<CommandComponents, String>> loginPacket =
                        new Packet<>(PacketType.LOGIN_REQ, loginParams, parsed.get(CommandComponents.ID));

                sendPacket(loginPacket);

                try { Thread.sleep(500); } catch (InterruptedException ignored) {}

            } else {
                System.out.println("Login failed: " + parsed.getOrDefault(CommandComponents.ERROR, "Invalid credentials"));
                loginAttempts++;
            }
        }

        if (!isLoggedIn) {
            System.out.println("Maximum login attempts reached. Exiting...");
            return;
        }

        System.out.println("\nWelcome, " + user.getName() + "! Type 'help' for available commands.\n");

        while (isLoggedIn) {
            System.out.print(user.getId() + "> ");
            input = scanner.nextLine();

            if (input.trim().equalsIgnoreCase("help")) {
                printHelp();
                continue;
            }

            parsed = inputParser(input);

            if (parsed.containsKey(CommandComponents.ERROR)) {
                System.out.println("Error: " + parsed.get(CommandComponents.ERROR));
                continue;
            }

            String cmd = parsed.get(CommandComponents.COMMAND_TYPE);
            if ("unknown".equals(cmd)) {
                System.out.println("Unknown command. Type 'help' for list.");
                continue;
            }

            processCommand(parsed);
        }

        scanner.close();
    }

    private void processCommand(Map<CommandComponents, String> parsed) {
        String cmd = parsed.get(CommandComponents.COMMAND_TYPE);
        Packet<Map<CommandComponents, String>> packet = null;

        switch (cmd) {
            case "logout":
                isLoggedIn = false;
                System.out.println("Logged out successfully.");
                return;

            case "buy":
                packet = new Packet<>(PacketType.BUY_REQ, parsed, user.getId());
                break;

            case "sell":
                packet = new Packet<>(PacketType.SELL_REQ, parsed, user.getId());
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
                packet = new Packet<>(PacketType.CHANGE_PASS, parsed, user.getId());
                break;

            default:
                System.out.println("Command not implemented.");
                return;
        }

        if (packet != null) {
            sendPacket(packet);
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
                    user = (RegularUser) packet.getPayload();
                    isLoggedIn = true;
                    System.out.println("\n✓ Login successful! Welcome " + user.getName());
                } else {
                    System.out.println("\n✗ Login failed: ID or password incorrect");
                }
                break;

            case BUY_RES:
            case SELL_RES:
            case VIEW_PORTFOLIO_RES:
            case VIEW_MARKET_RES:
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

        if (isLoggedIn) {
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
        System.out.println("\n--- Available Regular User Commands ---");
        System.out.println("login -id <id> -pass <password>");
        System.out.println("buy -symbol AAPL -price 150.50 -qty 10");
        System.out.println("sell -symbol AAPL -price 155.00 -qty 5");
        System.out.println("portfolio                → View your balance and holdings");
        System.out.println("market                   → View current market status");
        System.out.println("history                  → View your transaction history");
        System.out.println("changepass -currentpass old -newpass New@1234");
        System.out.println("logout");
        System.out.println("help\n");
    }
}