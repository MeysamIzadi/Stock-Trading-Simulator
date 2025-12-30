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
        Pattern pattern = Pattern.compile("-name \"[\\w\\s]+\"");
        Matcher matcher = pattern.matcher(inputString);
        System.out.println(matcher.matches());
    }

}
