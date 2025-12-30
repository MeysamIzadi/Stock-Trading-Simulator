package socketServer;

// ----------imports
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.HashMap;

public class ParsedCommandRegularUser {
    String command;
    Map<String, String> commandParameters = new HashMap<>();

    public Map<String, String> InputParser(String inputString) {
        inputString = inputString.trim();
        this.command = inputString.split("\\s+")[0];
        Pattern pattern;
        Matcher matcher;
        commandParameters.put("command", command);
        switch (command) {
            case "login":
                pattern = Pattern.compile("-username \\d{10}");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("username", matcher.group());
                pattern = Pattern.compile("-pass (?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}");
                // new passwoird should be minimum eight characters, at least one letter and one
                // number:
                matcher = pattern.matcher(inputString);
                matcher.find();
                String passwordString = matcher.group();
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
}
