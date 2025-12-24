import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.math.BigDecimal;
import java.time.Instant;

public class BrokerUser extends User {
    // private Map<RegualrUser:>
    public BrokerUser(String name, String lastName, String id,
            String postId, String adress) {
        super(name, lastName, id, postId, adress);
    }

    public RegualrUser addRegualrUser(String name,String lastName, String id){
        return new RegualrUser(name, lastName, id, null, null, null);
    }

    public RegualrUser addRegulaUser(String name, String lastName, String id,
    if (Pattern.matches(^[A-Z], name)){

    }
    String postId, String adress, BigDecimal balance){
        return new RegualrUser(name, lastName, id, postId, adress, balance);
    }
    
}
