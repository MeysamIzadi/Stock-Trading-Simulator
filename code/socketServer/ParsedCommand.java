package socketServer;

// ----------imports
import java.util.Map;
import java.util.HashMap;

public class ParsedCommand {
    String commandName;
    Map<String, String> commandParameters = new HashMap<>();

    public void InputParser(String inputString) {
        inputString = inputString.trim();
        this.commandName = inputString.split("\\s+")[0];
        if (commandName.equals("login")) {

        }
    }
}
