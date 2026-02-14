package client;

import common.Packet;
import common.PacketType;
import domain.user.RegularUser;

import java.io.*;
import java.net.Socket;
import java.util.*;
import java.util.regex.*;

public class RegularUserClient extends Thread {
    private boolean isLoggedIn = false;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private RegularUser user;

    public static Map<CommandComponents, String> inputParser(String inputString) {
        String command;
        Map<CommandComponents, String> params = new HashMap<>();
        inputString = inputString.trim();
        if (inputString.isEmpty()) return params;

        command = inputString.split("\\s+")[0];
        params.put(CommandComponents.COMMAND_TYPE, command);
        Pattern pattern;
        Matcher matcher;

        switch (command) {
            case "login":
                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                if (matcher.find())
                    params.put(CommandComponents.ID, matcher.group(1));

                pattern = Pattern.compile("-name (\\w+)");
                matcher = pattern.matcher(inputString);
                if (matcher.find())
                    params.put(CommandComponents.NAME, matcher.group(1));

                pattern = Pattern.compile("-lastname (\\w+)");
                matcher = pattern.matcher(inputString);
                if (matcher.find())
                    params.put(CommandComponents.LASTNAME, matcher.group(1));

                pattern = Pattern.compile("-pass (\\S+)");
                matcher = pattern.matcher(inputString);
                if (matcher.find())
                    params.put(CommandComponents.PASS, matcher.group(1));

                break;
            case "buy":
            case "sell":
                pattern = Pattern.compile("-symbol (\\w+)");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) params.put(CommandComponents.SYMBOL, matcher.group(1));

                pattern = Pattern.compile("-price (\\d+(\\.\\d+)?)");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) params.put(CommandComponents.PRICE, matcher.group(1));

                pattern = Pattern.compile("-qty (\\d+)");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) params.put(CommandComponents.QUANTITY, matcher.group(1));
                break;
            case "portfolio":
            case "marketStatus":
            case "logout":
                break;

            case "changePass":
                pattern = Pattern.compile("-currentPass (\\S+) -newPass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    params.put(CommandComponents.PASS, matcher.group(1));
                    params.put(CommandComponents.NEW_PASS, matcher.group(2));
                }
                break;
        }
        return params;
    }

    public void startClient() {
        try {
            socket = new Socket("localhost", 1234);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            new Thread(this::listenToServer).start();

            Scanner scanner = new Scanner(System.in);
            while (true) {
                if (!isLoggedIn) System.out.println("Please login: login -username <id> -pass <pass>");
                else System.out.print(user.getId() + "> ");
                String cmd = scanner.nextLine();
                try {
                    Map<CommandComponents, String> parsed = inputParser(cmd);
                    processLocalCommand(parsed);
                } catch (Exception e) {
                    System.out.println("Invalid command format.");
                }
            }
        } catch (Exception e) {
            System.out.println("Connection error: " + e.getMessage());
        }
    }

    private void processLocalCommand(Map<CommandComponents, String> parsed) {
        String type = parsed.get(CommandComponents.COMMAND_TYPE);
        if (type == null) return;
        if (!isLoggedIn && !type.equals("login")) {
            System.out.println("You must login first!");
            return;
        }

        Packet<Map<CommandComponents, String>> p;
        switch (type) {
            case "login":
                p = new Packet<>(PacketType.LOGIN_REQ, parsed, parsed.get(CommandComponents.ID));
                sendPacket(p);
                break;
            case "buy":
                p = new Packet<>(PacketType.BUY_REQ, parsed, user.getId());
                sendPacket(p);
                break;
            case "sell":
                p = new Packet<>(PacketType.SELL_REQ, parsed, user.getId());
                sendPacket(p);
                break;
            case "portfolio":
                p = new Packet<>(PacketType.VIEW_PORTFOLIO_REQ, null, user.getId());
                sendPacket(p);
                break;
            case "logout":
                isLoggedIn = false;
                System.out.println("Logged out.");
                break;
            case "changePass":
                p = new Packet<>(PacketType.CHANGE_PASS, parsed, user.getId());
                sendPacket(p);
                break;
            case "market":
                p = new Packet<>(PacketType.VIEW_MARKET_REQ, null, user.getId());
                sendPacket(p);
                break;
            case "history":
                p = new Packet<>(PacketType.HISTORY_REQ, null, user.getId());
                sendPacket(p);
                break;

        }
    }

    private void listenToServer() {
        try {
            while (true) {
                Packet<?> packet = (Packet<?>) in.readObject();
                processServerPacket(packet);
            }
        } catch (Exception e) {
            System.out.println("Server connection closed.");
        }
    }

    private void processServerPacket(Packet<?> packet) {
        switch (packet.getType()) {
            case LOGIN_RES:
                if (packet.getPayload() != null) {
                    this.user = (RegularUser) packet.getPayload();
                    this.isLoggedIn = true;
                    System.out.println("Login Successful! Welcome " + user.getId());
                } else {
                    System.out.println("Login failed: username or password is incorrect");
                }
                break;
            case BUY_RES:
            case SELL_RES:
            case VIEW_PORTFOLIO_RES:
                System.out.println("\n[Market Update]: " + packet.getPayload());
                break;
            case ERROR:
                System.out.println("Error: " + packet.getPayload());
                break;
        }
    }

    private void sendPacket(Packet<?> p) {
        try {
            out.writeObject(p);
            out.flush();
        } catch (Exception e) {
            System.out.println("Failed to send packet.");
        }
    }

    public static void main(String[] args) {
        new RegularUserClient().startClient();
    }
}