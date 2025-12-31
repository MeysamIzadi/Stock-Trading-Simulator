package socketServer;

// ----------imports
import java.util.Map;
import java.util.regex.Pattern;

import domain.user.BrokerUser;
import domain.user.RegularUser;

import java.util.regex.Matcher;
import java.util.HashMap;
import java.util.Scanner;
import java.util.concurrent.BrokenBarrierException;

public class BrokerUserCLI extends Thread {

    public static Map<String, String> inputParser(String inputString) {
        // two important variables that we need later
        String command;
        Map<String, String> commandParameters = new HashMap<>();
        // ------------------------
        inputString = inputString.trim();
        command = inputString.split("\\s+")[0];
        Pattern pattern;
        Matcher matcher;
        commandParameters.put("command", command);
        switch (command) {
            case "login":
                pattern = Pattern.compile("-username \\d{10}");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("username", matcher.group());
                pattern = Pattern.compile("-pass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                // new password should be minimum eight characters, at least one letter and one
                // digit and one special character
                matcher = pattern.matcher(inputString);
                matcher.find();
                String passwordString = matcher.group(1);
                commandParameters.put("password", passwordString);
                break;
            case "logout":
                // no parameters
                break;
            case "addRegualrUser":
                // detect name
                pattern = Pattern.compile("-name (\"[\\w\\s]+\")");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("name", matcher.group(1));
                // detect lastName
                pattern = Pattern.compile("-lsatName (\"[\\w\\s]+\")");
                matcher = pattern.matcher(inputString);
                matcher.find();
                String lastName = matcher.group(1);
                commandParameters.put("LastName", lastName);
                // detect id
                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("id", matcher.group(1));
                // detect balance
                pattern = Pattern.compile("-balance ([\\d\\w]+)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                String balance = matcher.group(1);
                // leter we should check that the balance should be a number
                if (balance == "null") {
                    balance = null;
                }
                commandParameters.put("balance", balance);
                // detect postId
                pattern = Pattern.compile("-postId (\\d+)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("postId", matcher.group(1));
                break;
            case "changePass":
                pattern = Pattern.compile(
                        "-currentPass (\\S+) -newPass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
                // password can be everything except space
                // new passwoird should be minimum eight characters, at least one letter and one
                // number
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("currentPass", matcher.group(1));
                commandParameters.put("newPass", matcher.group(2));
                break;
            case "changeUserName":
                pattern = Pattern.compile("-id (\\d{10}) -userNewName ([\\w\\s]+)");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("id", matcher.group(1));
                commandParameters.put("userNewName", matcher.group(2));
                break;
            case "ban":
                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("id", matcher.group(1));
                break;
            case "unban":
                pattern = Pattern.compile("-id (\\d{10})");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("id", matcher.group(1));
                break;
        }
        return commandParameters;
    }

    // -------------------Thread--------------------
    public void run() {
        String inputString;
        Map<String, String> parsedInput;
        Scanner scanner = new Scanner(System.in);
        boolean state = false;
        BrokerUser agentBroker;
        // login -username 1234567890 -pass P@ssw0rd
        int counter = 0;

        // Login logic
        outer:
        while (counter < 5) {
            System.out.println(
                    "Enter login command to login \n the formmt is: \nlogin -username <username> -pass <pass>");
            inputString = scanner.nextLine();
            parsedInput = inputParser(inputString);
            if (parsedInput.get("command").equals("login")) {
                for (BrokerUser bu : BrokerUser.getBrokerUsers()) {
                    if (bu.getId().equals(parsedInput.get("username"))
                            && bu.getPass().equals(parsedInput.get("pass"))) {
                        state = true;
                        agentBroker = bu;
                        break outer;
                    }
                }
            }

        }


        // listening to User
        outer:
        while (state) {
            System.out.print("Enter command: ");
            inputString = scanner.nextLine();
            parsedInput = inputParser(inputString);
            switch (parsedInput.get("command")) {
                case "logout":
                    break outer;
                case "addRegularUser":
                    agentBroker.addRegulaUser(parsedInput.get("name"), inputString, inputString, inputString, inputString, inputString, null)
                    break;
                case "changePass":
                    break;
                case "changeUserName":
                    break;
                case "changeUserLastName":
                    break;
                case "ban":
                    break;
                case "unban":
                    break;
                default:
                    break;
            }
        }
    }
}
