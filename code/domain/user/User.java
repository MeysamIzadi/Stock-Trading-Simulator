package domain.user;

import java.util.regex.Pattern;

abstract class User {
    protected String name;
    protected String lastName;
    protected String id;
    protected String postId;
    protected String adress;

    public User(String name, String lastName, String id,
            String postId, String adress) {
        // this three following methods validate inputs
        setName(name);
        setLastName(lastName);
        setId(id);
        // simple input
        this.postId = postId.trim();
        this.adress = adress.trim();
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

    public void setPostId(String postId) {
        this.postId = postId.trim();
    }

    public void setAdress(String adress) {
        this.adress = adress.trim();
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

    public String getAdress() {
        return adress;
    }

}
