package server;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordUtil {

    // =========================
    // HASH PASSWORD (SHA-256)
    // =========================
    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = md.digest(password.getBytes());

            StringBuilder hex = new StringBuilder();

            for (byte b : hashedBytes)
                hex.append(String.format("%02x", b));

            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not supported", e);
        }
    }

    // =========================
    // VERIFY PASSWORD
    // =========================
    public static boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null)
            return false;

        return hash(password).equals(storedHash);
    }
}
