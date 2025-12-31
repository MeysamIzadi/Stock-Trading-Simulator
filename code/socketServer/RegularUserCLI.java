package socketServer;

import domain.user.RegularUser;

import java.util.*;
import java.util.regex.*;

public class RegularUserCLI extends Thread {

    public static Map<String, String> inputParser(String inputString) {
        String command;
        Map<String, String> params = new HashMap<>();

        inputString = inputString.trim();
        command = inputString.split("\\s+")[0];
        Pattern pattern;
        Matcher matcher;
        params.put("command", command);

        switch (command) {

            case "login":
                pattern = Pattern.compile("-username (\\d{10})");
                matcher = pattern.matcher(inputString);
                matcher.find();
                params.put("username", matcher.group(1));

                pattern = Pattern.compile("-pass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                matcher = pattern.matcher(inputString);
                matcher.find();
                String passwordString = matcher.group(1);
                params.put("password", matcher.group(1));
                break;

            case "logout":
                break;

            case "viewStocks":
                break;

            case "marketStatus":
                break;

            case "buy":
                pattern = Pattern.compile("-symbol (\\w+)");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Missing or invalid symbol");
                    return params;
                }
                params.put("symbol", matcher.group(1));

                pattern = Pattern.compile("-price (\\d+(\\.\\d+)?)");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Invalid price format");
                    return params;
                }
                params.put("price", matcher.group(1));

                pattern = Pattern.compile("-qty (\\d+)");
                matcher = pattern.matcher(inputString);
                if (!matcher.find()) {
                    params.put("error", "Invalid quantity");
                    return params;
                }
                params.put("qty", matcher.group(1));
                break;

            case "sell":
                pattern = Pattern.compile("-symbol (\\w+)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                params.put("symbol", matcher.group(1));

                pattern = Pattern.compile("-price (\\d+(\\.\\d+)?)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                params.put("price", matcher.group(1));

                pattern = Pattern.compile("-qty (\\d+)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                params.put("qty", matcher.group(1));
                break;

            case "portfolio":
                break;

            case "export":
                pattern = Pattern.compile("-format (csv|json)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                params.put("format", matcher.group(1));
                break;

            case "changePass":
                pattern = Pattern.compile(
                        "-currentPass (\\S+) -newPass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                matcher = pattern.matcher(inputString);
                matcher.find();
                params.put("currentPass", matcher.group(1));
                params.put("newPass", matcher.group(2));
                break;

            case "changeUserName":
                pattern = Pattern.compile("-id (\\d{10}) -userNewName ([\\w\\s]+)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                params.put("id", matcher.group(1));
                params.put("userNewName", matcher.group(2));
                break;
        }

        return params;
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);
        String input;
        Map<String, String> parsed;
        boolean state = false;
        int counter = 0;

        while (counter < 5) {
            System.out.println(
                    "Enter login command to login \n the formmt is: \nlogin -username <username> -pass <pass>");
            input = scanner.nextLine();
            parsed = inputParser(input);
            if (parsed.get("command").equals("login")) {
                for (RegularUser ru : RegularUser.getRegularUsersList()) {
                    if (ru.getId().equals(parsed.get("username"))
                            && ru.getPass().equals(parsed.get("pass"))) {
                        state = true;
                    }
                }
            }

        }

        while (state) {
            System.out.print("Enter command: ");
            input = scanner.nextLine();
            parsed = inputParser(input);

            System.out.println("Parsed Command: " + parsed);

            if ("logout".equals(parsed.get("command"))) {
                System.out.println("Logged out.");
                break;
            }
        }
    }
}