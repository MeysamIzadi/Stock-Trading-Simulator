package domain.user;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Objects;
import java.util.regex.*;

public abstract class User implements Serializable {
    protected String name;
    protected String lastName;
    protected String id;
    protected String postId;
    protected String address;
    protected String pass;

    // --- security ---
    protected int failedAttempts = 0;
    protected Instant lockUntil = null;

    protected User(String name, String lastName, String id,
                   String pass, String postId, String address) {
        // this following methods validate inputs
        setName(name);
        setLastName(lastName);
        setId(id);
        setPostId(postId);
        setAddress(address);
        setPass(pass);
    }

    // ================= VALIDATION =================

    public void setName(String name) {
        if (name == null)
            throw new IllegalArgumentException("Name required");

        name = name.trim();

        if (!Pattern.matches("^[A-Z][a-zA-Z]+$", name))
            throw new IllegalArgumentException("Invalid name");

        this.name = name;
    }

    public void setLastName(String lastName) {
        if (lastName == null)
            throw new IllegalArgumentException("Last name required");

        lastName = lastName.trim();

        if (!Pattern.matches("^[A-Z][a-zA-Z]+$", lastName))
            throw new IllegalArgumentException("Invalid last name");

        this.lastName = lastName;
    }

    public void setId(String id) {
        if (id == null || !Pattern.matches("^\\d{10}$", id))
            throw new IllegalArgumentException("ID must be 10 digits");

        this.id = id;
    }

    public void setPostId(String postId) {
        this.postId = (postId == null) ? "" : postId.trim();
    }

    public void setAddress(String address) {
        this.address = (address == null) ? "" : address.trim();
    }

    // ================= PASSWORD =================

    public void setPass(String pass) {
        if (pass == null)
            throw new IllegalArgumentException("Password required");

        pass = pass.trim();

        if (!Pattern.matches(
                "(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).{8,}",
                pass))
            throw new IllegalArgumentException("Weak password");

        this.pass = sha256(pass);
    }

    public boolean verifyPassword(String rawPass) {

        if (isLocked())
            throw new IllegalStateException("Account locked");

        boolean ok = Objects.equals(pass, sha256(rawPass));

        if (ok) failedAttempts = 0;
        else failedAttempts++;

        if (failedAttempts >= 5) {
            lockUntil = Instant.now().plusSeconds(300); // 5 min lock
        }

        return ok;
    }

    public boolean isLocked() {
        return lockUntil != null && Instant.now().isBefore(lockUntil);
    }

    // ================= HASH =================

    private static String sha256(String input) {
        try {
            MessageDigest d = MessageDigest.getInstance("SHA-256");
            byte[] hash = d.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : hash)
                sb.append(String.format("%02x", b));

            return sb.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ================= DB SUPPORT =================

    public String getPass() {
        return pass;
    }

    public void setPassHashUnsafe(String hash) {
        this.pass = hash;
    }

    // ================= GETTERS =================

    public String getName() { return name; }
    public String getLastName() { return lastName; }
    public String getId() { return id; }
    public String getPostId() { return postId; }
    public String getAddress() { return address; }

    // ================= TO STRING =================

    @Override
    public String toString() {
        return name + " " + lastName + " (" + id + ")";
    }
}
