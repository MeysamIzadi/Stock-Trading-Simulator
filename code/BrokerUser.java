import java.util.List;
import java.util.Map;
import java.util.regex.*;
import java.math.BigDecimal;
import java.time.Instant;

public class BrokerUser extends User {

    HashMap<
    // -------constructors
    public BrokerUser(String name, String lastName, String id,
            String postId, String adress) {
        super(name, lastName, id, postId, adress);
    }

    // ---------add a regualar user by a Broker user
    public RegualrUser addRegualrUser(String name, String lastName, String id) {
        name = name.trim();
        lastName = lastName.trim();
        id = id.trim();
        return new RegualrUser(name, lastName, id, null, null, null);
    }

    public RegualrUser addRegulaUser(String name, String lastName, String id,
            String postId, String adress, BigDecimal balance) throws IllegalArgumentException {
        name = name.trim();
        lastName = lastName.trim();
        id = id.trim();
        postId = postId.trim();
        adress = adress.trim();
        if (!Pattern.matches("^[A-Z][a-z]+$", name)) {
            throw new IllegalArgumentException(
                    "Name format is not correct!\nNote that the first letter of name sholud be capital.");
        }

        if (!Pattern.matches("^[A-Z][a-z]+$", lastName)) {
            throw new IllegalArgumentException(
                    "LastName format is not correct!\nNote that the first letter of last name should be capital.");
        }

        if (!Pattern.matches("^\\d{10}$", id)) {
            throw new IllegalArgumentException("National ID should be 10 digits number!");
        }
        if (!Pattern.matches("^\\d+$", postId)) {
            throw new IllegalArgumentException("Post ID should be numbers!");
        }

        return new RegualrUser(name, lastName, id, postId, adress, balance);
    }

}
