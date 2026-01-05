package socketServer;

import domain.market.Market;
import domain.asset.Stock;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdminUserCLI extends Thread {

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
                break;

            case "closemarket":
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

            case "viewmarketlog":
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

            default:
                params.put("error", "Unknown command: " + command);
                break;
        }

        return params;
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);
        String input;
        Map<String, String> parsed;
        boolean isLoggedIn = false;
        int loginAttempts = 0;

        System.out.println("=== Admin User Console ===");

        while (!isLoggedIn && loginAttempts < 5) {
            System.out.println("Please login (attempt " + (loginAttempts + 1) + "/5)");
            System.out.print("Command: ");
            input = scanner.nextLine();

            parsed = inputParser(input);

            if ("login".equals(parsed.get("command")) && !parsed.containsKey("error")) {
                // TODO: Implement real admin authentication
                System.out.println("Admin logged in successfully: ID " + parsed.get("username"));
                isLoggedIn = true;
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

        Market market = Market.getInstance();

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

            switch (cmd) {
                case "openmarket":
                    market.openMarket();
                    break;

                case "closemarket":
                    market.closeMarket();
                    break;

                case "addstock":
                    try {
                        String symbol = parsed.get("symbol");
                        String name = parsed.get("name");
                        BigDecimal price = new BigDecimal(parsed.get("price"));
                        int qty = Integer.parseInt(parsed.get("qty"));

                        Stock newStock = new Stock(symbol, name, price, qty);
                        market.addStock(newStock);
                        System.out.println("Stock added successfully: " + symbol);
                    } catch (Exception e) {
                        System.out.println("Failed to add stock: " + e.getMessage());
                    }
                    break;

                case "removestock":
                    market.removeStock(parsed.get("symbol"));
                    break;

                case "viewmarketlog":
                    System.out.println("Generating market log...");
                    market.generateMarketLog();
                    break;

                case "logout":
                    System.out.println("Admin logged out successfully.");
                    isLoggedIn = false;
                    break;

                case "changepass":
                    System.out.println("Change password feature not yet implemented.");
                    break;

                default:
                    System.out.println("Unknown command. Type 'help' for list of commands.");
            }
        }

        scanner.close();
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