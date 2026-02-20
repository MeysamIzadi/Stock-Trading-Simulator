package domain.user;

import server.*;

import java.io.Serializable;
import java.util.*;
import java.util.Scanner;
import java.util.concurrent.*;
import java.util.regex.*;
import java.math.BigDecimal;
import java.time.Instant;

public class BrokerUser extends User implements Serializable {
//    private static ArrayList<BrokerUser> brokerUsers = new ArrayList<>();
    private final Map<Instant, String> brokerLog = new ConcurrentHashMap<>();

    // -------constructors
    public BrokerUser(String name, String lastName, String id,
            String pass, String postId, String address) {
        super(name, lastName, id, pass, postId, address);
        log("Broker created");
    }

    // getters for broker log and brokerUsers
    public Map<Instant, String> getBrokerLog() {
        return new TreeMap<>(brokerLog);
    }

    // ---------add a regular user by a Broker user
    public RegularUser addRegularUser(String name, String lastName, String id, String pass, String postId,
                                      String address, BigDecimal balance) {
        // checking validity of inputs
        if (!Pattern.matches("^[A-Z][a-z]+$", name)) {
            throw new IllegalArgumentException(
                    "Name format is not correct!\nNote that the first letter of name sholud be capital.");
        }

        if (!Pattern.matches("^[A-Z][a-z]+$", lastName)) {
            throw new IllegalArgumentException(
                    "LastName format is not correct!\nNote that the first letter of last name should be capital.");
        }

        if (!Pattern.matches("^\\d{10}$", id) || id == null) {
            throw new IllegalArgumentException("National ID should be 10 digits number!");
        }
        if (UserRepository.findById(id) != null)
            throw new IllegalArgumentException("User with this ID already exists: " + id);

        if (balance == null) balance = BigDecimal.ZERO;
        if (balance.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Balance cannot be negative.");

        if (pass == null || pass.isBlank()) pass = "Temp@1234";

        RegularUser created = new RegularUser(
                name, lastName, id, pass,
                postId == null ? "" : postId,
                address == null ? "" : address,
                balance
        );

        UserRepository.addUser(created);

        log("Created RegularUser: " + id);
        FileLogger.getInstance().log("INFO", this.id, "Broker created RegularUser " + id);
        return created;
    }

    // change password method
    public void changePass(String currentPass, String newPass) throws IllegalArgumentException {
        if (!this.getPass().equals(currentPass)) {
            throw new IllegalArgumentException("Current password is incorrect!");
        }
        // new password should be minimum eight characters, at least one letter and one
        // digit and one special character
        if (!Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$", newPass)) {
            throw new IllegalArgumentException(
                    "New password format is not correct!\nIt should be minimum eight characters, at least one letter and one digit and one special character.");
        }
        this.setPass(newPass);
    }

    // change username method
    public void changeUserName(String id, String userNewName) throws IllegalArgumentException {
        userNewName = userNewName.trim();
        if (!Pattern.matches("^[A-Z][a-z]+$", userNewName)) {
            throw new IllegalArgumentException(
                    "Name format is not correct!\nNote that the first letter of name sholud be capital.");
        }
        if (!this.getId().equals(id)) {
            throw new IllegalArgumentException("National ID is incorrect!");
        }
        this.setName(userNewName);
    }

    // change userLastName method
    public void changeUserLastName(String id, String newLastName) throws IllegalArgumentException {
        newLastName = newLastName.trim();
        if (!Pattern.matches("^[A-Z][a-z]+$", newLastName)) {
            throw new IllegalArgumentException(
                    "LastName format is not correct!\nNote that the first letter of last name should be capital.");
        }
        if (!this.getId().equals(id)) {
            throw new IllegalArgumentException("National ID is incorrect!");
        }
        this.setLastName(newLastName);
    }

    private void log(String msg) { brokerLog.put(Instant.now(), msg); }
}
