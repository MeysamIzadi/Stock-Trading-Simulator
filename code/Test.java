import domain.user.BrokerUser;
import domain.user.RegularUser;
import java.lang.Thread;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Test {
    public static void main(String[] args) {
        Pattern pattern = Pattern.compile("[A-Z]\\S+");
        Matcher matcher = pattern.matcher("Alirez is Meysam's cousin form Hossein");
        while (matcher.find()) {
            System.out.println(matcher.group());
        }
    }

}
