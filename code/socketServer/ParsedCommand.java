package socketServer;

// ----------imports
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.HashMap;

public class ParsedCommand {
    String commandName;
    Map<String, String> commandParameters = new HashMap<>();

    public Map<String, String> InputParser(String inputString) {
        inputString = inputString.trim();
        this.commandName = inputString.split("\\s+")[0];
        switch (commandName) {
            case "login":
                Pattern pattern = Pattern.compile("-username \\d{10}");
                Matcher matcher = pattern.matcher(inputString);
                matcher.find();
                commandParameters.put("username", matcher.group());
                pattern = Pattern.compile("-pass (?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}");
                matcher = pattern.matcher(inputString);
                matcher.find();
                String passwordString = matcher.group();
                commandParameters.put("password", passwordString);
                break;
        }
        return commandParameters;
    }
}
