package socketServer;

// ----------imports
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.HashMap;

public class ParsedCommandRegularUser {
    String commandName;
    Map<String, String> commandParameters = new HashMap<>();

    public Map<String, String> InputParser(String inputString) {
        inputString = inputString.trim();
        this.commandName = inputString.split("\\s+")[0];
        Pattern pattern;
        Matcher matcher;
        switch (commandName) {
            case "login":
                pattern = Pattern.compile("-username \\d{10}");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("username", matcher.group());
                pattern = Pattern.compile("-pass (?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}");
                matcher = pattern.matcher(inputString);
                matcher.find();
                String passwordString = matcher.group();
                commandParameters.put("password", passwordString);
                break;
            case "logout":
                return commandParameters = null; // if command parameter be null the programm should logout
            case "addRegualrUser":
                // detect name
                pattern = Pattern.compile("-name \"[\\w\\s]+\"");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("name", matcher.group());
                // detect lastName
                pattern = Pattern.compile("-lsatName \"[\\w\\s]+\"");
                matcher = pattern.matcher(inputString);
                matcher.find();
                String lastName = matcher.group();
                commandParameters.put("LastName", lastName);
                // detect id
                pattern = Pattern.compile("-id \\d{10}");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("id", matcher.group());
                // detect balance
                pattern = Pattern.compile("-balance \\d+");
                matcher = pattern.matcher(inputString);
                matcher.find();
                String balance = matcher.group();
                if (balance == "null") {
                    balance = null;
                }
                commandParameters.put("balance", balance);
                // detect postId
                pattern = Pattern.compile("-postId \\d+");
                matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("postId", matcher.group());

        }
        return commandParameters;
    }
}
