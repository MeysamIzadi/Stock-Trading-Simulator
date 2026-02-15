package client;

import common.Packet;
import common.PacketType;
import domain.user.BrokerUser;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BrokerUserClient extends Thread {

    // volatile ensures visibility across threads
    private volatile boolean isLoggedIn = false;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private BrokerUser agent;

    public static Map<CommandComponents, String> inputParser(String inputString) {
        Map<CommandComponents, String> commandParameters = new HashMap<>();
        inputString = inputString.trim();

        if (inputString.isEmpty()) {
            commandParameters.put(CommandComponents.COMMAND_TYPE, "unknown");
            return commandParameters;
        }

        String command = inputString.split("\\s+")[0].toLowerCase();
        commandParameters.put(CommandComponents.COMMAND_TYPE, command);

        Pattern pattern;
        Matcher matcher;

        switch (command) {
            case "login":
                pattern = Pattern.compile("-username (\\d{10})");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.USERNAME, matcher.group(1));
                } else {
                    commandParameters.put(CommandComponents.ERROR, "Missing or invalid username (10 digits)");
                    return commandParameters;
                }

                pattern = Pattern.compile("-pass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.PASS, matcher.group(1));
                } else {
                    commandParameters.put(CommandComponents.ERROR, "Invalid password format (min 8 chars, at least one letter, one digit, one special character)");
                    return commandParameters;
                }
                break;

            case "logout":
                break;

            case "addregularuser":
                pattern = Pattern.compile("-name \"([^\"]+)\"");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.NAME, matcher.group(1));
                } else {
                    commandParameters.put(CommandComponents.ERROR, "Missing name (use quotes)");
                    return commandParameters;
                }

                pattern = Pattern.compile("-lastname \"([^\"]+)\"");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.LASTNAME, matcher.group(1));
                } else {
                    commandParameters.put(CommandComponents.ERROR, "Missing lastname (use quotes)");
                    return commandParameters;
                }

                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.ID, matcher.group(1));
                } else {
                    commandParameters.put(CommandComponents.ERROR, "Missing or invalid ID (10 digits)");
                    return commandParameters;
                }

                pattern = Pattern.compile("-balance (\\d+(\\.\\d+)?)");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.BALANCE, matcher.group(1));
                }

                pattern = Pattern.compile("-postid (\\d+)");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.POST_ID, matcher.group(1));
                }

                pattern = Pattern.compile("-address \"([^\"]+)\"");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.ADDRESS, matcher.group(1));
                }
                break;

            case "changepass":
                pattern = Pattern.compile("-currentpass (\\S+) -newpass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.PASS, matcher.group(1));
                    commandParameters.put(CommandComponents.NEW_PASS, matcher.group(2));
                } else {
                    commandParameters.put(CommandComponents.ERROR, "Invalid change password format");
                }
                break;

            case "changeusername":
                pattern = Pattern.compile("-id (\\d{10}) -newname \"([^\"]+)\"");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.ID, matcher.group(1));
                    commandParameters.put(CommandComponents.NEW_NAME, matcher.group(2));
                } else {
                    commandParameters.put(CommandComponents.ERROR, "Invalid change username format");
                }
                break;

            case "changeuserlastname":
                pattern = Pattern.compile("-id (\\d{10}) -newlastname \"([^\"]+)\"");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.ID, matcher.group(1));
                    commandParameters.put(CommandComponents.NEW_LASTNAME, matcher.group(2));
                } else {
                    commandParameters.put(CommandComponents.ERROR, "Invalid change lastname format");
                }
                break;

            case "ban":
            case "unban":
                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                if (matcher.find()) {
                    commandParameters.put(CommandComponents.ID, matcher.group(1));
                } else {
                    commandParameters.put(CommandComponents.ERROR, "Missing user ID");
                }
                break;

            case "help":
                break;

            default:
                commandParameters.put(CommandComponents.COMMAND_TYPE, "unknown");
                break;
        }
        return commandParameters;
    }

    public static void main(String[] args) {
        new BrokerUserClient().start();
    }

    @Override
    public void run() {
        try {
            socket = new Socket("localhost", 1234);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            // Start server listener thread
            new Thread(this::listenToServer).start();

            // Handle user input in main thread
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

        System.out.println("=== Broker User Console ===");

        // Show login help before first attempt
        System.out.println("\nAvailable command for login:");
        System.out.println("login -username <national-id> -pass <password>\n");

        while (!isLoggedIn && loginAttempts < 5) {
            System.out.println("Please login (attempt " + (loginAttempts + 1) + "/5)");
            System.out.print("Command: ");
            input = scanner.nextLine();

            parsed = inputParser(input);

            if ("login".equals(parsed.get(CommandComponents.COMMAND_TYPE)) && !parsed.containsKey(CommandComponents.ERROR)) {
                Map<CommandComponents, String> loginParams = new HashMap<>();
                loginParams.put(CommandComponents.USERNAME, parsed.get(CommandComponents.USERNAME));
                loginParams.put(CommandComponents.PASS, parsed.get(CommandComponents.PASS));

                Packet<Map<CommandComponents, String>> loginPacket =
                        new Packet<>(PacketType.LOGIN_REQ, loginParams, parsed.get(CommandComponents.USERNAME));

                sendPacket(loginPacket);

                // Wait for login response (listener will set isLoggedIn)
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

        System.out.println("\nWelcome, Broker " + agent.getName() + ". Type 'help' for a detailed guide.\n");

        while (isLoggedIn) {
            System.out.print("Broker> ");
            input = scanner.nextLine();

            if (input.trim().equalsIgnoreCase("help")) {
                printDetailedHelp();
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

            case "addregularuser":
                packet = new Packet<>(PacketType.ADD_REGULAR_USER_REQ, parsed, agent.getId());
                break;

            case "changepass":
                packet = new Packet<>(PacketType.CHANGE_PASS, parsed, agent.getId());
                break;

            case "changeusername":
                packet = new Packet<>(PacketType.CHANGE_USERNAME, parsed, agent.getId());
                break;

            case "changeuserlastname":
                packet = new Packet<>(PacketType.CHANGE_NAME, parsed, agent.getId());
                break;

            case "ban":
                packet = new Packet<>(PacketType.BAN, parsed, agent.getId());
                break;

            case "unban":
                packet = new Packet<>(PacketType.UNBAN, parsed, agent.getId());
                break;

            default:
                System.out.println("Command not implemented yet.");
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
                    isLoggedIn = true;
                    agent = (BrokerUser) packet.getPayload();
                    System.out.println("\n✓ Login successful! Welcome " + agent.getName());
                } else {
                    System.out.println("\n✗ Login failed: username or password is incorrect");
                }
                break;

            case ADD_REGULAR_USER_RES:
                System.out.println("\n[Server] " + packet.getPayload());
                break;

            case CHANGE_PASS_RES:
                System.out.println("\n[Server] " + packet.getPayload());
                break;

            case CHANGE_USERNAME_RES:
                System.out.println("\n[Server] " + packet.getPayload());
                break;

            case CHANGE_NAME_RES:
                System.out.println("\n[Server] " + packet.getPayload());
                break;

            case BAN_RES:
                System.out.println("\n[Server] " + packet.getPayload());
                break;

            case UNBAN_RES:
                System.out.println("\n[Server] " + packet.getPayload());
                break;

            case ERROR:
                System.out.println("\n[Error] " + packet.getPayload());
                break;

            default:
                System.out.println("\n[Unknown] Packet received: " + packet.getType());
        }

        if (isLoggedIn) {
            System.out.print("Broker> ");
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

    /**
     * Detailed help guide for Broker users.
     */
    private void printDetailedHelp() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                   BROKER USER COMMAND GUIDE");
        System.out.println("=".repeat(60));
        System.out.println("As a broker, you can manage regular users and perform account maintenance.");
        System.out.println("All commands must be entered exactly as shown (case‑insensitive).");
        System.out.println("\n" + "-".repeat(60));
        System.out.println("1. LOGIN (only before authentication)");
        System.out.println("   Format:  login -username <national-id> -pass <password>");
        System.out.println("   Purpose: Authenticate yourself to the system.");
        System.out.println("   Example: login -username 1111111111 -pass Nn@123456");
        System.out.println("   Note:    You must login before any other command.\n");

        System.out.println("2. ADDREGULARUSER – Create a new regular user account");
        System.out.println("   Format:  addregularuser -name \"<firstname>\" -lastname \"<lastname>\" -id <10-digit-id>");
        System.out.println("             [-balance <amount>] [-postid <postal-code>] [-address \"<address>\"]");
        System.out.println("   Purpose: Register a new regular user. All text in quotes.");
        System.out.println("   Example: addregularuser -name \"Ali\" -lastname \"Rezaei\" -id 1234567890 -balance 5000 -postid 12345 -address \"Tehran, Iran\"\n");

        System.out.println("3. CHANGEPASS – Change your own broker password");
        System.out.println("   Format:  changepass -currentpass <old-password> -newpass <new-password>");
        System.out.println("   Purpose: Update your login password.");
        System.out.println("   Password rules: minimum 8 characters, at least one letter, one digit, one special character.");
        System.out.println("   Example: changepass -currentpass Nn@123456 -newpass NewPass@789\n");

        System.out.println("4. CHANGEUSERNAME – Change the first name of an existing regular user");
        System.out.println("   Format:  changeusername -id <user-id> -newname \"<new-firstname>\"");
        System.out.println("   Purpose: Update a regular user's first name.");
        System.out.println("   Example: changeusername -id 1234567890 -newname \"Mohammad\"\n");

        System.out.println("5. CHANGEUSERLASTNAME – Change the last name of an existing regular user");
        System.out.println("   Format:  changeuserlastname -id <user-id> -newlastname \"<new-lastname>\"");
        System.out.println("   Purpose: Update a regular user's last name.");
        System.out.println("   Example: changeuserlastname -id 1234567890 -newlastname \"Karimi\"\n");

        System.out.println("6. BAN – Ban a regular user (prevents them from trading)");
        System.out.println("   Format:  ban -id <user-id>");
        System.out.println("   Purpose: Temporarily disable a user's account.");
        System.out.println("   Example: ban -id 1234567890\n");

        System.out.println("7. UNBAN – Unban a previously banned regular user");
        System.out.println("   Format:  unban -id <user-id>");
        System.out.println("   Purpose: Restore trading rights to a user.");
        System.out.println("   Example: unban -id 1234567890\n");

        System.out.println("8. LOGOUT – End your broker session");
        System.out.println("   Format:  logout");
        System.out.println("   Purpose: Disconnect from the server and exit the command loop.\n");

        System.out.println("9. HELP – Display this detailed guide");
        System.out.println("   Format:  help\n");

        System.out.println("=".repeat(60));
        System.out.println("Note: Commands marked with optional parameters (inside [ ]) may be omitted.");
        System.out.println("All IDs must be exactly 10 digits. Names must start with a capital letter.");
        System.out.println("=".repeat(60) + "\n");
    }
}