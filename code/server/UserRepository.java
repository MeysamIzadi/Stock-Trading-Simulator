package server;

import domain.user.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {

    private static DatabaseManager db = DatabaseManager.getInstance();

    static {
        // Preload some users if DB empty (optional)
        if (db.findUserById("1111111111") == null) {
            db.addUser(new BrokerUser("Naghmeh", "Salarian", "1111111111", "Nn@123456", "0000", "Tehran"));
            db.addUser(new AdminUser("Fatemeh", "Zarifi", "8888888888", "Ff@123456", "0000", "Tehran"));
            db.addUser(new RegularUser("Reza", "Akbari", "2222222222", "Aa@123456", "0000", "Tehran", BigDecimal.valueOf(1_000_000)));
        }
    }

    public static User findById(String id) {
        return db.findUserById(id);
    }

    public static User findByIdAndPass(String id, String pass) {
        User u = db.findUserById(id);
        if (u != null && u.getPass().equals(pass)) return u;
        return null;
    }

    public static User findUser(String id, String name, String lastname, String pass) {
        User u = db.findUserById(id);
        if (u != null && u.getName().equals(name) && u.getLastName().equals(lastname) && u.getPass().equals(pass))
            return u;
        return null;
    }

    public static void addUser(User user) {
        db.addUser(user);
    }

    public static void updateUser(User user) {
        db.updateUser(user);
    }

    // Not needed anymore - kept for compatibility
    public static Map<String, User> getAllUsers() {
        return new ConcurrentHashMap<>();
    }
}