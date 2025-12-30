import domain.user.BrokerUser;
import domain.user.RegularUser;
import java.lang.Thread;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Test {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        String inputString = scan.nextLine();
        Pattern pattern = Pattern.compile(
                "-currentPass (\\S+) -newPass ((?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,})");
        // password can be everything except space
        // new passwoird should be minimum eight characters, at least one letter and one
        // number:

        Matcher matcher = pattern.matcher(inputString);
        // System.out.println(matcher.matches());
        // matcher.find();
        System.out.println(matcher.group(1) + "\n" + matcher.group(2));
    }

}
