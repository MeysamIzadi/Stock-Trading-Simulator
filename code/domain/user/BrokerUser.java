package domain.user;

import java.util.HashMap;
import java.util.Scanner;
import java.util.regex.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;

public class BrokerUser extends User {
    private static ArrayList<BrokerUser> brokerUsers = new ArrayList<>();
    private HashMap<Instant, HashMap<RegularUser, String>> brokerLog = new HashMap<>();

    // -------constructors
    public BrokerUser(String name, String lastName, String id,
            String pass, String postId, String adress) {
        super(name, lastName, id, pass, postId, adress);
        brokerUsers.add(this);
    }

    // getters for broker log and brokerUsers
    public HashMap<Instant, HashMap<RegularUser, String>> getBrokerLog() {
        return brokerLog;
    }

    public static ArrayList<BrokerUser> getBrokerUsers() {
        return brokerUsers;
    }

    // ---------add a regualar user by a Broker user
    public RegularUser addRegularUser(String name, String lastName, String id, String pass, String postId, String address, BigDecimal balance) {
        name = name.trim();
        lastName = lastName.trim();
        id = id.trim();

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
        return new RegularUser(name, lastName, id, pass, postId, address, balance);
    }
    // ---------add a regualar user by a Broker user with complete profile

    public RegularUser addRegulaUser(String name, String lastName, String id, String pass,
            String postId, String adress, BigDecimal balance) throws IllegalArgumentException {
        name = name.trim();
        lastName = lastName.trim();
        id = id.trim();
        postId = postId.trim();
        adress = adress.trim();

        // checking validity of inputs
        if (!Pattern.matches("^[A-Z][a-z]+$", name)) {
            throw new IllegalArgumentException(
                    "Name format is not correct!\nNote that the first letter of name sholud be capital.");
        }

        if (!Pattern.matches("^[A-Z][a-z]+$", lastName)) {
            throw new IllegalArgumentException(
                    "LastName format is not correct!\nNote that the first letter of last name should be capital.");
        }

        if (!Pattern.matches("^\\d{10}$", id) || id != null) {
            throw new IllegalArgumentException("National ID should be 10 digits number!");
        }
        if (!Pattern.matches("^\\d+$", postId)) {
            throw new IllegalArgumentException("Post ID should be numbers!");
        }

        RegularUser createdRegularUser = new RegularUser(name, lastName, id, pass, postId, adress, balance);
        Instant now = Instant.now();
        // the following line for add to BrokerLog
        HashMap<RegularUser, String> logDetails = new HashMap<>();
        logDetails.put(createdRegularUser, "domain.user.User created successfully.");
        brokerLog.put(now, logDetails);
        // end add to Brokerlog
        return createdRegularUser;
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

    public static void main(String args[]) {
        BrokerUser brokerUser = new BrokerUser("Meysam", "Izadi", "0025549871", "@IamMeysamIzadi1", "1171954563",
                "Tehran");
        Scanner scanner = new Scanner(System.in);
        System.out.println(getBrokerUsers());
        for (BrokerUser bu : getBrokerUsers()) {
            System.out.println(bu.name + " " + bu.lastName);
        }
        String str = scanner.nextLine();
    }
    //

}
