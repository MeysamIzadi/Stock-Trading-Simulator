package domain.user;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

public abstract class User {
    protected String name;
    protected String lastName;
    protected String id;
    protected String postId;
    protected String address;
    protected String pass;

    public User(String name, String lastName, String id,
            String pass, String postId, String address) {
        // this three following methods validate inputs
        setName(name);
        setLastName(lastName);
        setId(id);
        setPostId(postId);
        setAddress(address);
        setPass(pass);
    }

    // ---------setters
    public void setName(String name) throws IllegalArgumentException {
        if (!Pattern.matches("^[A-Z][a-z]+$", name)) {
            throw new IllegalArgumentException("Invalid name.");
        } else {
            this.name = name.trim();
        }
    }

    public void setLastName(String lastName) throws IllegalArgumentException {
        if (!Pattern.matches("^[A-Z][a-z]+$", lastName)) {
            throw new IllegalArgumentException("Invalid last name.");
        }
        this.lastName = lastName;
    }

    public void setId(String id) throws IllegalArgumentException {
        if (!Pattern.matches("^\\d{10}$", id)) {
            throw new IllegalArgumentException("Invalid last name.");
        }
        this.id = id.trim();
    }

    public void setPass(String pass) {
        Pattern pattern = Pattern.compile(
                "(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}");
        Matcher matcher = pattern.matcher(pass);
        if (matcher.matches()) {
            this.pass = pass;
        } else {
            throw new IllegalArgumentException(
                    "The password should be at least 8 charcters and contains at least one letter, one digit and one special character.");
        }
    }

    public void setPostId(String postId) {
        this.postId = postId.trim();
    }

    public void setAddress(String address) {
        this.address = address.trim();
    }

    // ------getters-------
    public String getName() {
        return name;
    }

    public String getLastName() {
        return lastName;
    }

    public String getId() {
        return id;
    }

    public String getPostId() {
        return postId;
    }

    public String getAddress() {
        return address;
    }

    public String getPass() {
        return pass;
    }

}
