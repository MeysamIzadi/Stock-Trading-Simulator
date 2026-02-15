package server;

import domain.user.*;
import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class UserRepository {

    private static final Map<String, User> users = new ConcurrentHashMap<>();

    static {
        users.put("1111111111",
                new BrokerUser("Naghmeh","Salarian","1111111111",
                        "Nn@123456","0000","Tehran"));

        users.put("8888888888",
                new AdminUser("Fatemeh","Zarifi","8888888888",
                        "Ff@123456","0000","Tehran"));

        users.put("2222222222",
                new RegularUser("Reza","Akbari","2222222222",
                        "Aa@123456","0000","Tehran",
                        BigDecimal.valueOf(1_000_000)));

    }

    public static User findUser(
            String id,
            String name,
            String lastname,
            String pass){
        User u = users.get(id);
        if (u == null) return null;
        if (u.getName().equals(name)
                && u.getLastName().equals(lastname)
                && u.getPass().equals(pass))
            return u;

        return null;
    }

    public static void addUser(User user){
        users.put(user.getId(), user);
    }

    public static Map<String,User> getAllUsers(){
        return users;
    }
    public static User findById(String id) {
        return users.get(id);
    }
}