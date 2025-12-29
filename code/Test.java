import domain.user.BrokerUser;
import domain.user.RegularUser;
import java.lang.Thread;
import java.util.HashMap;
import java.util.Map;

public class Test {
    public static void main(String[] args) {
        Map<String, String> dictionary = new HashMap<>();
        dictionary.put("Meysam", "Izadi");
        System.out.println(dictionary.get("Ali"));
        ;
    }

}
