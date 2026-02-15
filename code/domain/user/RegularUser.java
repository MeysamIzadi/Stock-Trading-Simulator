package domain.user;

import java.math.BigDecimal;
import java.util.ArrayList;

public class RegularUser extends User {
    private BigDecimal balance;
    private static ArrayList<RegularUser> regularUsers = new ArrayList<>();
    private boolean isBanned = false;

    // -------constructor
    public RegularUser(String name, String lastName, String id,
            String pass, String postId, String adress, BigDecimal balance) {
        super(name, lastName, id, pass, postId, adress);
        this.balance = balance;
        regularUsers.add(this);
    }

    // -----setters
    public void setBalance(BigDecimal balance) {
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance can not be negative.");
        } else {
            this.balance = balance;
        }
    }

    // ---------getters
    public BigDecimal getBalance() {
        return balance;
    }

    public static ArrayList<RegularUser> getRegularUsersList() {
        return regularUsers;
    }

    public boolean isBanned() {
        return isBanned;
    }

    // -------other methods
    public boolean depositToBalance(BigDecimal amount) {
        if (amount == null || this.balance == null || this.name == null ||
                this.id == null) {
            // TODO
            // some exception should be throw here next time
            System.out.println("Complete profile.");
            return false;
        } else {
            balance = balance.add(amount);
            return true;
        }
    }

    public boolean withdrawFromBalance(BigDecimal amount) {
        if (balance == null || this.balance == null || this.name == null ||
                this.id == null) {
            // TODO
            // some exception should be throw here next time
            System.out.println("Complete profile.");
            return false;
        } else if (balance.compareTo(amount) < 0) {
            System.out.printf("Insufficient balance. %Your account balance:%,.2f",
                    this.balance.doubleValue());
            return false;
        } else {
            balance = balance.subtract(amount);
            return true;
        }
    }

    public void createSellOrder(BigDecimal price, int quantity, String itemName) {

    }

    public void createBuyOrder(BigDecimal price, int quantity, String itemName) {
        // TODO
    }

    public void setBanned(boolean banned) {
        this.isBanned = banned;
    }

}
